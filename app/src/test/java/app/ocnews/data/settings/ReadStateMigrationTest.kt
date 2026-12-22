package app.ocnews.data.settings

import org.junit.Assert.assertEquals
import org.junit.Test

// The filter used to be a boolean. Upgrading must not quietly change what
// somebody was looking at, which is the kind of regression nobody reports as a
// bug - they just see the wrong list and blame the sync.
class ReadStateMigrationTest {
    @Test
    fun `stored state wins over the legacy boolean`() {
        assertEquals(ReadState.READ, migrateReadState("READ", true))
        assertEquals(ReadState.ALL, migrateReadState("ALL", true))
        assertEquals(ReadState.UNREAD, migrateReadState("UNREAD", false))
    }

    @Test
    fun `the legacy boolean decides before the new key exists`() {
        assertEquals(ReadState.UNREAD, migrateReadState(null, true))
        assertEquals(ReadState.ALL, migrateReadState(null, false))
    }

    @Test
    fun `a fresh install shows everything`() {
        assertEquals(ReadState.ALL, migrateReadState(null, null))
    }

    @Test
    fun `an unknown stored value falls back instead of crashing`() {
        // A downgrade, or a hand-edited preferences file.
        assertEquals(ReadState.ALL, migrateReadState("SOMETHING_ELSE", true))
    }

    @Test
    fun `wire values are what the API expects`() {
        assertEquals("unread", ReadState.UNREAD.wire)
        assertEquals("read", ReadState.READ.wire)
        assertEquals("all", ReadState.ALL.wire)
    }
}
