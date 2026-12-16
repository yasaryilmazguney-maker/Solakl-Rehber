package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiMelodyComposition
import com.example.audio.KaradenizInstrumentStyle
import com.example.audio.SynthPlaybackState
import com.example.data.FolkStoryItem
import com.example.data.SolakliCulturalData
import com.example.ui.FolkloreCreationType
import com.example.ui.MelodyUiState
import com.example.ui.SolakliViewModel
import com.example.ui.components.AiResponseCard
import com.example.ui.components.AnimatedAudioBars
import com.example.ui.components.IllustratedHeroCard
import com.example.ui.components.KemenceEmblem
import com.example.ui.components.KesanWeaveRibbon
import com.example.ui.theme.HighlandGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesMusicScreen(
    viewModel: SolakliViewModel,
    modifier: Modifier = Modifier
) {
    var activeSection by rememberSaveable { mutableIntStateOf(0) } // 0 = Fıkra & Atma Türkü, 1 = AI Ezgi Stüdyosu

    val folkloreTopic by viewModel.folkloreTopic.collectAsStateWithLifecycle()
    val folkloreType by viewModel.folkloreType.collectAsStateWithLifecycle()
    val folkloreState by viewModel.folkloreStreamState.collectAsStateWithLifecycle()

    val melodyTopic by viewModel.melodyTopic.collectAsStateWithLifecycle()
    val melodyStyle by viewModel.melodyStyle.collectAsStateWithLifecycle()
    val melodyState by viewModel.melodyState.collectAsStateWithLifecycle()
    val synthState by viewModel.synthState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("stories_music_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Illustrated Folklore & Kemençe Hero Card
        item {
            IllustratedHeroCard(
                badgeText = "KARADENİZ MİZAHI • ATMA TÜRKÜ • EZGİ",
                title = "Fıkralar, Hikayeler & Ezgi",
                subtitle = "Yayla anıları, yöresel fıkralar, konuya özel atma türkü dörtlüğü ve canlı AI kemençe/kaval stüdyosu",
                emblem = {
                    KemenceEmblem(
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            )
        }

        // 2. Mode Switcher (Fıkra & Atma Türkü vs AI Ezgi & Müzik Stüdyosu)
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeSection == 0,
                    onClick = { activeSection = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("stories_mode_folklore")
                ) {
                    Text("Fıkra & Atma Türkü")
                }
                SegmentedButton(
                    selected = activeSection == 1,
                    onClick = { activeSection = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("stories_mode_melody")
                ) {
                    Text("AI Ezgi Stüdyosu")
                }
            }
        }

        if (activeSection == 0) {
            // 3A. AI Folklore & Atma Türkü Generator Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Konuna Göre Yeni Atma Türkü veya Fıkra Üret",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FolkloreCreationType.entries.forEach { type ->
                                FilterChip(
                                    selected = folkloreType == type,
                                    onClick = { viewModel.selectFolkloreType(type) },
                                    label = { Text(type.label) },
                                    modifier = Modifier.testTag("folklore_type_${type.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = folkloreTopic,
                            onValueChange = { viewModel.updateFolkloreTopic(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("folklore_topic_input"),
                            label = { Text("Konu veya tema") },
                            placeholder = { Text(folkloreType.hint) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val quickThemes = listOf(
                                "Solaklı Sisi",
                                "Kondu Pazarı",
                                "Gurbet Özlemi",
                                "Kuymak & Çay",
                                "Vartevor Şenliği"
                            )
                            items(quickThemes) { theme ->
                                Surface(
                                    onClick = { viewModel.generateFolklore(theme) },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = theme,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.generateFolklore() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("folklore_generate_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${folkloreType.label} Üret")
                        }
                    }
                }
            }

            item {
                AiResponseCard(
                    title = "Yapay Zeka • ${folkloreType.label}",
                    state = folkloreState,
                    onRetry = { viewModel.retryFolklore() },
                    modifier = Modifier.testTag("folklore_ai_response")
                )
            }
        } else {
            // 3B. AI Karadeniz Melody & Kemençe/Kaval Live Synthesizer Studio
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "AI Karadeniz Ezgi & Türkü Stüdyosu",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Yapay zeka verdiğiniz konuya göre özgün türkü sözleri ve 24-32 notalık Karadeniz ezgisi besteler; kemençe/kaval sentezleyiciyle anında canlı dinleyebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            KaradenizInstrumentStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = melodyStyle == style,
                                    onClick = { viewModel.selectMelodyStyle(style) },
                                    label = { Text(style.label) },
                                    modifier = Modifier.testTag("melody_style_${style.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = melodyTopic,
                            onValueChange = { viewModel.updateMelodyTopic(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("melody_topic_input"),
                            label = { Text("Beste konusu") },
                            placeholder = { Text("Ör: Solaklı'da sabah sisi, Sultan Murat horonu...") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium
                        )

                        Button(
                            onClick = { viewModel.composeAiMelody() },
                            enabled = melodyState !is MelodyUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("melody_compose_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Türkü & Canlı Ezgi Bestele")
                        }
                    }
                }
            }

            item {
                when (val state = melodyState) {
                    MelodyUiState.Idle -> Unit
                    MelodyUiState.Loading -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Column {
                                    Text(
                                        text = "Kemençe ve kaval notaları besteleniyor...",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Dörtlükler ve ${melodyStyle.label} ritmi hazırlanıyor",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is MelodyUiState.Error -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = "Hata",
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    is MelodyUiState.Success -> {
                        MelodyPlayerCard(
                            composition = state.composition,
                            synthState = synthState,
                            onTogglePlay = { viewModel.toggleMelodyPlayback(state.composition) }
                        )
                    }
                }
            }
        }

        // 4. Clean Curated Valley Folklore & Stories Section Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Vadiden Yaşanmış Hikayeler & Fıkralar",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kondu pazarından Çaykara yaylalarına kulaktan kulağa yaşayan anılar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(SolakliCulturalData.curatedStories, key = { it.id }) { story ->
            CuratedStoryCard(story = story)
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun MelodyPlayerCard(
    composition: AiMelodyComposition,
    synthState: SynthPlaybackState,
    onTogglePlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("melody_player_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = composition.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${composition.makamInfo} • ${composition.timeSignature} • ${composition.bpm} BPM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                AnimatedAudioBars(
                    isActive = synthState.isPlaying,
                    barColor = MaterialTheme.colorScheme.secondary
                )
            }

            Button(
                onClick = onTogglePlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("melody_play_toggle_btn"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (synthState.isPlaying) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            ) {
                Icon(
                    imageVector = if (synthState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (synthState.isPlaying) {
                        "Durdur (Nota: ${synthState.activeNoteName})"
                    } else {
                        "Canlı Kemençe/Kaval Sentezle Çal (${composition.notes.size} Nota)"
                    }
                )
            }

            if (synthState.isPlaying) {
                LinearProgressIndicator(
                    progress = { synthState.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // Note pills ribbon
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(composition.notes.indices.toList()) { idx ->
                    val noteItem = composition.notes[idx]
                    val isCurrent = synthState.isPlaying && synthState.currentNoteIndex == idx
                    Surface(
                        color = if (isCurrent) {
                            HighlandGold
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = noteItem.note,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isCurrent) Color(0xFF1E1605) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            KesanWeaveRibbon(height = 5.dp)

            // Composed Karadeniz Stanzas
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                composition.stanzas.forEachIndexed { idx, stanza ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${idx + 1}. Dörtlük",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stanza,
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CuratedStoryCard(story: FolkStoryItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("story_card_${story.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = story.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = story.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = story.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
