package com.biblelib.core.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.biblelib.core.data.health.BibleHealthStore
import com.biblelib.core.data.repos.BibleRepo
import com.biblelib.core.network.util.RetryPolicy
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Checks Bible completeness in the background and fills gaps. See [BibleHealthScheduler]. */
@HiltWorker
class BibleHealthWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val bibleRepo: BibleRepo,
    private val healthStore: BibleHealthStore,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val abbr = inputData.getString(KEY_ABBR) ?: return sweep()
        val repair = inputData.getBoolean(KEY_REPAIR, false)
        val manual = inputData.getBoolean(KEY_MANUAL, false)

        // Checking is read-only; repairing must not race the normal download.
        if (repair && !manual && isDownloading(abbr)) return Result.retry()

        return try {
            if (repair) {
                bibleRepo.repairBible(abbr) { progress ->
                    setProgress(workDataOf(KEY_PROGRESS to progress))
                }
            } else if (bibleRepo.checkHealth(abbr)?.isComplete == false && !isDownloading(abbr)) {
                BibleHealthScheduler.repair(context, abbr)
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Health work failed for $abbr", e)
            runCatching { bibleRepo.checkHealth(abbr) }
            val permanent = RetryPolicy.classify(e).isPermanent
            if (!permanent && runAttemptCount < MAX_RETRIES) {
                Result.retry()
            } else {
                if (repair) bibleRepo.markFailedIfUnfinished(abbr)
                Result.failure()
            }
        }
    }

    private suspend fun sweep(): Result {
        val now = System.currentTimeMillis()
        bibleRepo.getbibles().forEach { bible ->
            val abbr = bible.abbreviation
            val last = healthStore.summaries.value[abbr]
            val due = when {
                last == null -> true
                last.isComplete -> now - last.checkedAt >= HEALTHY_INTERVAL
                else -> now - last.checkedAt >= UNHEALTHY_INTERVAL
            }
            if (due) BibleHealthScheduler.check(context, abbr)
        }
        return Result.success()
    }

    private suspend fun isDownloading(abbr: String): Boolean = withContext(Dispatchers.IO) {
        WorkManager.getInstance(context)
            .getWorkInfosByTag(abbr)
            .get()
            .any { it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED }
    }

    companion object {
        private const val TAG = "BibleHealthWorker"
        const val KEY_ABBR = "bible_abbr"
        const val KEY_REPAIR = "repair"
        const val KEY_MANUAL = "manual"
        const val KEY_PROGRESS = "progress"

        private const val MAX_RETRIES = 3
        private val HEALTHY_INTERVAL = TimeUnit.DAYS.toMillis(3)
        private val UNHEALTHY_INTERVAL = TimeUnit.HOURS.toMillis(6)
    }
}
