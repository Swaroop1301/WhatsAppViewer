package com.swaroop.whatsappviewer.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swaroop.whatsappviewer.data.ChatListItem
import com.swaroop.whatsappviewer.ui.components.ChatBubble
import com.swaroop.whatsappviewer.ui.components.ChatTopBar
import com.swaroop.whatsappviewer.ui.components.DateHeader
import com.swaroop.whatsappviewer.ui.components.SystemMessage
import com.swaroop.whatsappviewer.ui.theme.AppBarBg
import com.swaroop.whatsappviewer.ui.theme.ChatScreenBg
import com.swaroop.whatsappviewer.ui.theme.DateChipBg
import com.swaroop.whatsappviewer.ui.theme.DateChipText
import com.swaroop.whatsappviewer.ui.theme.OutgoingBubble
import com.swaroop.whatsappviewer.ui.theme.TextPrimary
import com.swaroop.whatsappviewer.viewmodel.ChatUiState
import com.swaroop.whatsappviewer.viewmodel.ChatViewModel

/**
 * Main chat screen with:
 * - Fixed doodle background
 * - LazyColumn with stable keys for 60fps scrolling
 * - Floating sticky date header showing current viewing date
 * - Scroll-to-bottom FAB
 * - Search integration with highlighting
 * - Blue double ticks on outgoing messages
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    state: ChatUiState.Loaded,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val searchState by viewModel.searchState.collectAsState()
    val scrollToMessageId by viewModel.scrollToMessageId.collectAsState()
    val scrollToBottom by viewModel.scrollToBottom.collectAsState()
    val listState = rememberLazyListState()
    var showDatePicker by remember { mutableStateOf(false) }

    // Scroll to search match
    LaunchedEffect(scrollToMessageId) {
        scrollToMessageId?.let { targetId ->
            val index = state.chatItems.indexOfFirst { item ->
                item is ChatListItem.Message && item.message.id == targetId
            }
            if (index >= 0) {
                listState.scrollToItem(index)
            }
            viewModel.consumeScrollTarget()
        }
    }

    // Scroll to bottom
    LaunchedEffect(scrollToBottom) {
        if (scrollToBottom) {
            val lastIndex = state.chatItems.size - 1
            if (lastIndex >= 0) {
                listState.scrollToItem(lastIndex)
            }
            viewModel.consumeScrollToBottom()
        }
    }

    // ── Derived states for floating date and scroll FAB ──

    /** The date of the first visible item — shown as a floating sticky header. */
    val floatingDate by remember(state.chatItems) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            findDateForIndex(state.chatItems, firstIdx)
        }
    }

    /** Whether to show the scroll-to-bottom FAB. */
    val showScrollFab by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 10 && lastVisible < total - 5
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top bar
        ChatTopBar(
            chatTitle = state.chatTitle,
            messageCount = state.messageCount,
            searchState = searchState,
            onBackClick = onBack,
            onSearchClick = { viewModel.openSearch() },
            onSearchClose = { viewModel.closeSearch() },
            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
            onPreviousMatch = { viewModel.previousMatch() },
            onNextMatch = { viewModel.nextMatch() },
            onDateSearchClick = { showDatePicker = true },
            onScrollToBottomClick = { viewModel.requestScrollToBottom() },
            onDeleteChatClick = { viewModel.deleteChat(state.chatId) },
            modifier = Modifier.fillMaxWidth()
        )

        // Chat area
        Box(modifier = Modifier.fillMaxSize()) {
            // Fixed doodle background
            ChatBackground()

            // Message list
            MessageList(
                items = state.chatItems,
                viewModel = viewModel,
                searchQuery = searchState.query,
                listState = listState
            )

            // ── Floating sticky date header ──
            androidx.compose.animation.AnimatedVisibility(
                visible = floatingDate.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = floatingDate,
                    color = DateChipText,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DateChipBg.copy(alpha = 0.92f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            // ── Scroll to bottom FAB ──
            androidx.compose.animation.AnimatedVisibility(
                visible = showScrollFab,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                FloatingActionButton(
                    onClick = { viewModel.requestScrollToBottom() },
                    containerColor = AppBarBg,
                    contentColor = TextPrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp),
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardDoubleArrowDown,
                        contentDescription = "Scroll to bottom",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                val context = LocalContext.current
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        viewModel.scrollToDate(millis)
                        showDatePicker = false
                    } else {
                        android.widget.Toast.makeText(context, "Please select a date", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * Finds the date string for a given list index by walking backwards
 * to the nearest DateHeader.
 */
private fun findDateForIndex(items: List<ChatListItem>, index: Int): String {
    if (items.isEmpty() || index < 0) return ""
    val safeIndex = index.coerceAtMost(items.size - 1)
    for (i in safeIndex downTo 0) {
        when (val item = items[i]) {
            is ChatListItem.DateHeader -> return item.date
            is ChatListItem.Message -> {
                // Use the message's date as fallback
                return item.message.formattedDate
            }
        }
    }
    return ""
}

@Composable
private fun ChatBackground() {
    val context = LocalContext.current
    val drawableId = remember {
        try {
            val id = context.resources.getIdentifier(
                "chat_bg_doodle", "drawable", context.packageName
            )
            if (id != 0) id else null
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatScreenBg)
    ) {
        if (drawableId != null) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.06f,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MessageList(
    items: List<ChatListItem>,
    viewModel: ChatViewModel,
    searchQuery: String,
    listState: LazyListState
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 4.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(
            items = items,
            key = { index, item ->
                when (item) {
                    is ChatListItem.DateHeader -> "date_${item.date}_$index"
                    is ChatListItem.Message -> "msg_${item.message.id}"
                }
            }
        ) { index, item ->
            when (item) {
                is ChatListItem.DateHeader -> {
                    DateHeader(date = item.date)
                }
                is ChatListItem.Message -> {
                    val msg = item.message

                    if (msg.isSystemMessage) {
                        SystemMessage(text = msg.content)
                    } else {
                        val isOutgoing = viewModel.isOutgoing(msg.sender)
                        val previousMessage = findPreviousMessage(items, index)
                        val showTail = previousMessage == null ||
                                previousMessage.sender != msg.sender ||
                                previousMessage.isSystemMessage
                        val showSenderName = !isOutgoing && showTail

                        ChatBubble(
                            content = msg.content,
                            sender = msg.sender,
                            formattedTime = msg.formattedTime,
                            isOutgoing = isOutgoing,
                            showTail = showTail,
                            showSenderName = showSenderName,
                            isMediaOmitted = msg.isMediaOmitted,
                            isSearchMatch = viewModel.isSearchMatch(msg.id),
                            isActiveSearchMatch = viewModel.isActiveMatch(msg.id),
                            searchQuery = searchQuery
                        )
                    }
                }
            }
        }
    }
}

private fun findPreviousMessage(
    items: List<ChatListItem>,
    currentIndex: Int
): com.swaroop.whatsappviewer.data.ChatMessage? {
    for (i in (currentIndex - 1) downTo 0) {
        when (val item = items[i]) {
            is ChatListItem.Message -> return item.message
            is ChatListItem.DateHeader -> continue
        }
    }
    return null
}
