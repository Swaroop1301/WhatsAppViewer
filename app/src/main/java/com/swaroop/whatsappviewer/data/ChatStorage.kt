package com.swaroop.whatsappviewer.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

/**
 * Handles persistence of imported WhatsApp chat files.
 *
 * Storage layout:
 *   filesDir/saved_chats/{chatId}/
 *     ├── chat.txt         — original exported file
 *     └── metadata.json    — chat metadata (title, participants, etc.)
 *
 * On import, the original file is copied to internal storage so it
 * survives across app restarts without needing re-import.
 */
class ChatStorage(private val context: Context) {

    private val chatsDir: File
        get() = File(context.filesDir, "saved_chats").also { it.mkdirs() }

    /**
     * Copies the user-selected file from the content URI into internal storage.
     * Returns the destination file.
     */
    fun saveChatFile(chatId: String, uri: Uri): File {
        val chatDir = File(chatsDir, chatId).also { it.mkdirs() }
        val destFile = File(chatDir, "chat.txt")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().buffered().use { output ->
                input.copyTo(output, bufferSize = 8192)
            }
        } ?: throw IllegalStateException("Could not read file from URI")
        return destFile
    }

    /** Saves chat metadata as JSON. */
    fun saveMetadata(metadata: ChatMetadata) {
        val chatDir = File(chatsDir, metadata.id).also { it.mkdirs() }
        File(chatDir, "metadata.json").writeText(metadata.toJson())
    }

    /** Loads metadata for all saved chats, sorted newest-first. */
    fun loadAllMetadata(): List<ChatMetadata> {
        return chatsDir.listFiles()?.mapNotNull { dir ->
            if (!dir.isDirectory) return@mapNotNull null
            val metaFile = File(dir, "metadata.json")
            if (!metaFile.exists()) return@mapNotNull null
            try {
                ChatMetadata.fromJson(metaFile.readText())
            } catch (_: Exception) {
                null
            }
        }?.sortedByDescending { it.importedAt } ?: emptyList()
    }

    /** Returns an InputStream to the saved chat file for re-parsing. */
    fun getChatInputStream(chatId: String): InputStream {
        val file = File(chatsDir, "$chatId/chat.txt")
        if (!file.exists()) throw IllegalStateException("Chat file not found: $chatId")
        return FileInputStream(file)
    }

    /** Deletes a saved chat and all its files. */
    fun deleteChat(chatId: String) {
        File(chatsDir, chatId).deleteRecursively()
    }

    /** Checks whether a given chat ID already exists in storage. */
    fun chatExists(chatId: String): Boolean {
        return File(chatsDir, "$chatId/metadata.json").exists()
    }
}
