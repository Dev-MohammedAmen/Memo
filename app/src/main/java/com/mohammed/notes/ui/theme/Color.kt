package com.mohammed.notes.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * "Ink" palette. One deep blue-black ground (the ink), five vivid note inks, and saffron as
 * the single loud action colour. The panels at the top of each screen are ink in both
 * schemes, so the brand reads the same in light and dark.
 *
 * Every note ink is light enough to carry [Ink] text at AA or better.
 */

// --- Brand ------------------------------------------------------------------

val Ink = Color(0xFF0F1B33)
val InkRaised = Color(0xFF16233F)
val Saffron = Color(0xFFFFCB47)
val Mint = Color(0xFF74EBD9)
val Coral = Color(0xFFFF9A84)
val Sky = Color(0xFF96C6FF)
val Orchid = Color(0xFFE3B0F2)

/** Text and icons on [Ink] panels. */
val OnInk = Color(0xFFF5F8FF)
val OnInkMuted = Color(0xFFB4C1DE)

/** The sheets a note can be written on. Order matters: neighbours are far apart in hue. */
val NoteInks = listOf(Saffron, Mint, Coral, Sky, Orchid)

/** Stable per note, so a card keeps its colour across sorting, filtering and restarts. */
fun noteInk(id: Int?): Color = NoteInks[(id ?: 0).mod(NoteInks.size)]

// --- Light scheme -----------------------------------------------------------

val RoyalInk = Color(0xFF1F3FC9)
val RoyalInkContainer = Color(0xFFDCE5FF)
val OnRoyalInkContainer = Color(0xFF10205E)
val SaffronText = Color(0xFF8A5A00)

val PaperBackground = Color(0xFFF2F5FB)
val PaperSurface = Color(0xFFFFFFFF)
val PaperInkMuted = Color(0xFF55617A)
val PaperOutline = Color(0xFF7886A1)
val PaperOutlineVariant = Color(0xFFD5DDEC)
val PaperContainer = Color(0xFFEAEFF9)
val PaperContainerHigh = Color(0xFFE1E8F5)
val PaperContainerHighest = Color(0xFFD7E0F0)

// --- Dark scheme ------------------------------------------------------------

val NightBackground = Color(0xFF0A1225)
val NightSurfaceVariant = Color(0xFF1D2C4D)
val NightOutline = Color(0xFF7687AD)
val NightOutlineVariant = Color(0xFF2C3D63)
val NightContainerLowest = Color(0xFF070D1B)
val NightContainerLow = Color(0xFF101B33)
val NightContainerHigh = Color(0xFF1D2C4D)
val NightContainerHighest = Color(0xFF26375D)
val MintContainer = Color(0xFF1C4A56)
val OnMintContainer = Color(0xFFB9F7EC)

// --- Errors -----------------------------------------------------------------

val ErrorLight = Color(0xFFB3261E)
val ErrorContainerLight = Color(0xFFF9DEDC)
val OnErrorContainerLight = Color(0xFF410E0B)

val ErrorDark = Color(0xFFFF9C94)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF55262C)
val OnErrorContainerDark = Color(0xFFFFDAD6)
