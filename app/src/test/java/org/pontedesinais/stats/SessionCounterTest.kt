package org.pontedesinais.stats

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * T017 / FR-12: one anonymous count is saved per session, and it carries no patient data.
 */
class SessionCounterTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `records one line per session and reads them back`() {
        val counter = SessionCounter(File(tmp.root, "stats/session_counts.jsonl"))
        counter.record(SessionCount("2026-12-15", "DEMO", 12, 4))
        counter.record(SessionCount("2026-12-15", "DEMO", 30, 7))

        val all = counter.all()
        assertEquals(2, all.size)
        assertEquals(12, all[0].cardsShown)
        assertEquals(7, all[1].minutes)
    }

    @Test
    fun `the saved record holds no patient data`() {
        val file = File(tmp.root, "counts.jsonl")
        SessionCounter(file).record(SessionCount("2026-12-15", "DEMO", 5, 2))
        val text = file.readText()
        // Only the four allowed fields are present.
        listOf("date", "facilityCode", "cardsShown", "minutes").forEach {
            assert(text.contains(it)) { "missing field $it" }
        }
        listOf("name", "answer", "id", "photo", "face").forEach {
            assertFalse("record must not contain '$it'", text.contains("\"$it\""))
        }
    }
}
