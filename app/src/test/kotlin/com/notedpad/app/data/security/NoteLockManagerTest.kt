package com.notedpad.app.data.security

import com.notedpad.app.data.local.InMemoryNoteStorage
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.repository.SearchFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteLockManagerTest {

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `pin hashing verifies correct pin and uses unique random salts`() {
        val store = InMemoryPasscodeStore()
        val mgr = NoteLockManager(store)
        assertFalse(mgr.hasPasscode.value)

        mgr.setPasscode("2580", enableBiometric = true)
        assertTrue(mgr.hasPasscode.value)
        assertTrue(mgr.biometricEnabled.value)
        assertTrue(mgr.verifyPasscode("2580"))
        assertFalse(mgr.verifyPasscode("1234"))

        val salt1 = store.getSalt()!!
        val hash1 = store.getHash()!!
        mgr.setPasscode("2580", enableBiometric = false)
        val salt2 = store.getSalt()!!
        val hash2 = store.getHash()!!

        assertFalse(salt1.contentEquals(salt2))
        assertNotEquals(hash1.toList(), hash2.toList())
    }

    @Test
    fun `session unlock tracks individual notes and lockAllSessions clears all`() {
        val mgr = NoteLockManager(InMemoryPasscodeStore())
        mgr.markUnlocked("note_1")
        mgr.markUnlocked("note_2")
        assertTrue(mgr.isNoteUnlocked("note_1"))
        assertTrue(mgr.isNoteUnlocked("note_2"))

        mgr.lockNoteSession("note_1")
        assertFalse(mgr.isNoteUnlocked("note_1"))
        assertTrue(mgr.isNoteUnlocked("note_2"))

        mgr.lockAllSessions()
        assertFalse(mgr.isNoteUnlocked("note_2"))
    }

    @Test
    fun `locked notes mask snippet and body search until unlocked`() {
        val folders = listOf(
            Folder(id = SqliteNotesStorage.SYSTEM_ALL_NOTES_ID, name = "All Notes", isSystem = true, systemType = SystemFolderType.ALL_NOTES, sortOrder = 0),
            Folder(id = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID, name = "Notes", isSystem = false, sortOrder = 1),
        )
        val secretNote = Note(
            id = "secret",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            isLocked = true,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Bank Vault"),
                NoteBlock.TextBlock(style = BlockStyle.BODY, text = "TopSecretRecoveryCode"),
            ),
        )
        val repo = NotesRepository(InMemoryNoteStorage(folders, listOf(secretNote)))

        assertEquals("Locked", secretNote.visibleSnippet(isUnlocked = false))
        assertEquals("TopSecretRecoveryCode", secretNote.visibleSnippet(isUnlocked = true))

        // Body is hidden from search when locked
        assertTrue(repo.searchNotes("TopSecretRecoveryCode", SearchFilter.ALL, emptySet()).isEmpty())
        // Title remains searchable
        assertEquals(listOf("secret"), repo.searchNotes("Vault", SearchFilter.ALL, emptySet()).map { it.id })
        // Once unlocked in session, body becomes searchable
        assertEquals(listOf("secret"), repo.searchNotes("TopSecretRecoveryCode", SearchFilter.ALL, setOf("secret")).map { it.id })
    }

    @Test
    fun `five failed pin attempts enforce 30 second lockout`() {
        var fakeTime = 1_000L
        val mgr = NoteLockManager(InMemoryPasscodeStore(), clock = { fakeTime })
        mgr.setPasscode("2580", enableBiometric = false)

        repeat(4) {
            assertFalse(mgr.verifyPasscode("0000"))
            assertEquals(0, mgr.lockoutRemainingSeconds())
        }
        assertFalse(mgr.verifyPasscode("0000"))
        assertEquals(30, mgr.lockoutRemainingSeconds())

        // Correct PIN is rejected while locked out
        assertFalse(mgr.verifyPasscode("2580"))

        fakeTime += 30_000L
        assertEquals(0, mgr.lockoutRemainingSeconds())
        assertTrue(mgr.verifyPasscode("2580"))
    }
}
