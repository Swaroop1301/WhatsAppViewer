package com.swaroop.whatsappviewer.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Metadata for a saved chat, persisted as JSON in internal storage.
 * Used to display the chat list on the home screen without re-parsing.
 */
data class ChatMetadata(
    val id: String,
    val title: String,
    val localUser: String,
    val participants: List<String>,
    val messageCount: Int,
    val lastMessage: String,
    val lastMessageTime: String,
    val lastMessageDate: String,
    val importedAt: Long
) {
    fun toJson(): String = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("localUser", localUser)
        put("participants", JSONArray(participants))
        put("messageCount", messageCount)
        put("lastMessage", lastMessage)
        put("lastMessageTime", lastMessageTime)
        put("lastMessageDate", lastMessageDate)
        put("importedAt", importedAt)
    }.toString(2)

    companion object {
        fun fromJson(json: String): ChatMetadata {
            val obj = JSONObject(json)
            val arr = obj.getJSONArray("participants")
            return ChatMetadata(
                id = obj.getString("id"),
                title = obj.getString("title"),
                localUser = obj.getString("localUser"),
                participants = (0 until arr.length()).map { arr.getString(it) },
                messageCount = obj.getInt("messageCount"),
                lastMessage = obj.optString("lastMessage", ""),
                lastMessageTime = obj.optString("lastMessageTime", ""),
                lastMessageDate = obj.optString("lastMessageDate", ""),
                importedAt = obj.getLong("importedAt")
            )
        }
    }
}
