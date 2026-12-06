package com.example.monitor

import com.example.domain.ParsedOcrItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

data class LiveMonitorState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val autoScanEnabled: Boolean = true,
    val scanIntervalMs: Long = 1500L,
    val hasOverlayBubble: Boolean = false,
    val framesAnalyzed: Int = 0,
    val statusMessage: String = "Monitor idle. Tap Start to monitor Evil Hunter Tycoon on-demand.",
    val lastDetectedItem: ParsedOcrItem? = null,
    val lastDetectedVerdict: String? = null,
    val scanBatch: LiveScanBatch = LiveScanBatch(),
    val lastHunterUpdateSummary: String? = null,
    val requestedAppTab: Int? = null
)

object LiveMonitorBus {
    private val _state = MutableStateFlow(LiveMonitorState())
    val state: StateFlow<LiveMonitorState> = _state.asStateFlow()

    fun update(transform: (LiveMonitorState) -> LiveMonitorState) {
        _state.update(transform)
    }

    fun beginSavingBatch(): List<ParsedOcrItem> {
        val previous = _state.getAndUpdate {
            val batch = it.scanBatch
            if (batch.isSaving || batch.items.isEmpty()) it else it.copy(scanBatch = batch.copy(isSaving = true))
        }.scanBatch
        return if (previous.isSaving) emptyList() else previous.items
    }

    fun clearDetections() {
        _state.update {
            if (it.scanBatch.isSaving) it else it.copy(
                scanBatch = it.scanBatch.clear(),
                lastDetectedItem = null,
                lastDetectedVerdict = null,
                statusMessage = "Scan batch cleared."
            )
        }
    }

    fun consumeRequestedTab() {
        _state.update { it.copy(requestedAppTab = null) }
    }
}
