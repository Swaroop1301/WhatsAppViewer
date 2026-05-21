package com.swaroop.whatsappviewer.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.swaroop.whatsappviewer.data.ChatListItem
import com.swaroop.whatsappviewer.data.ChatMessage
import com.swaroop.whatsappviewer.data.ChatMetadata
import com.swaroop.whatsappviewer.data.ChatParser
import com.swaroop.whatsappviewer.data.ChatStorage
import com.swaroop.whatsappviewer.data.ParseResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import android.widget.Toast

// ── UI State ─────────────────────────────────────────────────────────────────

sealed class ChatUiState {
    /** Home screen showing saved chats. */
    data class Home(val savedChats: List<ChatMetadata>) : ChatUiState()

    /** File is being parsed. */
    data class Loading(val progress: Float = 0f) : ChatUiState()

    /** Parsing complete — user must select their identity (new import only). */
    data class SelectUser(
        val participants: List<String>,
        val preselected: String?,
        val chatId: String
    ) : ChatUiState()

    /** Chat is ready to display. */
    data class Loaded(
        val chatItems: List<ChatListItem>,
        val chatTitle: String,
        val messageCount: Int,
        val localUser: String,
        val chatId: String
    ) : ChatUiState()

    /** An error occurred during parsing. */
    data class Error(val message: String) : ChatUiState()
}

// ── Search State ─────────────────────────────────────────────────────────────

data class SearchState(
    val isActive: Boolean = false,
    val query: String = "",
    val matchedMessageIds: List<Int> = emptyList(),
    val currentMatchIndex: Int = -1,
    val totalMatches: Int = 0
) {
    val currentMatchId: Int?
        get() = if (currentMatchIndex in matchedMessageIds.indices) {
            matchedMessageIds[currentMatchIndex]
        } else null
}

// ── ViewModel ────────────────────────────────────────────────────────────────

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val parser = ChatParser()
    val storage = ChatStorage(application)

    // Full parsed message list (never filtered — used for search)
    private var allMessages: List<ChatMessage> = emptyList()

    private var currentChatId: String = ""
    private var currentSourceUri: Uri? = null
    private var localUser: String = ""

    // ── State flows ──

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Home(emptyList()))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchState())
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _scrollToMessageId = MutableStateFlow<Int?>(null)
    val scrollToMessageId: StateFlow<Int?> = _scrollToMessageId.asStateFlow()

    /** Emits true when UI should scroll to bottom. */
    private val _scrollToBottom = MutableStateFlow(false)
    val scrollToBottom: StateFlow<Boolean> = _scrollToBottom.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadSavedChats()
    }

    // ── Saved Chats ──────────────────────────────────────────────────────────

    /** Loads all saved chat metadata and updates the Home state. */
    fun loadSavedChats() {
        viewModelScope.launch {
            val chats = withContext(Dispatchers.IO) {
                storage.loadAllMetadata()
            }
            // Only update if we're on the Home screen
            val current = _uiState.value
            if (current is ChatUiState.Home || current is ChatUiState.Error) {
                _uiState.value = ChatUiState.Home(chats)
            }
        }
    }

    // ── File Loading (New Import) ────────────────────────────────────────────

    /**
     * Imports a new chat file:
     * 1. Copies file to internal storage
     * 2. Parses it
     * 3. Shows user selection dialog
     */
    fun loadFile(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = ChatUiState.Loading(0f)

            try {
                val chatId = UUID.randomUUID().toString().take(12)
                currentChatId = chatId
                currentSourceUri = uri

                // Step 1: Copy to internal storage
                withContext(Dispatchers.IO) {
                    storage.saveChatFile(chatId, uri)
                }

                // Step 2: Parse from internal storage
                val result = parseFromStorage(chatId)

                allMessages = result.messages

                if (result.messages.isEmpty()) {
                    storage.deleteChat(chatId)
                    _uiState.value = ChatUiState.Error("No messages found in the file")
                    return@launch
                }

                // Pre-select "Swaroop Mandal" if found
                val preselected = result.participants.find {
                    it.equals("Swaroop Mandal", ignoreCase = true)
                }

                _uiState.value = ChatUiState.SelectUser(
                    participants = result.participants,
                    preselected = preselected,
                    chatId = chatId
                )
            } catch (e: Exception) {
                _uiState.value = ChatUiState.Error(
                    e.message ?: "Unknown error while importing"
                )
            }
        }
    }

    /**
     * Opens a previously saved chat:
     * 1. Re-parses from internal storage
     * 2. Skips user selection (uses saved localUser)
     * 3. Goes straight to Loaded state
     */
    fun openSavedChat(metadata: ChatMetadata) {
        viewModelScope.launch {
            _uiState.value = ChatUiState.Loading(0f)

            try {
                currentChatId = metadata.id
                localUser = metadata.localUser

                val result = parseFromStorage(metadata.id)
                allMessages = result.messages

                if (result.messages.isEmpty()) {
                    _uiState.value = ChatUiState.Error("Chat file appears to be empty")
                    return@launch
                }

                val chatItems = buildChatItemList(allMessages)

                _uiState.value = ChatUiState.Loaded(
                    chatItems = chatItems,
                    chatTitle = metadata.title,
                    messageCount = allMessages.size,
                    localUser = localUser,
                    chatId = metadata.id
                )
            } catch (e: Exception) {
                _uiState.value = ChatUiState.Error(
                    e.message ?: "Failed to load saved chat"
                )
            }
        }
    }

    /** Parses a chat file from internal storage. */
    private suspend fun parseFromStorage(chatId: String): ParseResult {
        return withContext(Dispatchers.IO) {
            storage.getChatInputStream(chatId).use { stream ->
                parser.parse(
                    inputStream = stream,
                    isZip = false,
                    onProgress = { linesProcessed ->
                        val approx = (linesProcessed / 100_000f).coerceAtMost(0.95f)
                        _uiState.value = ChatUiState.Loading(approx)
                    }
                )
            }
        }
    }

    // ── User Selection ───────────────────────────────────────────────────────

    /**
     * Called when the user selects their identity from the participant list.
     * Saves metadata and transitions to the Loaded state.
     */
    fun selectLocalUser(userName: String) {
        localUser = userName
        val chatItems = buildChatItemList(allMessages)

        val otherParticipants = allMessages
            .map { it.sender }
            .filter { it.isNotEmpty() && !it.equals(userName, ignoreCase = true) }
            .distinct()

        val chatTitle = when {
            otherParticipants.size == 1 -> otherParticipants.first()
            otherParticipants.size <= 3 -> otherParticipants.joinToString(", ")
            otherParticipants.isEmpty() -> "Chat"
            else -> "${otherParticipants.take(2).joinToString(", ")} +${otherParticipants.size - 2}"
        }

        val lastMsg = allMessages.lastOrNull()

        // Save metadata for persistence
        val metadata = ChatMetadata(
            id = currentChatId,
            title = chatTitle,
            localUser = userName,
            participants = allMessages.map { it.sender }.filter { it.isNotEmpty() }.distinct(),
            messageCount = allMessages.size,
            lastMessage = lastMsg?.content?.take(100) ?: "",
            lastMessageTime = lastMsg?.formattedTime ?: "",
            lastMessageDate = lastMsg?.formattedDate ?: "",
            importedAt = System.currentTimeMillis()
        )

        viewModelScope.launch(Dispatchers.IO) {
            storage.saveMetadata(metadata)
        }

        _uiState.value = ChatUiState.Loaded(
            chatItems = chatItems,
            chatTitle = chatTitle,
            messageCount = allMessages.size,
            localUser = userName,
            chatId = currentChatId
        )
    }

    // ── Chat Item List Building ──────────────────────────────────────────────

    private fun buildChatItemList(messages: List<ChatMessage>): List<ChatListItem> {
        if (messages.isEmpty()) return emptyList()

        val items = mutableListOf<ChatListItem>()
        var lastDate = ""

        for (msg in messages) {
            if (msg.formattedDate != lastDate) {
                items.add(ChatListItem.DateHeader(msg.formattedDate))
                lastDate = msg.formattedDate
            }
            items.add(ChatListItem.Message(msg))
        }

        return items
    }

    // ── Delete Chat ──────────────────────────────────────────────────────────

    fun deleteChat(chatId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            storage.deleteChat(chatId)
        }
        goHome()
    }

    // ── Search ───────────────────────────────────────────────────────────────

    /** Activates text search mode. */
    fun openSearch() {
        _searchState.value = SearchState(isActive = true)
    }

    /** Deactivates search mode and clears results. */
    fun closeSearch() {
        searchJob?.cancel()
        _searchState.value = SearchState()
        _scrollToMessageId.value = null
    }

    /** Updates the search query and triggers a search. */
    fun updateSearchQuery(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchState.value = _searchState.value.copy(
                query = query,
                matchedMessageIds = emptyList(),
                currentMatchIndex = -1,
                totalMatches = 0
            )
            return
        }

        _searchState.value = _searchState.value.copy(query = query)

        searchJob = viewModelScope.launch {
            val matches = withContext(Dispatchers.Default) {
                val lowerQuery = query.lowercase().trim()
                allMessages.filter { msg ->
                    // Full search: match content, sender, and date
                    msg.content.lowercase().contains(lowerQuery) ||
                            msg.sender.lowercase().contains(lowerQuery) ||
                            msg.formattedDate.contains(lowerQuery)
                }.map { it.id }
            }

            _searchState.value = _searchState.value.copy(
                matchedMessageIds = matches,
                currentMatchIndex = if (matches.isNotEmpty()) 0 else -1,
                totalMatches = matches.size
            )

            if (matches.isNotEmpty()) {
                _scrollToMessageId.value = matches.first()
            }
        }
    }

    fun nextMatch() {
        val state = _searchState.value
        if (state.matchedMessageIds.isEmpty()) return
        val nextIndex = (state.currentMatchIndex + 1) % state.matchedMessageIds.size
        _searchState.value = state.copy(currentMatchIndex = nextIndex)
        _scrollToMessageId.value = state.matchedMessageIds[nextIndex]
    }

    fun previousMatch() {
        val state = _searchState.value
        if (state.matchedMessageIds.isEmpty()) return
        val prevIndex = if (state.currentMatchIndex <= 0) {
            state.matchedMessageIds.size - 1
        } else {
            state.currentMatchIndex - 1
        }
        _searchState.value = state.copy(currentMatchIndex = prevIndex)
        _scrollToMessageId.value = state.matchedMessageIds[prevIndex]
    }

    fun consumeScrollTarget() {
        _scrollToMessageId.value = null
    }

    fun isActiveMatch(messageId: Int): Boolean {
        return _searchState.value.currentMatchId == messageId
    }

    fun isSearchMatch(messageId: Int): Boolean {
        return _searchState.value.matchedMessageIds.contains(messageId)
    }

    fun isOutgoing(sender: String): Boolean {
        return sender.equals(localUser, ignoreCase = true)
    }

    // ── Date Search (Calendar) ───────────────────────────────────────────────

    /**
     * Scrolls to the first message on or after the selected date.
     */
    fun scrollToDate(epochMillis: Long) {
        val selectedDate = java.time.Instant.ofEpochMilli(epochMillis)
            .atZone(java.time.ZoneOffset.UTC)
            .toLocalDate()

        val match = allMessages.firstOrNull {
            it.dateTime.toLocalDate().isEqual(selectedDate)
        }

        if (match != null) {
            _scrollToMessageId.value = match.id
        } else {
            android.widget.Toast.makeText(getApplication(), "No chat exists on that day", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    // ── Scroll to Bottom ─────────────────────────────────────────────────────

    fun requestScrollToBottom() {
        _scrollToBottom.value = true
    }

    fun consumeScrollToBottom() {
        _scrollToBottom.value = false
    }

    // ── Navigation ───────────────────────────────────────────────────────────

    /** Returns to the home screen, reloading saved chats. */
    fun goHome() {
        allMessages = emptyList()
        localUser = ""
        currentChatId = ""
        searchJob?.cancel()
        _searchState.value = SearchState()
        _scrollToMessageId.value = null
        _scrollToBottom.value = false
        loadSavedChats()
        // loadSavedChats will set the state to Home
        _uiState.value = ChatUiState.Home(emptyList()) // temporary, loadSavedChats will update
        loadSavedChats()
    }
}
