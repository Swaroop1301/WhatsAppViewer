package com.swaroop.whatsappviewer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swaroop.whatsappviewer.ui.theme.AppBarBg
import com.swaroop.whatsappviewer.ui.theme.ChatScreenBg
import com.swaroop.whatsappviewer.ui.theme.IconActive
import com.swaroop.whatsappviewer.ui.theme.IconTint
import com.swaroop.whatsappviewer.ui.theme.OutgoingBubble
import com.swaroop.whatsappviewer.ui.theme.SearchBarBg
import com.swaroop.whatsappviewer.ui.theme.TextPrimary
import com.swaroop.whatsappviewer.ui.theme.TextSecondary
import com.swaroop.whatsappviewer.viewmodel.SearchState

/**
 * Top app bar with two modes:
 * 1. Normal: back arrow, avatar, title, search icon, overflow menu
 * 2. Search: text field with navigation arrows and match counter
 */
@Composable
fun ChatTopBar(
    chatTitle: String,
    messageCount: Int,
    searchState: SearchState,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSearchClose: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPreviousMatch: () -> Unit,
    onNextMatch: () -> Unit,
    onDateSearchClick: () -> Unit,
    onScrollToBottomClick: () -> Unit,
    onDeleteChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(AppBarBg)) {
        AnimatedVisibility(
            visible = !searchState.isActive,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NormalTopBar(
                chatTitle = chatTitle,
                messageCount = messageCount,
                onBackClick = onBackClick,
                onSearchClick = onSearchClick,
                onDateSearchClick = onDateSearchClick,
                onScrollToBottomClick = onScrollToBottomClick,
                onDeleteChatClick = onDeleteChatClick
            )
        }

        AnimatedVisibility(
            visible = searchState.isActive,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            SearchTopBar(
                searchState = searchState,
                onClose = onSearchClose,
                onQueryChange = onSearchQueryChange,
                onPreviousMatch = onPreviousMatch,
                onNextMatch = onNextMatch
            )
        }
    }
}

@Composable
private fun NormalTopBar(
    chatTitle: String,
    messageCount: Int,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onDateSearchClick: () -> Unit,
    onScrollToBottomClick: () -> Unit,
    onDeleteChatClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back arrow
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = IconActive
            )
        }

        // Avatar circle
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(OutgoingBubble),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = chatTitle.take(1).uppercase(),
                color = TextPrimary,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Title and subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chatTitle,
                color = TextPrimary,
                fontSize = 18.sp,
                maxLines = 1
            )
            Text(
                text = "$messageCount messages",
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        // Search icon
        IconButton(onClick = onSearchClick) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = IconTint
            )
        }

        // Overflow menu
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More options",
                    tint = IconTint
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(AppBarBg)
            ) {
                DropdownMenuItem(
                    text = { Text("Search by date", color = TextPrimary, fontSize = 15.sp) },
                    onClick = {
                        menuExpanded = false
                        onDateSearchClick()
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = IconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = MenuDefaults.itemColors(
                        textColor = TextPrimary
                    )
                )
                DropdownMenuItem(
                    text = { Text("Go to bottom", color = TextPrimary, fontSize = 15.sp) },
                    onClick = {
                        menuExpanded = false
                        onScrollToBottomClick()
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.KeyboardDoubleArrowDown,
                            contentDescription = null,
                            tint = IconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = MenuDefaults.itemColors(
                        textColor = TextPrimary
                    )
                )
                DropdownMenuItem(
                    text = { Text("Delete chat", color = TextPrimary, fontSize = 15.sp) },
                    onClick = {
                        menuExpanded = false
                        onDeleteChatClick()
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            tint = IconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = MenuDefaults.itemColors(
                        textColor = TextPrimary
                    )
                )
            }
        }
    }
}

@Composable
private fun SearchTopBar(
    searchState: SearchState,
    onClose: () -> Unit,
    onQueryChange: (String) -> Unit,
    onPreviousMatch: () -> Unit,
    onNextMatch: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val hintText = "Search…"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Close search
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Close search",
                tint = IconActive
            )
        }

        // Search text field
        Box(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SearchBarBg)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (searchState.query.isEmpty()) {
                Text(
                    text = hintText,
                    color = TextSecondary,
                    fontSize = 16.sp
                )
            }
            BasicTextField(
                value = searchState.query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = TextPrimary,
                    fontSize = 16.sp
                ),
                cursorBrush = SolidColor(OutgoingBubble),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        }

        // Match counter
        if (searchState.query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (searchState.totalMatches > 0) {
                    "${searchState.currentMatchIndex + 1}/${searchState.totalMatches}"
                } else "0",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        // Navigation arrows
        Row(horizontalArrangement = Arrangement.End) {
            IconButton(
                onClick = onPreviousMatch,
                enabled = searchState.totalMatches > 0
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Previous",
                    tint = if (searchState.totalMatches > 0) IconActive else IconTint
                )
            }
            IconButton(
                onClick = onNextMatch,
                enabled = searchState.totalMatches > 0
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Next",
                    tint = if (searchState.totalMatches > 0) IconActive else IconTint
                )
            }
        }
    }
}
