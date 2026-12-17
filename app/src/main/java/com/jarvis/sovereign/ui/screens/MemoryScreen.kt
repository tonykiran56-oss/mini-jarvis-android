package com.jarvis.sovereign.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.sovereign.model.ChatMessage
import com.jarvis.sovereign.ui.theme.SovereignColors
import com.jarvis.sovereign.ui.theme.hudCard

@Composable
fun MemoryScreen(
    messages: List<ChatMessage>,
    query: String,
    onQueryChange: (String) -> Unit,
    onClearAll: () -> Unit
) {
    var askClear by remember { mutableStateOf(false) }

    val filtered = remember(messages, query) {
        if (query.isBlank()) messages
        else messages.filter { it.text.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("РџРѕРёСЃРє РїРѕ РёСЃС‚РѕСЂРёРё / С„Р°РєС‚Р°Рј...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { askClear = true }) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "РћС‡РёСЃС‚РёС‚СЊ РїР°РјСЏС‚СЊ",
                    tint = SovereignColors.Red
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Р—РђРџРРЎР•Р™: ${filtered.size}",
            color = SovereignColors.TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(Modifier.height(6.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .hudCard()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.role.uppercase()} вЂў ${item.taskMode.title}",
                            color = if (item.role == "user") SovereignColors.Cyan else SovereignColors.Gold,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = item.timestamp,
                            color = SovereignColors.TextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.text,
                        color = SovereignColors.TextPrimary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (askClear) {
        AlertDialog(
            onDismissRequest = { askClear = false },
            title = { Text("РћС‡РёСЃС‚РёС‚СЊ РїР°РјСЏС‚СЊ?") },
            text = { Text("Р’СЃРµ СЃРѕС…СЂР°РЅС‘РЅРЅС‹Рµ СЃРѕРѕР±С‰РµРЅРёСЏ Р±СѓРґСѓС‚ СѓРґР°Р»РµРЅС‹ РёР· Р»РѕРєР°Р»СЊРЅРѕР№ Р±Р°Р·С‹.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    askClear = false
                }) {
                    Text("РЈРґР°Р»РёС‚СЊ", color = SovereignColors.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { askClear = false }) {
                    Text("РћС‚РјРµРЅР°")
                }
            }
        )
    }
}