package com.jarvis.sovereign.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.sovereign.model.*
import com.jarvis.sovereign.ui.theme.SovereignColors
import com.jarvis.sovereign.ui.theme.SovereignGridBackground

@Composable
fun MainShellScreen(
    state: JarvisUiState,
    onTabSelected: (ShellTab) -> Unit,
    onTaskModeChange: (TaskMode) -> Unit,
    onSendText: (String) -> Unit,
    onVoiceClick: () -> Unit,
    onVisionPhotoClick: () -> Unit,
    onTtsToggle: (Boolean) -> Unit,
    onSelectModel: (String) -> Unit,
    onDownloadModel: (String) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onTestPcConnection: () -> Unit,
    onMemoryQueryChange: (String) -> Unit,
    onClearMemory: () -> Unit,
    onConfirmDangerous: () -> Unit,
    onCancelDangerous: () -> Unit
) {
    SovereignGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SOVEREIGN SHELL",
                    color = SovereignColors.TextPrimary,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ShellTab.entries.forEach { tab ->
                    val selected = tab == state.activeTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onTabSelected(tab) }
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tab.title,
                            color = if (selected) SovereignColors.TextPrimary else SovereignColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(2.dp)
                                .background(if (selected) SovereignColors.Cyan else SovereignColors.CardBorder.copy(alpha = 0.4f))
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (state.activeTab) {
                    ShellTab.CHAT -> ChatScreen(
                        state = state,
                        onTaskModeChange = onTaskModeChange,
                        onSendText = onSendText,
                        onVoiceClick = onVoiceClick,
                        onVisionPhotoClick = onVisionPhotoClick,
                        onTtsToggle = onTtsToggle
                    )
                    ShellTab.MODELS -> ModelsScreen(
                        models = state.models,
                        onSelectModel = onSelectModel,
                        onDownloadModel = onDownloadModel
                    )
                    ShellTab.SETTINGS -> SettingsScreen(
                        settings = state.settings,
                        connectionStatus = state.connectionStatus,
                        onUpdate = onUpdateSettings,
                        onTestPcConnection = onTestPcConnection
                    )
                    ShellTab.MEMORY -> MemoryScreen(
                        messages = state.messages,
                        query = state.memoryQuery,
                        onQueryChange = onMemoryQueryChange,
                        onClearAll = onClearMemory
                    )
                }
            }
        }

        state.pendingConfirmation?.let { pending ->
            AlertDialog(
                onDismissRequest = onCancelDangerous,
                title = { Text("РџРѕРґС‚РІРµСЂР¶РґРµРЅРёРµ РґРµР№СЃС‚РІРёСЏ", color = SovereignColors.Gold) },
                text = { Text("${pending.reason}\n\nРљРѕРјР°РЅРґР°: В«${pending.commandText}В»") },
                confirmButton = {
                    TextButton(onClick = onConfirmDangerous) {
                        Text("РџРѕРґС‚РІРµСЂР¶РґР°СЋ", color = SovereignColors.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onCancelDangerous) {
                        Text("РћС‚РјРµРЅР°")
                    }
                }
            )
        }
    }
}