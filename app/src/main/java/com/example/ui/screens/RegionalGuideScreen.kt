package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.RegionalChatMessage
import com.example.ui.SolakliViewModel
import com.example.ui.components.CompassValleyEmblem
import com.example.ui.components.FormattedCulturalText
import com.example.ui.components.IllustratedHeroCard
import com.example.ui.components.KesanWeaveRibbon
import com.example.ui.components.MountainWaveEmblem
import com.example.ui.theme.HighlandGold

private val quickGuideQuestions = listOf(
    "Kuymak ve yöre yemekleri" to "Dernekpazarı, Çaykara ve Solaklı Vadisi'nin meşhur yöre yemeklerini (kuymak, hamsikoli, karalahana, mısır ekmeği, yayla sütlacı) ve yapılış inceliklerini anlat.",
    "Komar & bitki örtüsü" to "Dernekpazarı, Çaykara ve Solaklı Vadisi yaylalarının bitki örtüsünü, komar çiçeğini, likapayı ve endemik yayla bitkilerini anlat.",
    "Yayla yolları & ulaşım" to "Of'tan başlayıp Dernekpazarı, Çaykara, Uzungöl ve Sultan Murat yaylalarına giden yollar ve mevsimsel ipuçları nelerdir?",
    "Eski el sanatları" to "Bölgedeki geleneksel fındık dalı sepetçiliği, keşan dokumacılığı, ahşap oymacılık ve kemençe yapımı hakkında bilgi ver."
)

@Composable
fun RegionalGuideScreen(
    viewModel: SolakliViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val isSending by viewModel.isChatSending.collectAsStateWithLifecycle()
    val communityUrl by viewModel.communityRoomUrl.collectAsStateWithLifecycle()
    val communityLabel by viewModel.communityRoomLabel.collectAsStateWithLifecycle()

    var showCommunityDialog by remember { mutableStateOf(false) }
    var linkStatusMessage by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(index = messages.size)
        }
    }

    fun openSafeCommunityUrl(rawUrl: String) {
        val normalized = normalizeSafeUrl(rawUrl)
        if (normalized == null) {
            linkStatusMessage = "Geçerli bir https:// veya http:// topluluk bağlantısı ekleyin."
            showCommunityDialog = true
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
            context.startActivity(intent)
            linkStatusMessage = null
        } catch (_: Exception) {
            linkStatusMessage = "Bağlantı açılamadı. Tarayıcı veya ilgili uygulama yüklü olmayabilir."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("regional_guide_screen")
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Illustrated Regional Guide Hero Card
            item {
                IllustratedHeroCard(
                    badgeText = "DERNEKPAZARI • ÇAYKARA • SOLAKLI VADİSİ",
                    title = "Bölge Rehberi & Muhabbet",
                    subtitle = "Yöre lezzetleri, komar çiçekli dağ florası, yayla yolları ve eski el sanatları hakkında akıllı sohbet",
                    emblem = {
                        CompassValleyEmblem(
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                )
            }

            // 2. Quick Topic Chips & Clear Chat Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hızlı Rehber Soruları",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { viewModel.clearRegionalChat() },
                            modifier = Modifier.testTag("guide_clear_chat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sohbeti Temizle", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickGuideQuestions) { (label, prompt) ->
                            Surface(
                                onClick = { viewModel.sendRegionalChatMessage(prompt) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Multi-turn Chat Bubbles
            items(messages, key = { it.id }) { msg ->
                ChatBubbleItem(message = msg)
            }

            // 4. Error Notice if any
            if (chatError != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.78f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = "Hata",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = chatError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // 5. Stylish Community Room Card ("Yöre Muhabbet Odasına Katıl")
            item {
                Spacer(modifier = Modifier.height(4.dp))
                CommunityRoomJoinCard(
                    savedUrl = communityUrl,
                    savedLabel = communityLabel,
                    statusMessage = linkStatusMessage,
                    onJoinClick = {
                        if (communityUrl.isBlank()) {
                            showCommunityDialog = true
                        } else {
                            openSafeCommunityUrl(communityUrl)
                        }
                    },
                    onEditClick = { showCommunityDialog = true }
                )
            }
        }

        // 6. Pinned Chat Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 4.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { viewModel.updateChatInput(it) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("guide_chat_input"),
                    placeholder = { Text("Yemek, yayla yolu veya el sanatı sor...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = { viewModel.sendRegionalChatMessage() }
                    )
                )
                FilledTonalIconButton(
                    onClick = { viewModel.sendRegionalChatMessage() },
                    enabled = chatInput.isNotBlank() && !isSending,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("guide_chat_send_btn")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Mesaj gönder"
                        )
                    }
                }
            }
        }
    }

    if (showCommunityDialog) {
        CommunityLinkEditorDialog(
            initialUrl = communityUrl,
            initialLabel = communityLabel,
            onDismiss = { showCommunityDialog = false },
            onSave = { url, label ->
                viewModel.saveCommunityRoom(url, label)
                linkStatusMessage = null
                showCommunityDialog = false
            },
            onClear = {
                viewModel.clearCommunityRoom()
                linkStatusMessage = null
                showCommunityDialog = false
            }
        )
    }
}

@Composable
private fun ChatBubbleItem(message: RegionalChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!message.isUser) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier
                    .padding(end = 8.dp, top = 2.dp)
                    .size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(5.dp)) {
                    MountainWaveEmblem(modifier = Modifier.size(22.dp))
                }
            }
        }

        Surface(
            color = if (message.isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            shape = RoundedCornerShape(
                topStart = if (message.isUser) 18.dp else 6.dp,
                topEnd = if (message.isUser) 6.dp else 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            border = if (message.isUser) {
                null
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            },
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                if (message.isStreaming && message.text.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Rehber yazıyor...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (message.isUser) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    FormattedCulturalText(
                        text = message.text + if (message.isStreaming) " ▍" else "",
                        textColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityRoomJoinCard(
    savedUrl: String,
    savedLabel: String,
    statusMessage: String?,
    onJoinClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val hasLink = savedUrl.isNotBlank()
    val roomTitle = savedLabel.ifBlank { "Yöre Muhabbet Odası" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("community_room_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = roomTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (hasLink) savedUrl else "Kendi WhatsApp, Telegram veya topluluk bağlantını ekle",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.testTag("community_edit_link_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Topluluk bağlantısını düzenle",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = onJoinClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("community_join_room_btn"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = if (hasLink) Icons.AutoMirrored.Rounded.OpenInNew else Icons.Rounded.Link,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasLink) "Yöre Muhabbet Odasına Katıl" else "Yöre Muhabbet Odasına Katıl (Bağlantı Ekle)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun CommunityLinkEditorDialog(
    initialUrl: String,
    initialLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onClear: () -> Unit
) {
    var urlInput by remember { mutableStateOf(initialUrl) }
    var labelInput by remember { mutableStateOf(initialLabel.ifBlank { "Dernekpazarı & Çaykara Muhabbet Odası" }) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Topluluk Bağlantısı Ayarla",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Kendi oluşturduğunuz WhatsApp, Telegram, Discord veya web muhabbet odası bağlantısını (https://...) ekleyin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { labelInput = it },
                    label = { Text("Oda Adı") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("community_label_input")
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        errorMsg = null
                    },
                    label = { Text("Topluluk URL (https://...)") },
                    placeholder = { Text("https://t.me/solakli_muhabbet") },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("community_url_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeUrl = normalizeSafeUrl(urlInput)
                    if (safeUrl == null) {
                        errorMsg = "Lütfen https:// veya http:// ile başlayan geçerli bir bağlantı girin."
                    } else {
                        onSave(safeUrl, labelInput.trim())
                    }
                },
                modifier = Modifier.testTag("community_save_btn")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (initialUrl.isNotBlank()) {
                    OutlinedButton(onClick = onClear) {
                        Text("Kaldır")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Vazgeç")
                }
            }
        }
    )
}

private fun normalizeSafeUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val withScheme = if (trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
    ) {
        trimmed
    } else if (trimmed.contains('.') && !trimmed.contains("://") && !trimmed.contains(' ')) {
        "https://$trimmed"
    } else {
        return null
    }

    val uri = Uri.parse(withScheme)
    val scheme = uri.scheme?.lowercase()
    return if ((scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()) {
        withScheme
    } else {
        null
    }
}
