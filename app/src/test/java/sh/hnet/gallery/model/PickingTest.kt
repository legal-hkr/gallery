package sh.hnet.gallery.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import sh.hnet.gallery.ui.grid.SelectionState

/** A picker asked with a limit (Messages: what still fits in the message; the owner, 1 Dec 2026). */
class PickingTest {
    @Test
    fun theLimitIsReadOnlyForSeveral() {
        assertEquals(3, PickRequest.of("image/*", arrayOf("image/*", "video/*"), multiple = true, max = 3).limit)
        // None given, or one item asked for: no limit
        assertEquals(0, PickRequest.of("image/*", null, multiple = true).limit)
        assertEquals(0, PickRequest.of("image/*", null, multiple = false, max = 5).limit)
        assertEquals(0, PickRequest.ALL.limit)
    }

    @Test
    fun severalUpToOneIsASinglePick() {
        val request = PickRequest.of("image/*", null, multiple = true, max = 1)
        assertFalse(request.multiple)
        assertEquals(0, request.limit)
        assertTrue(PickRequest.of("image/*", null, multiple = true, max = 0).multiple)
    }

    @Test
    fun aSelectionWithALimitRefusesWhatGoesOverIt() {
        var refused = 0
        val selection = SelectionState().apply {
            limit = 3
            onRefused = { refused++ }
        }
        selection.toggle(1)
        selection.toggle(2)
        selection.toggle(3)
        assertTrue(selection.full)
        // A tap, a dragged run or a day's circle that goes over it changes nothing
        selection.toggle(4)
        selection.selected = setOf(1L, 2L, 3L, 4L, 5L)
        assertEquals(setOf(1L, 2L, 3L), selection.selected)
        assertEquals(2, refused)
        // Unchoosing one frees a place
        selection.toggle(2)
        assertFalse(selection.full)
        selection.toggle(4)
        assertEquals(setOf(1L, 3L, 4L), selection.selected)
    }

    @Test
    fun aSelectionWithoutALimitTakesAny() {
        val selection = SelectionState()
        selection.selected = (1L..50L).toSet()
        assertEquals(50, selection.selected.size)
        assertFalse(selection.full)
    }
}
