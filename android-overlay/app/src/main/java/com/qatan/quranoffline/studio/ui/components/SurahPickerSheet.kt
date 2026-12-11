package com.qatan.quranoffline.studio.ui.components

import com.qatan.quranoffline.studio.AppBridge
import com.qatan.quranoffline.studio.studioText
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.model.ExportProgressState
import com.qatan.quranoffline.studio.model.ExportedShort
import com.qatan.quranoffline.studio.model.SurahInfo
import com.qatan.quranoffline.studio.ui.theme.AmiriFontFamily
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.MidnightSlate
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory
import com.qatan.quranoffline.studio.video.ShortFrameRenderer
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahPickerBottomSheet(
    selectedSurah: SurahInfo,
    onSelectSurah: (SurahInfo) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredSurahs = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) {
            QuranCatalog.surahs
        } else {
            QuranCatalog.surahs.filter {
                it.arabicName.contains(q) ||
                    it.englishName.contains(q, ignoreCase = true) ||
                    it.number.toString() == q
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidnightSlate,
        contentColor = WarmIvory
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = studioText("اختر السورة الكريمة (١١٤ سورة)"),
                style = MaterialTheme.typography.titleLarge,
                color = BurnishedGold
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_surah_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("surah_search_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isSelected = surah.number == selectedSurah.number
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else ElevatedCard,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) BurnishedGold else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectSurah(surah)
                                onDismiss()
                            }
                            .testTag("surah_item_${surah.number}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(BurnishedGold.copy(alpha = 0.15f))
                                    .border(1.dp, BurnishedGold.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ShortFrameRenderer.toArabicDigits(surah.number),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BurnishedGold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = studioText("سورة ${if (AppBridge.lang == "ar") surah.arabicName else surah.englishName}"),
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = WarmIvory
                                )
                                Text(
                                    text = studioText("${if (surah.isMeccan) "مكية" else "مدنية"} • ${ShortFrameRenderer.toArabicDigits(surah.ayahsCount)} آية"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = studioText("محددة"),
                                    tint = BurnishedGold
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun ExportProgressDialog(
    exportState: ExportProgressState,
    channelName: String,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onWatchVideo: (ExportedShort) -> Unit,
    onSaveToGallery: (ExportedShort) -> Unit,
    onShareVideo: (ExportedShort) -> Unit,
    onCopiedCaption: () -> Unit
) {
    if (exportState is ExportProgressState.Idle) return
    val clipboard = LocalClipboardManager.current

    Dialog(
        onDismissRequest = {
            if (exportState is ExportProgressState.Completed || exportState is ExportProgressState.Failed) {
                onDismiss()
            }
        },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            color = MidnightSlate,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (exportState) {
                    is ExportProgressState.PreparingMedia -> {
                        CircularProgressIndicator(color = BurnishedGold, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = studioText("تحضير التلاوة والصوت"),
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = studioText(exportState.stepLabel),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = onCancel) {
                            Text(studioText("إلغاء"), color = MaterialTheme.colorScheme.error)
                        }
                    }

                    is ExportProgressState.RenderingVideo -> {
                        val pct = (exportState.progress * 100).toInt().coerceIn(0, 100)
                        Text(
                            text = studioText("جاري مونتاج الفيديو"),
                            style = MaterialTheme.typography.titleLarge,
                            color = BurnishedGold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { exportState.progress.coerceIn(0f, 1f) },
                            color = BurnishedGold,
                            trackColor = ElevatedCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = studioText("$pct%  •  الإطار ${exportState.currentFrame} من ${exportState.totalFrames}"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = onCancel) {
                            Text(studioText("إلغاء التصدير"), color = MaterialTheme.colorScheme.error)
                        }
                    }

                    is ExportProgressState.FinalizingMux -> {
                        CircularProgressIndicator(color = SanctuaryEmerald, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = studioText("دمج الصوت والصورة النهائي..."),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                    }

                    is ExportProgressState.Completed -> {
                        val item = exportState.exportedShort
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SanctuaryEmerald,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = studioText("تم إنتاج الفيديو بنجاح!"),
                            style = MaterialTheme.typography.titleLarge,
                            color = BurnishedGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${item.title} • ${item.reciterName} (${item.aspectRatioLabel})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { onWatchVideo(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurnishedGold,
                                contentColor = ObsidianNight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("watch_exported_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.watch_video))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSaveToGallery(item) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(studioText("للمعرض"), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onShareVideo(item) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(studioText("مشاركة"), maxLines = 1)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val caption = CaptionGenerator.buildSocialCaption(item, channelName)
                                clipboard.setText(AnnotatedString(caption))
                                onCopiedCaption()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(studioText("نسخ وصف النشر والهاشتاقات"))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = onDismiss) {
                            Text(studioText("إغلاق"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    is ExportProgressState.Failed -> {
                        Text(
                            text = studioText("تعذر إكمال الإنتاج"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = studioText(exportState.message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(onClick = onDismiss) {
                            Text(studioText("حسناً"))
                        }
                    }

                    ExportProgressState.Idle -> Unit
                }
            }
        }
    }
}

@Composable
fun VideoPlayerDialog(
    exportedShort: ExportedShort,
    onDismiss: () -> Unit,
    onSaveToGallery: () -> Unit,
    onShare: () -> Unit
) {
    val ratio = when (exportedShort.aspectRatioLabel) {
        "1:1" -> 1f
        "16:9" -> 16f / 9f
        else -> 9f / 16f
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianNight,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(1.dp, BurnishedGold.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exportedShort.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = BurnishedGold
                        )
                        Text(
                            text = exportedShort.reciterName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = studioText("إغلاق"), tint = WarmIvory)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (ratio >= 1f) 0.96f else 0.84f)
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianNight)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setVideoURI(Uri.fromFile(File(exportedShort.filePath)))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.matchParentSize()
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSaveToGallery,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanctuaryEmerald,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.save_to_gallery))
                    }
                    Button(
                        onClick = onShare,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.share_video))
                    }
                }
            }
        }
    }
}
