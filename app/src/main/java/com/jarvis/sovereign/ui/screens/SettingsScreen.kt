package com.jarvis.sovereign.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.sovereign.model.AppSettings
import com.jarvis.sovereign.ui.theme.SovereignColors
import com.jarvis.sovereign.ui.theme.hudCard
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    connectionStatus: String,
    onUpdate: (AppSettings) -> Unit,
    onTestPcConnection: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .hudCard()
                .padding(14.dp)
        ) {
            Text(
                text = "PARAMETERS",
                color = SovereignColors.TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Temperature", color = SovereignColors.TextPrimary, fontSize = 14.sp)
                Text(
                    text = String.format(Locale.US, "%.2f", settings.temperature),
                    color = SovereignColors.Cyan,
                    fontFamily = FontFamily.Monospace
                )
            }
            Slider(
                value = settings.temperature,
                onValueChange = { onUpdate(settings.copy(temperature = (it * 20).roundToInt() / 20f)) },
                valueRange = 0.0f..1.5f,
                colors = SliderDefaults.colors(
                    thumbColor = SovereignColors.TextPrimary,
                    activeTrackColor = SovereignColors.Cyan
                )
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Context", color = SovereignColors.TextPrimary, fontSize = 14.sp)
                Text(
                    text = "${settings.contextSize / 1024}k",
                    color = SovereignColors.Cyan,
                    fontFamily = FontFamily.Monospace
                )
            }
            Slider(
                value = settings.contextSize.toFloat(),
                onValueChange = {
                    val snapped = ((it / 1024f).roundToInt().coerceIn(1, 8)) * 1024
                    onUpdate(settings.copy(contextSize = snapped))
                },
                valueRange = 1024f..8192f,
                steps = 6,
                colors = SliderDefaults.colors(
                    thumbColor = SovereignColors.TextPrimary,
                    activeTrackColor = SovereignColors.Cyan
                )
            )

            ToggleRow("Smart Mode (РІС‹РіСЂСѓР·РєР° РїРѕ РїСЂРѕСЃС‚РѕСЋ)", settings.smartMode) {
                onUpdate(settings.copy(smartMode = it))
            }
            ToggleRow("Voice Output (TTS)", settings.voiceOutput) {
                onUpdate(settings.copy(voiceOutput = it))
            }
            ToggleRow("Zero-Trust Confirm (РѕРїР°СЃРЅС‹Рµ РєРѕРјР°РЅРґС‹)", settings.confirmDangerous) {
                onUpdate(settings.copy(confirmDangerous = it))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .hudCard()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "PC AGENT & LLM ENDPOINTS",
                color = SovereignColors.TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp
            )

            ToggleRow("РћС‚РїСЂР°РІР»СЏС‚СЊ РєРѕРјР°РЅРґС‹ РЅР° РџРљ", settings.routeToPc) {
                onUpdate(settings.copy(routeToPc = it))
            }

            OutlinedTextField(
                value = settings.localLlmUrl,
                onValueChange = { onUpdate(settings.copy(localLlmUrl = it)) },
                label = { Text("Termux llama-server URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = settings.pcHost,
                onValueChange = { onUpdate(settings.copy(pcHost = it)) },
                label = { Text("PC Agent IP:Port") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = settings.pcToken,
                onValueChange = { onUpdate(settings.copy(pcToken = it)) },
                label = { Text("Bearer Token") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = connectionStatus,
                    color = SovereignColors.TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onTestPcConnection,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignColors.Cyan)
                ) {
                    Text("РџСЂРѕРІРµСЂРёС‚СЊ", color = Color.Black)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SovereignColors.TextPrimary, fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = SovereignColors.Cyan)
        )
    }
}