package com.swaroop.whatsappviewer.data

import java.time.LocalDateTime

/**
 * Represents a single parsed WhatsApp chat message.
 *
 * All display-ready strings (formattedTime, formattedDate) are pre-computed
 * at parse time to avoid repeated formatting during recomposition.
 */
data class ChatMessage(
    val id: Int,
    val dateTime: LocalDateTime,
    val sender: String,
    val content: String,
    val isSystemMessage: Boolean,
    val isMediaOmitted: Boolean,
    val formattedTime: String,
    val formattedDate: String
)

/**
 * Result of parsing a WhatsApp export file.
 */
data class ParseResult(
    val messages: List<ChatMessage>,
    val participants: List<String>
)

/**
 * Represents a single item in the chat list, which can be either
 * a message, a date header, or a system message rendered differently.
 */
sealed class ChatListItem {
    data class DateHeader(val date: String) : ChatListItem()
    data class Message(val message: ChatMessage) : ChatListItem()
}
