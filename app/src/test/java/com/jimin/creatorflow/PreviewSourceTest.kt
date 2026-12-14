package com.jimin.creatorflow

import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PreviewSourceTest {
    private val today = LocalDate.of(2026, 12, 15)
    @Test fun invalidDraftDoesNotChangePreview() {
        val source = PreviewSource(today)
        val before = source.items.value
        assertNull(source.applyDraft(null, EditorDraft(title = " ")))
        assertEquals(before, source.items.value)
    }
    @Test fun newPreviewIsRetainedAcrossFixtureReset() {
        val source = PreviewSource(today)
        val id = source.applyDraft(null, EditorDraft(title = "직접 입력", date = today.toString()))!!
        source.resetFixtures()
        assertEquals("직접 입력", source.items.value.single { it.id == id }.title)
        assertFalse(source.items.value.single { it.id == id }.isFixture)
    }
    @Test fun editedFixtureIsNotOverwrittenOrDuplicated() {
        val source = PreviewSource(today)
        source.applyDraft(1, EditorDraft(title = "편집한 미리보기", date = today.toString()))
        source.resetFixtures()
        assertEquals(1, source.items.value.count { it.id == 1L })
        assertEquals("편집한 미리보기", source.items.value.single { it.id == 1L }.title)
    }
    @Test fun checkboxUpdatesOnlyTheIdentifiedTaskAndProgress() {
        val source = PreviewSource(today)
        val otherBefore = source.items.value[1]
        source.toggleTask(1, 3, true)
        val item = source.items.value.first()
        assertTrue(item.tasks.single { it.id == 3L }.completed)
        assertFalse(item.tasks.single { it.id == 4L }.completed)
        assertEquals(75, item.progress)
        assertEquals(otherBefore, source.items.value[1])
    }
    @Test fun addedTaskGetsUniqueIdAndBlankIsRejected() {
        val source = PreviewSource(today)
        assertFalse(source.addTask(1, " "))
        assertTrue(source.addTask(1, "자막 검토"))
        val tasks = source.items.value.first().tasks
        assertEquals(tasks.size, tasks.map { it.id }.toSet().size)
        assertEquals("자막 검토", tasks.last().name)
        assertFalse(tasks.last().completed)
    }
    @Test fun viewsApplyOnlyToPublishedPreview() {
        val source = PreviewSource(today)
        assertFalse(source.setViews(1, "123"))
        assertTrue(source.setViews(4, "456"))
        assertEquals(456, source.items.value.single { it.id == 4L }.views.toInt())
    }
    @Test fun deletedPreviewIsAbsentAndUnknownEditIsRejected() {
        val source = PreviewSource(today)
        source.remove(1)
        assertTrue(source.items.value.none { it.id == 1L })
        assertNull(source.applyDraft(1, EditorDraft(title = "없는 미리보기")))
    }
    @Test fun processReplacementStartsWithFixturesNotPersistedEdits() {
        val first = PreviewSource(today)
        first.applyDraft(1, EditorDraft(title = "임시 변경"))
        assertNotEquals(first.items.value, PreviewSource(today).items.value)
        assertEquals(PreviewFixtures.examples(today), PreviewSource(today).items.value)
    }
}
