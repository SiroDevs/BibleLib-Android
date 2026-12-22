package com.biblelib.feature.bibles.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.biblelib.core.data.health.BibleHealth
import com.biblelib.core.data.health.BibleHealthSummary
import com.biblelib.core.data.repos.AnnotationRepo
import com.biblelib.core.data.repos.BibleRepo
import com.biblelib.core.data.repos.ScriptureRepo
import com.biblelib.core.data.repos.TrackingRepo
import com.biblelib.core.data.worker.BibleHealthScheduler
import com.biblelib.core.data.worker.BibleHealthWorker
import com.biblelib.core.database.entities.BibleEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BibleStats(
    val reads: Int = 0,
    val lastReadAt: Long? = null,
    val bookmarks: Int = 0,
    val highlights: Int = 0,
    val notes: Int = 0,
    val scriptures: Int = 0,
)

sealed interface RepairState {
    data object Idle : RepairState
    data object Waiting : RepairState
    data class Running(val progress: Float) : RepairState
    data object Failed : RepairState
}

data class BibleDashboardState(
    val bible: BibleEntity? = null,
    val health: BibleHealth? = null,
    val summary: BibleHealthSummary? = null,
    val stats: BibleStats = BibleStats(),
    val repair: RepairState = RepairState.Idle,
    val isDownloading: Boolean = false,
    val isLoading: Boolean = true,
)

@HiltViewModel
class BibleDashboardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bibleRepo: BibleRepo,
    private val annotationRepo: AnnotationRepo,
    private val scriptureRepo: ScriptureRepo,
    private val trackingRepo: TrackingRepo,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val abbr: String = savedStateHandle.get<String>("abbr").orEmpty()
    private val workManager = WorkManager.getInstance(context)
    private var refreshJob: Job? = null

    private val _state = MutableStateFlow(BibleDashboardState())
    val state: StateFlow<BibleDashboardState> = _state.asStateFlow()

    init {
        observeRepair()
        observeDownload()
    }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val health = bibleRepo.checkHealth(abbr)
            val stats = BibleStats(
                reads = trackingRepo.getReadCount(abbr),
                lastReadAt = trackingRepo.getLastReadAt(abbr),
                bookmarks = annotationRepo.countBookmarks(abbr),
                highlights = annotationRepo.countHighlights(abbr),
                notes = annotationRepo.countNotes(abbr),
                scriptures = scriptureRepo.countForBible(abbr),
            )
            val bible = bibleRepo.getbibles().find { it.abbreviation == abbr }
            _state.update {
                it.copy(
                    bible = bible,
                    health = health,
                    summary = health?.summary(System.currentTimeMillis()),
                    stats = stats,
                    isLoading = false,
                )
            }
        }
    }

    fun resolve() = BibleHealthScheduler.repair(context, abbr, manual = true)

    private fun observeRepair() {
        viewModelScope.launch {
            workManager
                .getWorkInfosForUniqueWorkFlow(BibleHealthScheduler.repairWorkName(abbr))
                .map { infos ->
                    val info = infos.firstOrNull { !it.state.isFinished } ?: infos.lastOrNull()
                    when (info?.state) {
                        WorkInfo.State.RUNNING -> RepairState.Running(
                            info.progress.getFloat(BibleHealthWorker.KEY_PROGRESS, 0f)
                        )
                        WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> RepairState.Waiting
                        WorkInfo.State.FAILED -> RepairState.Failed
                        else -> RepairState.Idle
                    }
                }
                .distinctUntilChanged()
                .collect { repair ->
                    _state.update { it.copy(repair = repair) }
                    if (repair !is RepairState.Running) refresh()
                }
        }
    }

    private fun observeDownload() {
        viewModelScope.launch {
            workManager
                .getWorkInfosByTagFlow(abbr)
                .map { infos -> infos.any { !it.state.isFinished } }
                .distinctUntilChanged()
                .collect { downloading ->
                    _state.update { it.copy(isDownloading = downloading) }
                    refresh()
                }
        }
    }
}
