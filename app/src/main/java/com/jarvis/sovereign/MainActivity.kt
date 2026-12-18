package com.jarvis.sovereign

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.jarvis.sovereign.model.*
import com.jarvis.sovereign.ui.screens.MainShellScreen
import com.jarvis.sovereign.ui.theme.SovereignTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SovereignTheme {
                var uiState by remember { mutableStateOf(JarvisUiState()) }

                MainShellScreen(
                    state = uiState,
                    onTabSelected = { uiState = uiState.copy(activeTab = it) },
                    onTaskModeChange = { uiState = uiState.copy(taskMode = it) },
                    onSendText = { text ->
                        val nextId = (uiState.messages.maxOfOrNull { it.id } ?: 0L) + 1
                        val dangerous = listOf("выключи", "удали", "форматируй").any { text.lowercase().contains(it) }
                        if (dangerous && uiState.settings.confirmDangerous) {
                            uiState = uiState.copy(
                                pendingConfirmation = PendingConfirmation(text, "Опасная команда требует подтверждения.")
                            )
                        } else {
                            val userMsg = ChatMessage(nextId, "user", text, uiState.taskMode)
                            val reply = if (uiState.taskMode == TaskMode.GENERATE) {
                                "Генерация изображений в локальном APK пока в режиме заглушки."
                            } else {
                                "[UI Stub] Получено в режиме ${uiState.taskMode.title}: $text"
                            }
                            val botMsg = ChatMessage(nextId + 1, "assistant", reply, uiState.taskMode)
                            uiState = uiState.copy(messages = uiState.messages + userMsg + botMsg)
                        }
                    },
                    onVoiceClick = {
                        val nextOrb = if (uiState.orbState == OrbState.LISTENING) OrbState.IDLE else OrbState.LISTENING
                        uiState = uiState.copy(orbState = nextOrb)
                    },
                    onVisionPhotoClick = { /* Шаг 4: камера + ресайз 896px */ },
                    onTtsToggle = { enabled ->
                        uiState = uiState.copy(settings = uiState.settings.copy(voiceOutput = enabled))
                    },
                    onSelectModel = { id ->
                        val updated = uiState.models.map {
                            when {
                                it.id == id -> it.copy(status = ModelStatus.ACTIVE)
                                it.status == ModelStatus.ACTIVE -> it.copy(status = ModelStatus.READY)
                                else -> it
                            }
                        }
                        uiState = uiState.copy(models = updated)
                    },
                    onDownloadModel = { /* Шаг 3: OkHttp Download + SHA256 */ },
                    onUpdateSettings = { uiState = uiState.copy(settings = it) },
                    onTestPcConnection = { /* Шаг 4: GET /api/v1/status */ },
                    onMemoryQueryChange = { uiState = uiState.copy(memoryQuery = it) },
                    onClearMemory = { uiState = uiState.copy(messages = emptyList()) },
                    onConfirmDangerous = {
                        val cmd = uiState.pendingConfirmation?.commandText.orEmpty()
                        val nextId = (uiState.messages.maxOfOrNull { it.id } ?: 0L) + 1
                        uiState = uiState.copy(
                            pendingConfirmation = null,
                            messages = uiState.messages + ChatMessage(nextId, "system", "Подтверждено: $cmd")
                        )
                    },
                    onCancelDangerous = { uiState = uiState.copy(pendingConfirmation = null) }
                )
            }
        }
    }
}