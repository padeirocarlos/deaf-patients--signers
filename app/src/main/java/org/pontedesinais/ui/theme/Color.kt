package org.pontedesinais.ui.theme

import androidx.compose.ui.graphics.Color
import org.pontedesinais.content.OptionColor

/**
 * The colours of Ponte de Sinais.
 *
 * The three answer colours are FIXED by the constitution (section 3) and must never
 * change or move: green = Sim, red = Não, gray = Não sei. Patients learn the pattern
 * once, so meaning never depends on reading. Shades are chosen for strong contrast on
 * the paper surface and for large white labels on top.
 */

// Brand / chrome
val Paper = Color(0xFFF7F4EF)       // warm off-white surface
val Ink = Color(0xFF1E2A30)         // main text
val InkSoft = Color(0xFF55636B)     // secondary text / subtitles
val BrandTeal = Color(0xFF1B5E6B)   // headers, nurse chrome
val BrandSand = Color(0xFFF2B705)   // small accents only

// Flag banners on the nurse summary
val UrgentRed = Color(0xFFBE2F26)     // red, urgent flags at the top (AC-7)
val WarningAmber = Color(0xFFF4B400)  // yellow, warnings (AC-6)

// Fixed answer colours (background + the label that sits on it)
val SimGreen = Color(0xFF1F7A3D)
val NaoRed = Color(0xFFBE2F26)
val NaoSeiGray = Color(0xFF5C6672)
val NeutralOption = Color(0xFF14505C)
val OnAnswer = Color(0xFFFFFFFF)

/** The fill colour for an option, from its fixed semantic colour. */
fun fillFor(color: OptionColor): Color = when (color) {
    OptionColor.GREEN -> SimGreen
    OptionColor.RED -> NaoRed
    OptionColor.GRAY -> NaoSeiGray
    OptionColor.NEUTRAL -> NeutralOption
}
