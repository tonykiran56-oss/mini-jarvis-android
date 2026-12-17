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
                        val dangerous = listOf("РІС‹РєР»СЋС‡Рё", "СѓРґР°Р»Рё", "С„РѕСЂРјР°С‚РёСЂСѓР№").any { text.lowercase().contains(it) }
                        if (dangerous && uiState.settings.confirmDangerous) {
                            uiState = uiState.copy(
                                pendingConfirmation = PendingConfirmation(text, "РћРїР°СЃРЅР°СЏ РєРѕРјР°РЅРґР° С‚СЂРµР±СѓРµС‚ РїРѕРґС‚РІРµСЂР¶РґРµРЅРёСЏ.")
                            )
                        } else {
                            val userMsg = ChatMessage(nextId, "user", text, uiState.taskMode)
                            val reply = if (uiState.taskMode == TaskMode.GENERATE) {
                                "Р“РµРЅРµСЂР°С†РёСЏ РёР·РѕР±СЂР°Р¶РµРЅРёР№ РІ Р»РѕРєР°Р»СЊРЅРѕРј APK РїРѕРєР° РІ СЂРµР¶РёРјРµ Р·Р°РіР»СѓС€РєРё."
                            } else {
                                "[UI Stub] РџРѕР»СѓС‡РµРЅРѕ РІ СЂРµР¶РёРјРµ ${uiState.taskMode.title}: $text"
                            }
                            val botMsg = ChatMessage(nextId + 1, "assistant", reply, uiState.taskMode)
                            uiState = uiState.copy(messages = uiState.messages + userMsg + botMsg)
                        }
                    },
                    onVoiceClick = {
                        val nextOrb = if (uiState.orbState == OrbState.LISTENING) OrbState.IDLE else OrbState.LISTENING
                        uiState = uiState.copy(orbState = nextOrb)
                    },
                    onVisionPhotoClick = { /* РЁР°Рі 4: РєР°РјРµСЂР° + СЂРµСЃР°Р№Р· 896px */ },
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
                    onDownloadModel = { /* РЁР°Рі 3: OkHttp Download + SHA256 */ },
                    onUpdateSettings = { uiState = uiState.copy(settings = it) },
                    onTestPcConnection = { /* РЁР°Рі 4: GET /api/v1/status */ },
                    onMemoryQueryChange = { uiState = uiState.copy(memoryQuery = it) },
                    onClearMemory = { uiState = uiState.copy(messages = emptyList()) },
                    onConfirmDangerous = {
                        val cmd = uiState.pendingConfirmation?.commandText.orEmpty()
                        val nextId = (uiState.messages.maxOfOrNull { it.id } ?: 0L) + 1
                        uiState = uiState.copy(
                            pendingConfirmation = null,
                            messages = uiState.messages + ChatMessage(nextId, "system", "РџРѕРґС‚РІРµСЂР¶РґРµРЅРѕ: $cmd")
                        )
                    },
                    onCancelDangerous = { uiState = uiState.copy(pendingConfirmation = null) }
                )
            }
        }
    }
}