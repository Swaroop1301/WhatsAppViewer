package com.swaroop.whatsappviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.swaroop.whatsappviewer.ui.screens.ChatScreen
import com.swaroop.whatsappviewer.ui.screens.ErrorScreen
import com.swaroop.whatsappviewer.ui.screens.HomeScreen
import com.swaroop.whatsappviewer.ui.screens.LoadingScreen
import com.swaroop.whatsappviewer.ui.screens.UserSelectionDialog
import com.swaroop.whatsappviewer.ui.theme.WhatsAppViewerTheme
import com.swaroop.whatsappviewer.viewmodel.ChatUiState
import com.swaroop.whatsappviewer.viewmodel.ChatViewModel

/**
 * Single-Activity entry point for the WhatsApp Chat Viewer.
 *
 * Uses SAF (Storage Access Framework) via ActivityResultContracts.OpenDocument
 * to pick files — no runtime storage permissions needed.
 *
 * State routing:
 *   Home      → chat list with saved chats + FAB to import
 *   Loading   → progress indicator while parsing
 *   SelectUser → pick identity dialog (new imports only)
 *   Loaded    → chat view with messages
 *   Error     → error message with retry
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhatsAppViewerTheme {
                WhatsAppViewerApp()
            }
        }
    }
}

@Composable
private fun WhatsAppViewerApp() {
    val viewModel: ChatViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    // SAF file picker — accepts .txt and .zip
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.loadFile(it) }
    }

    val launchFilePicker = {
        filePickerLauncher.launch(
            arrayOf(
                "text/plain",
                "application/zip",
                "application/x-zip-compressed",
                "*/*"
            )
        )
    }

    when (val state = uiState) {
        is ChatUiState.Home -> {
            HomeScreen(
                savedChats = state.savedChats,
                onOpenFile = launchFilePicker,
                onOpenChat = { metadata -> viewModel.openSavedChat(metadata) },
                onDeleteChat = { chatId -> viewModel.deleteChat(chatId) }
            )
        }

        is ChatUiState.Loading -> {
            LoadingScreen(progress = state.progress)
        }

        is ChatUiState.SelectUser -> {
            UserSelectionDialog(
                participants = state.participants,
                preselected = state.preselected,
                onUserSelected = { viewModel.selectLocalUser(it) }
            )
        }

        is ChatUiState.Loaded -> {
            ChatScreen(
                viewModel = viewModel,
                state = state,
                onBack = { viewModel.goHome() }
            )
        }

        is ChatUiState.Error -> {
            ErrorScreen(
                message = state.message,
                onRetry = { viewModel.goHome() }
            )
        }
    }
}
