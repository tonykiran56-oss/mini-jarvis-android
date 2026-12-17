package com.jarvis.sovereign.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.sovereign.model.LocalModelItem
import com.jarvis.sovereign.model.ModelStatus
import com.jarvis.sovereign.ui.theme.SovereignColors
import com.jarvis.sovereign.ui.theme.hudCard

@Composable
fun ModelsScreen(
    models: List<LocalModelItem>,
    onSelectModel: (String) -> Unit,
    onDownloadModel: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Text(
            text = "LOCAL MODELS (GGUF)",
            color = SovereignColors.TextSecondary,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp
        )
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(models, key = { it.id }) { model ->
                ModelCard(
                    model = model,
                    onSelect = { onSelectModel(model.id) },
                    onDownload = { onDownloadModel(model.id) }
                )
            }
        }
    }
}

@Composable
private fun ModelCard(
    model: LocalModelItem,
    onSelect: () -> Unit,
    onDownload: () -> Unit
) {
    val isActive = model.status == ModelStatus.ACTIVE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .hudCard()
            .clickable(enabled = model.status == ModelStatus.READY || isActive, onClick = onSelect)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isActive,
            onClick = onSelect,
            enabled = model.status == ModelStatus.READY || isActive,
            colors = RadioButtonDefaults.colors(
                selectedColor = SovereignColors.Cyan,
                unselectedColor = SovereignColors.TextSecondary
            )
        )
        Spacer(Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = model.name,
                    color = SovereignColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (model.supportsVision) {
                    Spacer(Modifier.width(6.dp))
                    StatusBadge("VISION", SovereignColors.Gold)
                }
            }
            Text(
                text = "${model.ramEstimate} вЂў sha256:${model.sha256Short}",
                color = SovereignColors.TextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            if (model.status == ModelStatus.DOWNLOADING) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { model.downloadProgress },
                    color = SovereignColors.Cyan,
                    trackColor = SovereignColors.CardBorder,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        when (model.status) {
            ModelStatus.ACTIVE -> StatusBadge("ACTIVE", SovereignColors.Cyan)
            ModelStatus.READY -> StatusBadge("READY", SovereignColors.Green)
            ModelStatus.DOWNLOADING -> StatusBadge("${(model.downloadProgress * 100).toInt()}%", SovereignColors.Gold)
            ModelStatus.NOT_DOWNLOADED -> {
                OutlinedButton(
                    onClick = onDownload,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("РЎРєР°С‡Р°С‚СЊ", color = SovereignColors.Cyan, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(label: String, color: Color) {
    Box(
        modifier = Modifier
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}