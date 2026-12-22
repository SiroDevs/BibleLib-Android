package com.biblelib.core.data.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object BibleHealthScheduler {
    const val TAG = "BibleHealthWorker"

    fun repairWorkName(abbr: String) = "bible_repair_$abbr"
    private fun checkWorkName(abbr: String) = "bible_check_$abbr"

    /** Looks at every Bible and checks the ones that are due. Cheap to call on every app open. */
    fun sweep(context: Context) =
        enqueue(context, "bible_health_sweep", null, repair = false, ExistingWorkPolicy.KEEP)

    /** Offline-capable check; queues a repair by itself if anything is missing. */
    fun check(context: Context, abbr: String) =
        enqueue(context, checkWorkName(abbr), abbr, repair = false, ExistingWorkPolicy.REPLACE)

    /** Waits for a connection, then fetches whatever is missing. */
    fun repair(context: Context, abbr: String, manual: Boolean = false) = enqueue(
        context,
        repairWorkName(abbr),
        abbr,
        repair = true,
        if (manual) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
        manual,
    )

    fun cancel(context: Context, abbr: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(checkWorkName(abbr))
        workManager.cancelUniqueWork(repairWorkName(abbr))
    }

    private fun enqueue(
        context: Context,
        name: String,
        abbr: String?,
        repair: Boolean,
        policy: ExistingWorkPolicy,
        manual: Boolean = false,
    ) {
        val builder = OneTimeWorkRequestBuilder<BibleHealthWorker>()
            .setInputData(
                workDataOf(
                    BibleHealthWorker.KEY_ABBR to abbr,
                    BibleHealthWorker.KEY_REPAIR to repair,
                    BibleHealthWorker.KEY_MANUAL to manual,
                )
            )
            .addTag(TAG)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        if (repair) {
            builder.setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
        }
        WorkManager.getInstance(context).enqueueUniqueWork(name, policy, builder.build())
    }
}
