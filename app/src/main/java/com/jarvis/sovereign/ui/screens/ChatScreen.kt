package com.jarvis.sovereign.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.sovereign.model.ChatMessage
import com.jarvis.sovereign.model.JarvisUiState
import com.jarvis.sovereign.model.ModelStatus
import com.jarvis.sovereign.model.OrbState
import com.jarvis.sovereign.model.TaskMode
import com.jarvis.sovereign.ui.components.SovereignOrb
import com.jarvis.sovereign.ui.theme.SovereignColors
import com.jarvis.sovereign.ui.theme.hudCard

@Composable
fun ChatScreen(
    state: JarvisUiState,
    onTaskModeChange: (TaskMode) -> Unit,
    onSendText: (String) -> Unit,
    onVoiceClick: () -> Unit,
    onVisionPhotoClick: () -> Unit,
    onTtsToggle: (Boolean) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val activeModel = state.models.firstOrNull { it.status == ModelStatus.ACTIVE }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACTIVE: ${activeModel?.name ?: "None"}",
                color = SovereignColors.Cyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = if (state.settings.routeToPc) "TARGET: PC AGENT" else "TARGET: LOCAL",
                color = if (state.settings.routeToPc) SovereignColors.Gold else SovereignColors.Green,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        SovereignOrb(
            state = state.orbState,
            size = 138.dp,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        TaskModeSelector(
            selected = state.taskMode,
            onSelect = onTaskModeChange
        )

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .hudCard()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CONSOLE LOG",
                    color = SovereignColors.TextSecondary,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = state.taskMode.title.uppercase(),
                    color = SovereignColors.Cyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = SovereignColors.CardBorder
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    ConsoleLine(msg)
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0A131C))
                    .border(1.dp, SovereignColors.CardBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "> ",
                    color = SovereignColors.Green,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = when (state.taskMode) {
                                TaskMode.CHAT -> "Р’РІРµРґРёС‚Рµ РєРѕРјР°РЅРґСѓ РёР»Рё РІРѕРїСЂРѕСЃ..."
                                TaskMode.VISION -> "Р’РѕРїСЂРѕСЃ Рє С„РѕС‚Рѕ..."
                                TaskMode.CODE -> "РћРїРёС€РёС‚Рµ Р·Р°РґР°С‡Сѓ РґР»СЏ РєРѕРґР°..."
                                TaskMode.GENERATE -> "РџСЂРѕРјРїС‚ РіРµРЅРµСЂР°С†РёРё (Р·Р°РіР»СѓС€РєР°)..."
                            },
                            color = SovereignColors.TextSecondary.copy(alpha = 0.6f),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = TextStyle(
                            color = SovereignColors.TextPrimary,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        cursorBrush = SolidColor(SovereignColors.Cyan),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (state.taskMode == TaskMode.VISION) {
                    IconButton(onClick = onVisionPhotoClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "РЎРЅСЏС‚СЊ С„РѕС‚Рѕ",
                            tint = SovereignColors.Gold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        val txt = inputText.trim()
                        if (txt.isNotEmpty()) {
                            onSendText(txt)
                            inputText = ""
                        }
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = "РћС‚РїСЂР°РІРёС‚СЊ",
                        tint = SovereignColors.Cyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        ) {
            val listening = state.orbState == OrbState.LISTENING
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (listening) SovereignColors.Green else SovereignColors.Cyan,
                                SovereignColors.CyanDim
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = if (listening) SovereignColors.Green else SovereignColors.Gold.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onVoiceClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice",
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .hudCard()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TTS",
                    color = SovereignColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Switch(
                    checked = state.settings.voiceOutput,
                    onCheckedChange = onTtsToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SovereignColors.Cyan
                    ),
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}

@Composable
private fun TaskModeSelector(
    selected: TaskMode,
    onSelect: (TaskMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) SovereignColors.Cyan.copy(alpha = 0.18f) else SovereignColors.CardBg)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) SovereignColors.Cyan else SovereignColors.CardBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(mode) }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.title,
                    color = if (isSelected) SovereignColors.Cyan else SovereignColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun ConsoleLine(msg: ChatMessage) {
    val prefixColor = when (msg.role) {
        "user" -> SovereignColors.Cyan
        "system" -> SovereignColors.Gold
        else -> SovereignColors.TextSecondary
    }
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${msg.role}: ",
            color = prefixColor,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = msg.text,
            color = if (msg.taskMode == TaskMode.CODE && msg.role == "assistant") {
                SovereignColors.Green
            } else {
                SovereignColors.TextPrimary
            },
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}