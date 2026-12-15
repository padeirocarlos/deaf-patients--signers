package org.pontedesinais.stats

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * The one anonymous count we keep per session (FR-12, constitution rule 5). It holds NO
 * patient data — never a name, id, face or any answer: only the date, the facility, how
 * many cards were shown, and how many minutes the session took.
 */
@Serializable
data class SessionCount(
    val date: String,          // yyyy-MM-dd
    val facilityCode: String,
    val cardsShown: Int,
    val minutes: Int
)

/**
 * Appends one [SessionCount] per session to a small local file (JSON, one line each).
 * This is simpler than a database for append-only records (constitution rule 9); the
 * file never leaves the tablet.
 *
 * The file is injected so the logic can be unit-tested on the JVM with a temp file.
 */
class SessionCounter(private val file: File) {

    private val json = Json

    fun record(count: SessionCount) {
        file.parentFile?.mkdirs()
        file.appendText(json.encodeToString(count) + "\n")
    }

    /** All counts recorded so far (for tests and any later reporting). */
    fun all(): List<SessionCount> {
        if (!file.exists()) return emptyList()
        return file.readLines()
            .filter { it.isNotBlank() }
            .map { json.decodeFromString(SessionCount.serializer(), it) }
    }
}
