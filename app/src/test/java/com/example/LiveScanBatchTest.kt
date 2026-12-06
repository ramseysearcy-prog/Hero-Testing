package com.example

import com.example.domain.EhtOcrParser
import com.example.monitor.LiveScanBatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveScanBatchTest {
    private fun scan(attack: Int) = requireNotNull(EhtOcrParser.parse(
        "Original Gloves\nGlove Type\nAttack +$attack%"
    ))

    @Test
    fun `a batch retains more than twenty captures and deduplicates repeated frames`() {
        val items = (1..25).map(::scan)
        val batch = (items + items).fold(LiveScanBatch()) { state, item ->
            state.record(state.generation, item)
        }

        assertEquals(items, batch.items)
    }

    @Test
    fun `clear rejects unfinished captures and lets a new batch see the same gear`() {
        val item = scan(8)
        val first = LiveScanBatch().record(0, item)
        val cleared = first.clear()

        assertTrue(cleared.record(first.generation, item).items.isEmpty())
        assertEquals(listOf(item), cleared.record(cleared.generation, item).items)
    }

    @Test
    fun `discard hides an item for the current batch only`() {
        val item = scan(8)
        val discarded = LiveScanBatch().record(0, item).discard(item.dedupSignature)

        assertTrue(discarded.record(discarded.generation, item).items.isEmpty())
        val next = discarded.clear()
        assertEquals(listOf(item), next.record(next.generation, item).items)
    }

    @Test
    fun `saving a snapshot preserves scans captured while the save was running`() {
        val first = scan(8)
        val later = scan(9)
        val saving = LiveScanBatch().record(0, first).copy(isSaving = true)

        assertEquals(saving, saving.clear())
        assertEquals(saving, saving.discard(first.dedupSignature))
        assertEquals(listOf(later), saving.record(0, later).removeSaved(listOf(first)).items)
    }
}
