package com.swaroop.whatsappviewer.data

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.ZipInputStream

/**
 * Parses WhatsApp exported chat files (.txt or .zip containing .txt).
 *
 * Handles:
 * - Standard message format: "17/10/24, 10:37 pm - Sender: Message"
 * - Multi-line messages (lines that don't start with a timestamp are appended)
 * - System messages (lines with timestamp but no "Sender: " pattern)
 * - <Media omitted> detection
 * - Both 12h and 24h time formats
 * - Various date separators (/, -)
 *
 * Parsing runs line-by-line via BufferedReader for memory efficiency.
 */
class ChatParser {

    companion object {
        /**
         * Regex for a standard user message line:
         *   DD/MM/YY, HH:MM am/pm - Sender Name: message content
         *
         * Groups:
         *   1 = date (e.g. "17/10/24")
         *   2 = time (e.g. "10:37 pm")
         *   3 = sender name
         *   4 = message content
         */
        private val MESSAGE_REGEX = Regex(
            """^(\d{1,2}[/\-]\d{1,2}[/\-]\d{2,4}),\s(\d{1,2}:\d{2}(?:[\s\u202F\u00A0]?[aApP][mM])?)\s-\s(.+?):\s(.*)$"""
        )

        /**
         * Regex for system messages (no sender):
         *   DD/MM/YY, HH:MM am/pm - system message text
         *
         * Groups:
         *   1 = date
         *   2 = time
         *   3 = system message text
         */
        private val SYSTEM_REGEX = Regex(
            """^(\d{1,2}[/\-]\d{1,2}[/\-]\d{2,4}),\s(\d{1,2}:\d{2}(?:[\s\u202F\u00A0]?[aApP][mM])?)\s-\s(.*)$"""
        )

        /** Media omitted pattern. */
        private const val MEDIA_OMITTED = "<Media omitted>"

        /**
         * Various date-time formatters to handle different WhatsApp export formats.
         * WhatsApp uses locale-dependent formats, so we try multiple patterns.
         */
        private val DATE_FORMATTERS = listOf(
            DateTimeFormatter.ofPattern("d/M/yy, h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d/M/yy, h:mma", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d/M/yyyy, h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d/M/yyyy, h:mma", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yy, h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yy, h:mma", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yyyy, h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yyyy, h:mma", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d/M/yy, H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d/M/yyyy, H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yy, H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yyyy, H:mm", Locale.ENGLISH)
        )
    }

    /**
     * Parse a chat from an InputStream.
     * Automatically detects ZIP files (by trying ZIP first, falling back to plain text).
     *
     * @param inputStream The raw input stream from the content resolver.
     * @param isZip Whether this is a ZIP file.
     * @param onProgress Callback with progress fraction (0.0 to 1.0). Called periodically.
     * @return ParseResult containing all messages and the set of participants.
     */
    fun parse(
        inputStream: InputStream,
        isZip: Boolean = false,
        onProgress: ((Float) -> Unit)? = null
    ): ParseResult {
        val stream = if (isZip) {
            extractTxtFromZip(inputStream)
        } else {
            inputStream
        }

        return parseStream(stream, onProgress)
    }

    /**
     * Extracts the first .txt file from a ZIP archive.
     */
    private fun extractTxtFromZip(inputStream: InputStream): InputStream {
        val zipStream = ZipInputStream(inputStream)
        var entry = zipStream.nextEntry
        while (entry != null) {
            if (!entry.isDirectory && entry.name.endsWith(".txt", ignoreCase = true)) {
                // Return the ZipInputStream positioned at the .txt entry.
                // The caller reads from this stream, which reads from the zip entry.
                return zipStream
            }
            entry = zipStream.nextEntry
        }
        throw IllegalArgumentException("No .txt file found in the ZIP archive")
    }

    /**
     * Core parsing logic. Reads the stream line-by-line and builds ChatMessage objects.
     */
    private fun parseStream(
        inputStream: InputStream,
        onProgress: ((Float) -> Unit)? = null
    ): ParseResult {
        val messages = mutableListOf<ChatMessage>()
        val participants = mutableSetOf<String>()
        var messageId = 0
        var currentBuilder: MessageBuilder? = null

        val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
        var lineCount = 0

        reader.useLines { lines ->
            for (line in lines) {
                lineCount++

                // Report progress every 1000 lines
                if (lineCount % 1000 == 0) {
                    onProgress?.invoke(lineCount.toFloat()) // Will be normalized later
                }

                if (line.isBlank()) {
                    // Blank lines within multi-line messages
                    currentBuilder?.appendContent("\n")
                    continue
                }

                // Try to match as a new message
                val messageMatch = MESSAGE_REGEX.matchEntire(line)
                if (messageMatch != null) {
                    // Flush previous message
                    currentBuilder?.build()?.let { messages.add(it) }

                    val (dateStr, timeStr, sender, content) = messageMatch.destructured
                    participants.add(sender)

                    val dateTime = parseDateTime(dateStr, timeStr)
                    val isMedia = content.trim() == MEDIA_OMITTED

                    currentBuilder = MessageBuilder(
                        id = messageId++,
                        dateTime = dateTime,
                        sender = sender,
                        initialContent = content,
                        isSystemMessage = false,
                        isMediaOmitted = isMedia,
                        formattedTime = timeStr.trim().lowercase(Locale.ENGLISH),
                        formattedDate = dateStr
                    )
                    continue
                }

                // Try to match as a system message
                val systemMatch = SYSTEM_REGEX.matchEntire(line)
                if (systemMatch != null) {
                    // Flush previous message
                    currentBuilder?.build()?.let { messages.add(it) }

                    val (dateStr, timeStr, content) = systemMatch.destructured
                    val dateTime = parseDateTime(dateStr, timeStr)

                    currentBuilder = MessageBuilder(
                        id = messageId++,
                        dateTime = dateTime,
                        sender = "",
                        initialContent = content,
                        isSystemMessage = true,
                        isMediaOmitted = false,
                        formattedTime = timeStr.trim().lowercase(Locale.ENGLISH),
                        formattedDate = dateStr
                    )
                    continue
                }

                // Line doesn't match any pattern → it's a continuation of the previous message
                currentBuilder?.appendContent("\n$line")
            }
        }

        // Flush the last message
        currentBuilder?.build()?.let { messages.add(it) }

        // Normalize progress to 1.0
        onProgress?.invoke(1f)

        return ParseResult(
            messages = messages,
            participants = participants.toList().sorted()
        )
    }

    /**
     * Parses a date+time string trying multiple formatters.
     * Falls back to epoch start if nothing matches (shouldn't happen with valid exports).
     */
    private fun parseDateTime(dateStr: String, timeStr: String): LocalDateTime {
        // Aggressively clean invisible Unicode characters (LTR marks, narrow spaces, etc)
        // Keep only alphanumeric, colon, and standard space. Uppercase it for AM/PM matching.
        val cleanTimeStr = timeStr.replace(Regex("[^a-zA-Z0-9:\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim().uppercase(Locale.ENGLISH)
        val cleanDateStr = dateStr.replace('-', '/')
        val combined = "$cleanDateStr, $cleanTimeStr"

        for (formatter in DATE_FORMATTERS) {
            try {
                return LocalDateTime.parse(combined, formatter)
            } catch (_: Exception) {
                // Try next formatter
            }
        }
        // Fallback — shouldn't normally happen
        return LocalDateTime.of(2000, 1, 1, 0, 0)
    }

    /**
     * Internal builder that accumulates multi-line message content
     * before producing the final ChatMessage.
     */
    private class MessageBuilder(
        private val id: Int,
        private val dateTime: LocalDateTime,
        private val sender: String,
        private val initialContent: String,
        private val isSystemMessage: Boolean,
        private val isMediaOmitted: Boolean,
        private val formattedTime: String,
        private val formattedDate: String
    ) {
        private val contentBuilder = StringBuilder(initialContent)

        fun appendContent(text: String) {
            contentBuilder.append(text)
        }

        fun build(): ChatMessage = ChatMessage(
            id = id,
            dateTime = dateTime,
            sender = sender,
            content = contentBuilder.toString(),
            isSystemMessage = isSystemMessage,
            isMediaOmitted = isMediaOmitted,
            formattedTime = formattedTime,
            formattedDate = formattedDate
        )
    }
}
