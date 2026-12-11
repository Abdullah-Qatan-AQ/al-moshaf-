package com.qatan.quranoffline.studio.ui.screens

import com.qatan.quranoffline.studio.studioText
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.model.ExportedShort
import com.qatan.quranoffline.studio.ui.components.CaptionGenerator
import com.qatan.quranoffline.studio.ui.theme.AmiriFontFamily
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.GoldContainer
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    exportedShorts: List<ExportedShort>,
    channelName: String,
    onWatchShort: (ExportedShort) -> Unit,
    onSaveToGallery: (ExportedShort) -> Unit,
    onShareShort: (ExportedShort) -> Unit,
    onDeleteShort: (ExportedShort) -> Unit,
    onCopiedCaption: () -> Unit,
    onGoToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(exportedShorts, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) exportedShorts
        else exportedShorts.filter {
            it.title.contains(q) || it.reciterName.contains(q) || it.surahName.contains(q)
        }
    }

    if (exportedShorts.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ElevatedCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = BurnishedGold,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.empty_library_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.empty_library_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onGoToStudio,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = ObsidianNight
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("empty_library_go_studio")
                ) {
                    Icon(Icons.Default.MovieCreation, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(studioText("صمّم مقطعك الأول"))
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "مقاطعي المنتجة (${exportedShorts.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BurnishedGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(studioText("ابحث بالسورة أو القارئ...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(filtered, key = { it.id }) { item ->
                ExportedShortCard(
                    item = item,
                    channelName = channelName,
                    onWatch = { onWatchShort(item) },
                    onSave = { onSaveToGallery(item) },
                    onShare = { onShareShort(item) },
                    onDelete = { onDeleteShort(item) },
                    onCopiedCaption = onCopiedCaption
                )
            }
        }
    }
}

@Composable
private fun ExportedShortCard(
    item: ExportedShort,
    channelName: String,
    onWatch: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onCopiedCaption: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val seconds = (item.durationMs / 1000L).coerceAtLeast(1L)
    val mins = seconds / 60
    val secs = seconds % 60
    val durationText = String.format(Locale.US, "%d:%02d", mins, secs)
    val sizeMb = String.format(Locale.US, "%.1f MB", item.fileSizeBytes / (1024f * 1024f))
    val dateStr = SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(Date(item.createdAtMs))

    Surface(
        color = ElevatedCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("short_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = item.title,
                            fontFamily = AmiriFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = BurnishedGold
                        )
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = item.aspectRatioLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${item.reciterName} • $durationText • $sizeMb",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmIvory
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            val caption = CaptionGenerator.buildSocialCaption(item, channelName)
                            clipboard.setText(AnnotatedString(caption))
                            onCopiedCaption()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = studioText("نسخ الوصف والهاشتاقات"),
                            tint = BurnishedGold
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = studioText("حذف الفيديو"),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onWatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = ObsidianNight
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(studioText("تشغيل"), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSave,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SanctuaryEmerald),
                    border = BorderStroke(1.dp, SanctuaryEmerald.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(studioText("للمعرض"), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShare,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(studioText("مشاركة"), maxLines = 1)
                }
            }
        }
    }
}
