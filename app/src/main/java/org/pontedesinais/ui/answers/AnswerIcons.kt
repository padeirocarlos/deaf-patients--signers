package org.pontedesinais.ui.answers

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Sick
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Maps the Material Symbols icon name a card uses (see content/cards.json) to a Compose
 * icon bundled in the app. A picture carries meaning for patients who cannot read, so a
 * card should always name an icon; the fallback is only a safety net.
 */
fun iconFor(name: String?): ImageVector = when (name) {
    "check" -> Icons.Rounded.Check
    "close" -> Icons.Rounded.Close
    "help" -> Icons.AutoMirrored.Rounded.HelpOutline
    "horizontal_rule" -> Icons.Rounded.HorizontalRule
    "waves" -> Icons.Rounded.Waves
    "bloodtype" -> Icons.Rounded.Bloodtype
    "monitor_heart" -> Icons.Rounded.MonitorHeart
    "medication" -> Icons.Rounded.Medication
    "air" -> Icons.Rounded.Air
    "more_horiz" -> Icons.Rounded.MoreHoriz
    "schedule" -> Icons.Rounded.Schedule
    "today" -> Icons.Rounded.Today
    "date_range" -> Icons.Rounded.DateRange
    "calendar_month" -> Icons.Rounded.CalendarMonth
    "sentiment_very_satisfied" -> Icons.Rounded.SentimentVerySatisfied
    "sentiment_satisfied" -> Icons.Rounded.SentimentSatisfied
    "sentiment_neutral" -> Icons.Rounded.SentimentNeutral
    "sentiment_dissatisfied" -> Icons.Rounded.SentimentDissatisfied
    "sentiment_very_dissatisfied" -> Icons.Rounded.SentimentVeryDissatisfied
    "sick" -> Icons.Rounded.Sick
    else -> Icons.Rounded.RadioButtonUnchecked
}
