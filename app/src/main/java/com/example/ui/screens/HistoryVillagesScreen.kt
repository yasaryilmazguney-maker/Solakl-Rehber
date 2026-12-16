package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.HistoryTopic
import com.example.data.SolakliCulturalData
import com.example.data.VillageOldName
import com.example.data.YaylaLocation
import com.example.ui.SolakliViewModel
import com.example.ui.components.AiResponseCard
import com.example.ui.components.IllustratedHeroCard
import com.example.ui.components.KesanWeaveRibbon
import com.example.ui.components.SerenderEmblem
import com.example.ui.theme.HighlandGold
import com.example.ui.theme.StreamTurquoise
import kotlin.math.hypot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryVillagesScreen(
    viewModel: SolakliViewModel,
    modifier: Modifier = Modifier
) {
    val selectedYayla by viewModel.selectedYayla.collectAsStateWithLifecycle()
    val historyQuestion by viewModel.historyQuestion.collectAsStateWithLifecycle()
    val activeHistoryTitle by viewModel.activeHistoryTitle.collectAsStateWithLifecycle()
    val historyState by viewModel.historyStreamState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_villages_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Illustrated Heritage Hero Card
        item {
            IllustratedHeroCard(
                badgeText = "DERNEKPAZARI • ÇAYKARA • SOLAKLI VADİSİ",
                title = "Tarih & Köy Geçmişi",
                subtitle = "Kondu, Kadahor ve Solaklı Vadisi'nin kadim yerleşimleri, eski köy isimleri ve serender kültürü",
                emblem = {
                    SerenderEmblem(
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            )
        }

        // 2. Popular History Topic Quick Buttons (2-column visual cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HistoryEdu,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Popüler Tarih Konuları",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                val rows = SolakliCulturalData.popularHistoryTopics.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { topic ->
                                PopularTopicCard(
                                    topic = topic,
                                    onClick = {
                                        viewModel.askHistoryQuestion(topic.title, topic.prompt)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 3. Ask Custom History Question Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Köy, Yayla veya Eski Yaşam Hakkında Sor",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = historyQuestion,
                            onValueChange = { viewModel.updateHistoryQuestion(it) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("history_question_input"),
                            placeholder = { Text("Ör: Holaysa'nın eski adı nereden gelir?") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (historyQuestion.isNotBlank()) {
                                        viewModel.askHistoryQuestion(
                                            title = historyQuestion.trim(),
                                            prompt = historyQuestion.trim()
                                        )
                                    }
                                }
                            )
                        )
                        Button(
                            onClick = {
                                if (historyQuestion.isNotBlank()) {
                                    viewModel.askHistoryQuestion(
                                        title = historyQuestion.trim(),
                                        prompt = historyQuestion.trim()
                                    )
                                }
                            },
                            enabled = historyQuestion.isNotBlank(),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("history_ask_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Tarih sorusunu gönder"
                            )
                        }
                    }
                }
            }
        }

        // 4. Live AI Streaming History Answer
        item {
            AiResponseCard(
                title = activeHistoryTitle,
                state = historyState,
                onRetry = { viewModel.retryHistory() },
                modifier = Modifier.testTag("history_ai_response")
            )
        }

        // 5. Interactive Solaklı & Haldizen Topographic Yayla Map
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terrain,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text(
                            text = "Solaklı Vadisi Yayla Haritası",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Haritadaki yaylalara dokunarak rakım, tarihçe ve ulaşım bilgilerini görün",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                InteractiveYaylaMapCard(
                    yaylalar = SolakliCulturalData.yaylaLocations,
                    selected = selectedYayla,
                    onSelectYayla = { viewModel.selectYayla(it) }
                )

                // Quick Yayla Chip Selector for effortless accessibility
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SolakliCulturalData.yaylaLocations, key = { it.id }) { yayla ->
                        val isSelected = yayla.id == selectedYayla.id
                        Surface(
                            onClick = { viewModel.selectYayla(yayla) },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.testTag("yayla_chip_${yayla.id}")
                        ) {
                            Text(
                                text = yayla.historicName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                SelectedYaylaDetailCard(
                    yayla = selectedYayla,
                    onAskAi = {
                        viewModel.askHistoryQuestion(selectedYayla.name, selectedYayla.aiPrompt)
                    }
                )
            }
        }

        // 6. Old Village Names Heritage Deck
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Köylerin Eski İsimleri Hafızası",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Detaylı tarihçesini öğrenmek için herhangi bir yerleşime dokunun",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SolakliCulturalData.villageOldNames.forEach { village ->
                        VillageOldNameChipCard(
                            village = village,
                            onClick = {
                                viewModel.askHistoryQuestion(
                                    title = "${village.oldName} (${village.currentName})",
                                    prompt = "${village.valley} bölgesindeki ${village.currentName} (eski adıyla ${village.oldName}) yerleşiminin tarihi, adının kökeni, eski yaşamı ve kültürel özellikleri hakkında detaylı bilgi ver."
                                )
                            }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun PopularTopicCard(
    topic: HistoryTopic,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(108.dp)
            .clickable(onClick = onClick)
            .testTag("history_topic_${topic.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            Text(
                text = topic.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InteractiveYaylaMapCard(
    yaylalar: List<YaylaLocation>,
    selected: YaylaLocation,
    onSelectYayla: (YaylaLocation) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp)
            .testTag("interactive_yayla_map"),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0E3E33),
                            Color(0xFF14574B),
                            Color(0xFF124B68)
                        )
                    )
                )
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(yaylalar) {
                        detectTapGestures { tap ->
                            val nearest = yaylalar.minByOrNull { y ->
                                val px = y.mapX * size.width
                                val py = y.mapY * size.height
                                hypot((tap.x - px).toDouble(), (tap.y - py).toDouble())
                            }
                            if (nearest != null) {
                                onSelectYayla(nearest)
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Topographic elevation contour lines
                for (i in 1..4) {
                    val contour = Path().apply {
                        moveTo(0f, h * (0.20f * i))
                        cubicTo(
                            w * 0.30f, h * (0.12f * i),
                            w * 0.65f, h * (0.28f * i),
                            w, h * (0.16f * i)
                        )
                    }
                    drawPath(
                        path = contour,
                        color = Color.White.copy(alpha = 0.09f),
                        style = Stroke(width = 1.3.dp.toPx())
                    )
                }

                // Solaklı & Haldizen turquoise river curve
                val river = Path().apply {
                    moveTo(w * 0.36f, h * 0.96f)
                    cubicTo(
                        w * 0.40f, h * 0.72f,
                        w * 0.46f, h * 0.56f,
                        w * 0.44f, h * 0.44f
                    )
                    cubicTo(
                        w * 0.56f, h * 0.36f,
                        w * 0.65f, h * 0.30f,
                        w * 0.78f, h * 0.16f
                    )
                }
                drawPath(
                    path = river,
                    color = StreamTurquoise.copy(alpha = 0.78f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Secondary branch toward Sultan Murat
                val westBranch = Path().apply {
                    moveTo(w * 0.42f, h * 0.62f)
                    cubicTo(
                        w * 0.30f, h * 0.48f,
                        w * 0.25f, h * 0.35f,
                        w * 0.20f, h * 0.20f
                    )
                }
                drawPath(
                    path = westBranch,
                    color = StreamTurquoise.copy(alpha = 0.45f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw Yayla markers on the topographic map
                yaylalar.forEach { yayla ->
                    val center = Offset(yayla.mapX * w, yayla.mapY * h)
                    val isSel = yayla.id == selected.id
                    if (isSel) {
                        drawCircle(
                            color = HighlandGold.copy(alpha = 0.32f),
                            radius = 20.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = HighlandGold,
                            radius = 9.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = Color(0xFF0A2620),
                            radius = 3.5.dp.toPx(),
                            center = center
                        )
                    } else {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.28f),
                            radius = 11.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 5.5.dp.toPx(),
                            center = center
                        )
                    }
                }
            }

            // Map Legend Overlay (Top-Left)
            Surface(
                color = Color(0xBB07241D),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HighlandGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = HighlandGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${selected.name} • ${selected.elevationMeters} m",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            // Compass badge bottom-right
            Surface(
                color = Color(0xAA07241D),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Dernekpazarı — Çaykara — Solaklı",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SelectedYaylaDetailCard(
    yayla: YaylaLocation,
    onAskAi: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_yayla_detail"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = yayla.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${yayla.elevationMeters} m rakım",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Çaykara'dan ${yayla.distanceFromCaykaraKm} km",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = yayla.bestSeason,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            KesanWeaveRibbon(height = 4.dp)

            Text(
                text = yayla.history,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Ulaşım & Yol Bilgisi",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = yayla.transport,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FilledTonalButton(
                onClick = onAskAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("yayla_ask_ai_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${yayla.historicName} Hakkında Detaylı Tarihçe Sor")
            }
        }
    }
}

@Composable
private fun VillageOldNameChipCard(
    village: VillageOldName,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("village_old_name_${village.oldName.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = village.oldName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "→ ${village.currentName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = village.valley,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
