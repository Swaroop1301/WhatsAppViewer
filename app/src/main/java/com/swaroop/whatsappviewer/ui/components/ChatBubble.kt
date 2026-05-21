package com.swaroop.whatsappviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.swaroop.whatsappviewer.ui.theme.IncomingBubble
import com.swaroop.whatsappviewer.ui.theme.OutgoingBubble
import com.swaroop.whatsappviewer.ui.theme.SearchHighlight
import com.swaroop.whatsappviewer.ui.theme.SearchHighlightActive
import com.swaroop.whatsappviewer.ui.theme.TextPrimary
import com.swaroop.whatsappviewer.ui.theme.TextSecondary
import com.swaroop.whatsappviewer.ui.theme.senderColor

/** WhatsApp blue tick color */
private val BlueTick = Color(0xFF53BDEB)

/**
 * WhatsApp-style chat bubble with:
 * - Outgoing (right, green) / incoming (left, dark) alignment
 * - Custom tail on first message in a consecutive sender block
 * - Sender name label (group chats)
 * - Blue double ticks (✓✓) on outgoing messages
 * - Inline timestamp
 * - Media omitted placeholder
 * - Search highlight border
 */
@Composable
fun ChatBubble(
    content: String,
    sender: String,
    formattedTime: String,
    isOutgoing: Boolean,
    showTail: Boolean,
    showSenderName: Boolean,
    isMediaOmitted: Boolean,
    isSearchMatch: Boolean,
    isActiveSearchMatch: Boolean,
    searchQuery: String,
    modifier: Modifier = Modifier
) {
    val bubbleColor = if (isOutgoing) OutgoingBubble else IncomingBubble
    val tailWidth = 8.dp
    val bubbleShape = if (showTail) {
        BubbleWithTailShape(isOutgoing = isOutgoing, tailWidth = tailWidth)
    } else {
        BubbleShape(isOutgoing = isOutgoing)
    }

    val borderModifier = when {
        isActiveSearchMatch -> Modifier.border(2.dp, SearchHighlightActive, bubbleShape)
        isSearchMatch -> Modifier.border(1.dp, SearchHighlight, bubbleShape)
        else -> Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (isOutgoing) 60.dp else if (showTail) 2.dp else 10.dp,
                end = if (isOutgoing) {
                    if (showTail) 2.dp else 10.dp
                } else 60.dp,
                top = if (showTail) 4.dp else 1.dp,
                bottom = 1.dp
            ),
        horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 80.dp, max = 320.dp)
                .clip(bubbleShape)
                .then(borderModifier)
                .background(bubbleColor)
                .padding(
                    start = if (!isOutgoing && showTail) tailWidth + 6.dp else 8.dp,
                    end = if (isOutgoing && showTail) tailWidth + 6.dp else 8.dp,
                    top = 5.dp,
                    bottom = 5.dp
                )
        ) {
            Column {
                // Sender name (group chat style)
                if (showSenderName && !isOutgoing && sender.isNotEmpty()) {
                    Text(
                        text = sender,
                        style = MaterialTheme.typography.labelLarge,
                        color = senderColor(sender),
                        maxLines = 1,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                if (isMediaOmitted) {
                    MediaOmittedContent(formattedTime = formattedTime, isOutgoing = isOutgoing)
                } else {
                    MessageContent(
                        content = content,
                        formattedTime = formattedTime,
                        isOutgoing = isOutgoing,
                        searchQuery = searchQuery,
                        isSearchMatch = isSearchMatch
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageContent(
    content: String,
    formattedTime: String,
    isOutgoing: Boolean,
    searchQuery: String,
    isSearchMatch: Boolean
) {
    val annotatedText = if (isSearchMatch && searchQuery.isNotEmpty()) {
        buildHighlightedText(content, searchQuery)
    } else {
        AnnotatedString(content)
    }

    Column {
        Text(
            text = annotatedText,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
        )

        // Timestamp row with blue ticks for outgoing
        Row(
            modifier = Modifier.align(Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall,
                color = if (isOutgoing) TextSecondary.copy(alpha = 0.85f) else TextSecondary,
            )
            // Blue double tick for outgoing messages
            if (isOutgoing) {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = "Read",
                    tint = BlueTick,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MediaOmittedContent(
    formattedTime: String,
    isOutgoing: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Image,
            contentDescription = "Media",
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Media omitted",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formattedTime,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
        if (isOutgoing) {
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Filled.DoneAll,
                contentDescription = "Read",
                tint = BlueTick,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun buildHighlightedText(content: String, query: String): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(content)
    return buildAnnotatedString {
        append(content)
        val lowerContent = content.lowercase()
        val lowerQuery = query.lowercase()
        var startIndex = 0
        while (true) {
            val index = lowerContent.indexOf(lowerQuery, startIndex)
            if (index == -1) break
            addStyle(
                style = SpanStyle(background = SearchHighlight),
                start = index,
                end = index + query.length
            )
            startIndex = index + 1
        }
    }
}

// ── Custom Bubble Shapes ─────────────────────────────────────────────────────

private class BubbleShape(private val isOutgoing: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = with(density) { 10.dp.toPx() }
        val smallRadius = with(density) { 4.dp.toPx() }
        val path = Path().apply {
            if (isOutgoing) {
                addRoundRect(
                    RoundRect(
                        left = 0f, top = 0f, right = size.width, bottom = size.height,
                        topLeftCornerRadius = CornerRadius(radius),
                        topRightCornerRadius = CornerRadius(smallRadius),
                        bottomLeftCornerRadius = CornerRadius(radius),
                        bottomRightCornerRadius = CornerRadius(radius)
                    )
                )
            } else {
                addRoundRect(
                    RoundRect(
                        left = 0f, top = 0f, right = size.width, bottom = size.height,
                        topLeftCornerRadius = CornerRadius(smallRadius),
                        topRightCornerRadius = CornerRadius(radius),
                        bottomLeftCornerRadius = CornerRadius(radius),
                        bottomRightCornerRadius = CornerRadius(radius)
                    )
                )
            }
        }
        return Outline.Generic(path)
    }
}

private class BubbleWithTailShape(
    private val isOutgoing: Boolean,
    private val tailWidth: Dp
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { 10.dp.toPx() }
        val tw = with(density) { tailWidth.toPx() }
        val th = with(density) { 12.dp.toPx() }
        val path = Path()

        if (isOutgoing) {
            val bw = size.width - tw
            path.apply {
                moveTo(r, 0f)
                lineTo(bw, 0f)
                lineTo(size.width, 0f)
                quadraticTo(bw, th * 0.3f, bw, th)
                lineTo(bw, size.height - r)
                quadraticTo(bw, size.height, bw - r, size.height)
                lineTo(r, size.height)
                quadraticTo(0f, size.height, 0f, size.height - r)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
                close()
            }
        } else {
            val bx = tw
            path.apply {
                moveTo(0f, 0f)
                lineTo(bx, 0f)
                lineTo(size.width - r, 0f)
                quadraticTo(size.width, 0f, size.width, r)
                lineTo(size.width, size.height - r)
                quadraticTo(size.width, size.height, size.width - r, size.height)
                lineTo(bx + r, size.height)
                quadraticTo(bx, size.height, bx, size.height - r)
                lineTo(bx, th)
                quadraticTo(bx, th * 0.3f, 0f, 0f)
                close()
            }
        }

        return Outline.Generic(path)
    }
}
