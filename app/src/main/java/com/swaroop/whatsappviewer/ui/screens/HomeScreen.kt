package com.swaroop.whatsappviewer.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.swaroop.whatsappviewer.data.ChatMetadata
import com.swaroop.whatsappviewer.ui.theme.AppBarBg
import com.swaroop.whatsappviewer.ui.theme.ChatScreenBg
import com.swaroop.whatsappviewer.ui.theme.Divider as DividerColor
import com.swaroop.whatsappviewer.ui.theme.OutgoingBubble
import com.swaroop.whatsappviewer.ui.theme.TextPrimary
import com.swaroop.whatsappviewer.ui.theme.TextSecondary
import com.swaroop.whatsappviewer.ui.theme.senderColor

/**
 * Home screen showing saved chats in a WhatsApp-style chat list.
 * Features:
 * - List of saved chats with avatar, title, last message preview, time
 * - FAB to import new chats
 * - Long press to delete a chat
 * - Empty state with import button when no chats saved
 */
@Composable
fun HomeScreen(
    savedChats: List<ChatMetadata>,
    onOpenFile: () -> Unit,
    onOpenChat: (ChatMetadata) -> Unit,
    onDeleteChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var chatToDelete by remember { mutableStateOf<ChatMetadata?>(null) }

    Box(modifier = modifier.fillMaxSize().background(ChatScreenBg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            HomeTopBar()

            if (savedChats.isEmpty()) {
                // Empty state
                EmptyHomeState(onOpenFile = onOpenFile)
            } else {
                // Chat list
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = savedChats,
                        key = { it.id }
                    ) { chat ->
                        ChatListItem(
                            metadata = chat,
                            onClick = { onOpenChat(chat) },
                            onLongClick = { chatToDelete = chat }
                        )
                    }
                }
            }
        }

        // FAB — always visible when there are chats
        if (savedChats.isNotEmpty()) {
            FloatingActionButton(
                onClick = onOpenFile,
                containerColor = OutgoingBubble,
                contentColor = TextPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Import chat"
                )
            }
        }
    }

    // Delete confirmation dialog
    chatToDelete?.let { chat ->
        AlertDialog(
            onDismissRequest = { chatToDelete = null },
            title = { Text("Delete chat?", color = TextPrimary) },
            text = {
                Text(
                    "Delete \"${chat.title}\"? This will remove the saved chat file.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteChat(chat.id)
                    chatToDelete = null
                }) {
                    Text("Delete", color = OutgoingBubble)
                }
            },
            dismissButton = {
                TextButton(onClick = { chatToDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = AppBarBg,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}

@Composable
private fun HomeTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(AppBarBg)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "WA Chat Viewer",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListItem(
    metadata: ChatMetadata,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(senderColor(metadata.title)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = metadata.title.take(1).uppercase(),
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = metadata.title,
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = metadata.lastMessageDate,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = metadata.lastMessage.replace("\n", " "),
                        color = TextSecondary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Message count badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(OutgoingBubble)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = formatCount(metadata.messageCount),
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Divider
        Divider(
            color = DividerColor,
            thickness = 0.5.dp,
            modifier = Modifier.padding(start = 82.dp)
        )
    }
}

@Composable
private fun EmptyHomeState(onOpenFile: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(OutgoingBubble.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = null,
                    tint = OutgoingBubble,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "No chats yet",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Import an exported WhatsApp chat (.txt or .zip) to view it in the original dark theme",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onOpenFile,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OutgoingBubble,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(52.dp)
                    .fillMaxWidth(0.7f)
            ) {
                Icon(
                    imageVector = Icons.Filled.FileOpen,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import Chat", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 100_000 -> "${count / 1000}K"
        count >= 10_000 -> "${count / 1000}K"
        count >= 1_000 -> String.format("%.1fK", count / 1000.0)
        else -> count.toString()
    }
}

// ── Loading Screen ───────────────────────────────────────────────────────────

@Composable
fun LoadingScreen(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300),
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ChatScreenBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            CircularProgressIndicator(
                color = OutgoingBubble,
                strokeWidth = 3.dp,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Parsing chat file…",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = OutgoingBubble,
                trackColor = DividerColor,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

// ── Error Screen ─────────────────────────────────────────────────────────────

@Composable
fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ChatScreenBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(text = "⚠️", fontSize = 48.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Something went wrong",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OutgoingBubble,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Go Back", fontSize = 14.sp)
            }
        }
    }
}

// ── User Selection Dialog ────────────────────────────────────────────────────

@Composable
fun UserSelectionDialog(
    participants: List<String>,
    preselected: String?,
    onUserSelected: (String) -> Unit
) {
    var selectedName by remember { mutableStateOf(preselected ?: participants.firstOrNull() ?: "") }

    Dialog(onDismissRequest = { /* Must select */ }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AppBarBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Who are you?",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Select your name to show your messages on the right side",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((participants.size.coerceAtMost(6) * 52).dp)
                ) {
                    items(participants) { name ->
                        val isSelected = name == selectedName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (isSelected) Modifier.border(
                                        1.dp, OutgoingBubble, RoundedCornerShape(8.dp)
                                    ) else Modifier
                                )
                                .background(
                                    if (isSelected) OutgoingBubble.copy(alpha = 0.15f)
                                    else ChatScreenBg.copy(alpha = 0.5f)
                                )
                                .clickable { selectedName = name }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) OutgoingBubble else DividerColor
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name.take(1).uppercase(),
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = name,
                                color = if (isSelected) TextPrimary else TextSecondary,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )

                            AnimatedVisibility(visible = isSelected, enter = fadeIn(), exit = fadeOut()) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = OutgoingBubble,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onUserSelected(selectedName) },
                    enabled = selectedName.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OutgoingBubble,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Continue", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
