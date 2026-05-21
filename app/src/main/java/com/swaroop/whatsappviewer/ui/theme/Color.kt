package com.swaroop.whatsappviewer.ui.theme

import androidx.compose.ui.graphics.Color

// ── WhatsApp Dark Theme Palette ──────────────────────────────────────────────

/** App bar / header background, also used for incoming bubbles. */
val AppBarBg = Color(0xFF202C33)

/** Main screen background behind the doodle. */
val ChatScreenBg = Color(0xFF0B141A)

/** Outgoing (right-side) message bubble. */
val OutgoingBubble = Color(0xFF005C4B)

/** Incoming (left-side) message bubble. */
val IncomingBubble = Color(0xFF202C33)

/** Primary text color for messages. */
val TextPrimary = Color(0xFFE9EDEF)

/** Secondary text color for timestamps, meta info, hints. */
val TextSecondary = Color(0xFF8696A0)

/** System message chip background. */
val SystemMsgBg = Color(0xFF182229)

/** System message chip text */
val SystemMsgText = Color(0xFFE7DEB4)

/** Search highlight overlay. */
val SearchHighlight = Color(0x66FFC107)

/** Active search match. */
val SearchHighlightActive = Color(0xCCFFC107)

/** Subtle divider. */
val Divider = Color(0xFF233138)

/** Date header chip background. */
val DateChipBg = Color(0xFF182229)

/** Date header chip text. */
val DateChipText = Color(0xFFE1DACC)

/** Search bar background */
val SearchBarBg = Color(0xFF13222C)

/** Icon tint in app bar. */
val IconTint = Color(0xFF8696A0)

/** Back arrow / active icons. */
val IconActive = Color(0xFFE9EDEF)

/**
 * Rotating sender name colors used in group chats.
 * These match WhatsApp's actual sender color palette.
 */
val SenderColors = listOf(
    Color(0xFFE06A53), // Red-orange
    Color(0xFF53BDEB), // Light blue
    Color(0xFF7CB342), // Green
    Color(0xFFE5A03A), // Amber
    Color(0xFF8E64C5), // Purple
    Color(0xFFCF6B8E), // Pink
    Color(0xFF00A89D), // Teal
    Color(0xFF4FC3F7), // Sky blue
    Color(0xFFFF8A65), // Deep orange
    Color(0xFF9CCC65), // Light green
)

/**
 * Returns a stable color for a given sender name.
 * Uses the hashCode to deterministically pick a color.
 */
fun senderColor(name: String): Color {
    val index = (name.hashCode().and(0x7FFFFFFF)) % SenderColors.size
    return SenderColors[index]
}
