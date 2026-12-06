package com.example.monitor

import com.example.domain.ParsedOcrItem

data class LiveScanBatch(
    val generation: Long = 0L,
    val items: List<ParsedOcrItem> = emptyList(),
    val isSaving: Boolean = false,
    private val seenSignatures: Set<String> = emptySet()
) {
    fun record(captureGeneration: Long, item: ParsedOcrItem): LiveScanBatch {
        if (captureGeneration != generation || item.dedupSignature in seenSignatures) return this
        return copy(
            items = items + item,
            seenSignatures = seenSignatures + item.dedupSignature
        )
    }

    fun discard(signature: String): LiveScanBatch =
        if (isSaving) this else copy(items = items.filterNot { it.dedupSignature == signature })

    fun removeSaved(saved: List<ParsedOcrItem>): LiveScanBatch {
        val savedSignatures = saved.mapTo(mutableSetOf()) { it.dedupSignature }
        return copy(items = items.filterNot { it.dedupSignature in savedSignatures })
    }

    fun clear(): LiveScanBatch = if (isSaving) this else LiveScanBatch(generation = generation + 1)
}
