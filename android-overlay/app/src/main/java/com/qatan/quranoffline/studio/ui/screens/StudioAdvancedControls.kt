package com.qatan.quranoffline.studio.ui.screens

import com.qatan.quranoffline.studio.studioText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.model.AyahBracketStyle
import com.qatan.quranoffline.studio.model.BackgroundMotionMode
import com.qatan.quranoffline.studio.model.BackgroundPreset
import com.qatan.quranoffline.studio.model.BackgroundTransitionStyle
import com.qatan.quranoffline.studio.model.ExportQuality
import com.qatan.quranoffline.studio.model.FrameBorderStyle
import com.qatan.quranoffline.studio.model.ParticleStyle
import com.qatan.quranoffline.studio.model.QuranFontChoice
import com.qatan.quranoffline.studio.model.ScrimTint
import com.qatan.quranoffline.studio.model.SlideTimingMode
import com.qatan.quranoffline.studio.model.TextAnimationStyle
import com.qatan.quranoffline.studio.model.LogoAnimationStyle
import com.qatan.quranoffline.studio.model.TextColorTheme
import com.qatan.quranoffline.studio.model.TranslationMode
import com.qatan.quranoffline.studio.model.VideoAspectRatio
import com.qatan.quranoffline.studio.model.VideoColorFilter
import com.qatan.quranoffline.studio.model.VideoConfig
import com.qatan.quranoffline.studio.model.WaveformStyle
import com.qatan.quranoffline.studio.model.WordHighlightMode
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.ElevatedCardHigh
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory
import com.qatan.quranoffline.studio.video.ShortFrameRenderer
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioAdvancedControls(
    cfg: VideoConfig,
    onSelectBackgroundPreset: (String) -> Unit,
    onLaunchCustomBgPicker: () -> Unit,
    onLaunchMultiMixedPicker: () -> Unit,
    onLaunchMultiVideoPicker: () -> Unit,
    onLaunchMultiPhotoPicker: () -> Unit,
    onAddPresetSlide: (BackgroundPreset) -> Unit,
    onRemoveSlide: (String) -> Unit,
    onMoveSlide: (Int, Int) -> Unit,
    onClearSlideshow: () -> Unit,
    onSetTransitionStyle: (BackgroundTransitionStyle) -> Unit,
    onSetSlideTimingMode: (SlideTimingMode) -> Unit,
    onUpdateTransitionDurationMs: (Long) -> Unit,
    onSetVideoColorFilter: (VideoColorFilter) -> Unit,
    onSetBackgroundMotion: (BackgroundMotionMode) -> Unit,
    onUpdateVideoSlideSpeed: (Float) -> Unit,
    onUpdateDarkness: (Float) -> Unit,
    onSetScrimTint: (ScrimTint) -> Unit,
    onSetParticleStyle: (ParticleStyle) -> Unit,
    onSetFrameStyle: (FrameBorderStyle) -> Unit,
    onSetAspectRatio: (VideoAspectRatio) -> Unit,
    onSetExportQuality: (ExportQuality) -> Unit,
    onSetExportFps: (Int) -> Unit,
    onSetFontChoice: (QuranFontChoice) -> Unit,
    onSetColorTheme: (TextColorTheme) -> Unit,
    onSetTranslationMode: (TranslationMode) -> Unit,
    onSetAyahBracketStyle: (AyahBracketStyle) -> Unit,
    onSetWordHighlightMode: (WordHighlightMode) -> Unit,
    onUpdateFontScale: (Float) -> Unit,
    onUpdateLineSpacing: (Float) -> Unit,
    onUpdateTextVerticalOffset: (Float) -> Unit,
    onUpdateTextGlowIntensity: (Float) -> Unit,
    onUpdateTextBoxBackdropAlpha: (Float) -> Unit,
    onSetAnimationStyle: (TextAnimationStyle) -> Unit,
    onSetWaveformStyle: (WaveformStyle) -> Unit,
    onSetShowSurahHeader: (Boolean) -> Unit,
    onUpdateCustomTopTag: (String) -> Unit,
    onSetShowBasmala: (Boolean) -> Unit,
    onSetIncludeIntro: (Boolean) -> Unit,
    onSetIncludeOutro: (Boolean) -> Unit,
    onSetShowOutroSadaqa: (Boolean) -> Unit,
    onSetAnimateLogoToOutro: (Boolean) -> Unit,
    onSetOutroLogoPosition: (WatermarkPosition) -> Unit,
    onSetOutroSadaqaPosition: (WatermarkPosition) -> Unit,
    onSetOutroLogoAnimation: (LogoAnimationStyle) -> Unit,
    onUpdateOutroCta: (String) -> Unit
) {
    // 4. Aspect Ratio, Quality & Frame Rate
    SectionCard(title = studioText("المقاس وجودة التصدير ومعدل الإطارات"), icon = Icons.Default.AspectRatio) {
        Text(
            text = studioText("نسبة الأبعاد (للمنصات المختلفة)"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            VideoAspectRatio.entries.forEach { ratio ->
                FilterChip(
                    selected = cfg.aspectRatio == ratio,
                    onClick = { onSetAspectRatio(ratio) },
                    label = { Text(studioText(ratio.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = BurnishedGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("دقة الفيديو النهائية"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportQuality.entries.forEach { quality ->
                FilterChip(
                    selected = cfg.exportQuality == quality,
                    onClick = { onSetExportQuality(quality) },
                    label = { Text(studioText(quality.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = SanctuaryEmerald
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(studioText("سلاسة الإطارات (FPS)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(24 to "٢٤ إطار (سينمائي)", 30 to "٣٠ إطار (متوازن)", 60 to "٦٠ إطار (فائق)").forEach { (fps, label) ->
                FilterChip(
                    selected = cfg.exportFps == fps,
                    onClick = { onSetExportFps(fps) },
                    label = { Text(studioText(label)) }
                )
            }
        }
    }

    // 5. Backgrounds, Multi-Image Slideshow & Atmosphere
    SectionCard(title = stringResource(R.string.background_section_title) + " " + studioText("وعرض الشرائح"), icon = Icons.Default.Image) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                val isCustom = cfg.customBackgroundPath != null && cfg.slideshowImages.isEmpty()
                Box(
                    modifier = Modifier
                        .size(width = 84.dp, height = 128.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElevatedCardHigh)
                        .border(
                            1.5.dp,
                            if (isCustom) BurnishedGold else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onLaunchCustomBgPicker)
                        .testTag("pick_custom_bg_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCustom && cfg.customBackgroundPath != null) {
                        if (cfg.customBackgroundIsVideo) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xFF0A241D), Color(0xFF0E141C)))
                                    )
                            )
                        } else {
                            AsyncImage(
                                model = File(cfg.customBackgroundPath),
                                contentDescription = studioText("خلفية مخصصة"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianNight.copy(alpha = if (isCustom) 0.45f else 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (isCustom && cfg.customBackgroundIsVideo) Icons.Default.Videocam else Icons.Default.Image,
                                contentDescription = null,
                                tint = BurnishedGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = studioText(if (isCustom && cfg.customBackgroundIsVideo) "خلفية فيديو" else "صورة / فيديو"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmIvory,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            items(QuranCatalog.backgroundPresets, key = { it.id }) { preset ->
                val selected = cfg.slideshowImages.isEmpty() && cfg.customBackgroundPath == null && cfg.backgroundPresetId == preset.id
                Box(
                    modifier = Modifier
                        .size(width = 84.dp, height = 128.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            if (selected) 2.dp else 1.dp,
                            if (selected) BurnishedGold else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectBackgroundPreset(preset.id) }
                        .testTag("bg_preset_${preset.id}")
                ) {
                    if (preset.drawableResId != null) {
                        Image(
                            painter = painterResource(id = preset.drawableResId),
                            contentDescription = preset.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(preset.gradientTopColor), Color(preset.gradientBottomColor))
                                    )
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(ObsidianNight.copy(alpha = 0.72f))
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = studioText(preset.titleAr),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) BurnishedGold else WarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mixed Video + Photo Slideshow Builder
        Surface(
            color = ElevatedCardHigh,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SanctuaryEmerald.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Collections, contentDescription = null, tint = SanctuaryEmerald, modifier = Modifier.size(18.dp))
                        Text(
                            text = studioText("خلفيات متعددة: فيديو + صور أو كلاهما (${ShortFrameRenderer.toArabicDigits(cfg.slideshowImages.size)})"),
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmIvory
                        )
                    }
                    if (cfg.slideshowImages.isNotEmpty()) {
                        TextButton(onClick = onClearSlideshow) {
                            Text(studioText("مسح الكل"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onLaunchMultiMixedPicker,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.78f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_mixed_slides_button")
                ) {
                    Icon(Icons.Default.Collections, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(studioText("اختيار فيديو + صور معاً من المعرض (حتى ١٠)"), color = BurnishedGold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onLaunchMultiVideoPicker,
                        border = BorderStroke(1.dp, SanctuaryEmerald.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pick_video_slides_button")
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = SanctuaryEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(studioText("فيديو فقط"), color = WarmIvory, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onLaunchMultiPhotoPicker,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pick_photo_slides_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(studioText("صور فقط"), color = WarmIvory, maxLines = 1)
                    }
                }

                // Quick add scenic presets into slideshow
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(QuranCatalog.backgroundPresets.filter { it.drawableResId != null }, key = { "add_${it.id}" }) { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { onAddPresetSlide(preset) },
                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(studioText("إضافة ") + studioText(preset.titleAr)) }
                        )
                    }
                }

                if (cfg.slideshowImages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(cfg.slideshowImages, key = { _, s -> s.id }) { index, slide ->
                            Box(
                                modifier = Modifier
                                    .size(width = 88.dp, height = 114.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        1.dp,
                                        if (slide.isVideo) SanctuaryEmerald else BurnishedGold.copy(alpha = 0.55f),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                val imagePreviewPath = if (slide.isVideo) slide.thumbnailPath else slide.customFilePath
                                when {
                                    imagePreviewPath != null -> {
                                        AsyncImage(
                                            model = File(imagePreviewPath),
                                            contentDescription = studioText(slide.titleAr),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    slide.drawableResId != null -> {
                                        Image(
                                            painter = painterResource(id = slide.drawableResId),
                                            contentDescription = studioText(slide.titleAr),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(ObsidianNight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Videocam, contentDescription = null, tint = SanctuaryEmerald)
                                        }
                                    }
                                }

                                if (slide.isVideo) {
                                    val sec = ((slide.videoDurationMs + 500L) / 1000L).coerceAtLeast(1L)
                                    Surface(
                                        color = ObsidianNight.copy(alpha = 0.78f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Videocam, contentDescription = null, tint = SanctuaryEmerald, modifier = Modifier.size(10.dp))
                                            Text(studioText("${sec}ث"), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = WarmIvory)
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { onRemoveSlide(slide.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(28.dp)
                                        .background(ObsidianNight.copy(alpha = 0.72f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = studioText("حذف الوسيط"), tint = WarmIvory, modifier = Modifier.size(14.dp))
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(ObsidianNight.copy(alpha = 0.78f)),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onMoveSlide(index, index - 1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = studioText("تقديم"), tint = BurnishedGold, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = ShortFrameRenderer.toArabicDigits(index + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmIvory
                                    )
                                    IconButton(
                                        onClick = { onMoveSlide(index, index + 1) },
                                        enabled = index < cfg.slideshowImages.lastIndex,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = studioText("تأخير"), tint = BurnishedGold, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Text(studioText("أسلوب الانتقال بين الخلفيات"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BackgroundTransitionStyle.entries.forEach { style ->
                            FilterChip(
                                selected = cfg.transitionStyle == style,
                                onClick = { onSetTransitionStyle(style) },
                                label = { Text(studioText(style.labelAr)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = SanctuaryEmerald
                                )
                            )
                        }
                    }

                    Text(studioText("توقيت تبديل الخلفيات"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SlideTimingMode.entries.forEach { mode ->
                            FilterChip(
                                selected = cfg.slideTimingMode == mode,
                                onClick = { onSetSlideTimingMode(mode) },
                                label = { Text(studioText(mode.labelAr)) }
                            )
                        }
                    }

                    Text(
                        text = studioText("مدة الانتقال (${cfg.transitionDurationMs} مللي ثانية)"),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmIvory
                    )
                    Slider(
                        value = cfg.transitionDurationMs.toFloat(),
                        onValueChange = { onUpdateTransitionDurationMs(it.toLong()) },
                        valueRange = 300f..1600f,
                        colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald)
                    )
                }

                val hasAnyVideoBg = cfg.slideshowImages.any { it.isVideo } ||
                    (cfg.slideshowImages.isEmpty() && cfg.customBackgroundIsVideo && cfg.customBackgroundPath != null)
                if (hasAnyVideoBg) {
                    Text(
                        text = studioText("سرعة عرض فيديو الخلفية (${String.format("%.2f", cfg.videoSlidePlaybackSpeed)}x)"),
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryEmerald
                    )
                    Slider(
                        value = cfg.videoSlidePlaybackSpeed,
                        onValueChange = onUpdateVideoSlideSpeed,
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(studioText("فلتر الألوان السينمائي (LUT)"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            VideoColorFilter.entries.forEach { filter ->
                FilterChip(
                    selected = cfg.videoColorFilter == filter,
                    onClick = { onSetVideoColorFilter(filter) },
                    label = { Text(studioText(filter.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = BurnishedGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("حركة خلفيات الصور (Ken Burns)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BackgroundMotionMode.entries.forEach { motion ->
                FilterChip(
                    selected = cfg.backgroundMotion == motion,
                    onClick = { onSetBackgroundMotion(motion) },
                    label = { Text(studioText(motion.labelAr)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(studioText("تعتيم الخلفية (${(cfg.overlayDarkness * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        Slider(
            value = cfg.overlayDarkness,
            onValueChange = onUpdateDarkness,
            valueRange = 0.15f..0.88f,
            colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold)
        )

        Text(studioText("لون التظليل السينمائي"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScrimTint.entries.forEach { tint ->
                FilterChip(
                    selected = cfg.scrimTint == tint,
                    onClick = { onSetScrimTint(tint) },
                    label = { Text(studioText(tint.labelAr)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(studioText("جزيئات وإضاءة الخلفية"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ParticleStyle.entries.forEach { ps ->
                FilterChip(
                    selected = cfg.particleStyle == ps,
                    onClick = { onSetParticleStyle(ps) },
                    label = { Text(studioText(ps.labelAr)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(studioText("إطار الزينة الخارجي"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FrameBorderStyle.entries.forEach { border ->
                FilterChip(
                    selected = cfg.frameStyle == border,
                    onClick = { onSetFrameStyle(border) },
                    label = { Text(studioText(border.labelAr)) }
                )
            }
        }
    }

    // 6. Full Typography, Layout & Translation Controls
    SectionCard(title = studioText("الخطوط والألوان والتحكم الكامل بالنص"), icon = Icons.Default.Palette) {
        Text(studioText("نوع الخط القرآني"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            QuranFontChoice.entries.forEach { font ->
                FilterChip(
                    selected = cfg.fontChoice == font,
                    onClick = { onSetFontChoice(font) },
                    label = { Text(studioText(font.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = BurnishedGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("سمة الألوان"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TextColorTheme.entries.forEach { theme ->
                FilterChip(
                    selected = cfg.colorTheme == theme,
                    onClick = { onSetColorTheme(theme) },
                    leadingIcon = {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(theme.accentArgb)))
                    },
                    label = { Text(studioText(theme.labelAr)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("ترقيم الآيات"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AyahBracketStyle.entries.forEach { br ->
                FilterChip(selected = cfg.ayahBracketStyle == br, onClick = { onSetAyahBracketStyle(br) }, label = { Text(studioText(br.labelAr)) })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("تمييز الكلمات المتلوة أثناء التلاوة (Karaoke)"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WordHighlightMode.entries.forEach { wh ->
                FilterChip(
                    selected = cfg.wordHighlightMode == wh,
                    onClick = { onSetWordHighlightMode(wh) },
                    label = { Text(studioText(wh.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = SanctuaryEmerald
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("التفسير أو الترجمة أسفل الآية (بما فيها مزدوج عربي + إنجليزي)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TranslationMode.entries.forEach { mode ->
                FilterChip(
                    selected = cfg.translationMode == mode,
                    onClick = { onSetTranslationMode(mode) },
                    label = { Text(studioText(mode.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = BurnishedGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(studioText("حجم خط الآيات (${(cfg.fontScale * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        Slider(value = cfg.fontScale, onValueChange = onUpdateFontScale, valueRange = 0.70f..1.45f, colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold))

        Text(studioText("تباعد الأسطر (${String.format("%.2f", cfg.lineSpacingMultiplier)}x)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        Slider(value = cfg.lineSpacingMultiplier, onValueChange = onUpdateLineSpacing, valueRange = 1.05f..1.65f, colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold))

        Text(studioText("الموضع العمودي للنص (${(cfg.textVerticalOffset * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        Slider(value = cfg.textVerticalOffset, onValueChange = onUpdateTextVerticalOffset, valueRange = -0.22f..0.22f, colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald))

        Text(studioText("توهج النص الذهبي (${(cfg.textGlowIntensity * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        Slider(value = cfg.textGlowIntensity, onValueChange = onUpdateTextGlowIntensity, valueRange = 0f..1f, colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold))

        Text(studioText("خلفية صندوق مظلل خلف الآيات (${(cfg.textBoxBackdropAlpha * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        Slider(value = cfg.textBoxBackdropAlpha, onValueChange = onUpdateTextBoxBackdropAlpha, valueRange = 0f..0.72f, colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald))
    }

    // 7. Motion, Visualizer, Header Tags & Intro/Outro Cards
    SectionCard(title = studioText("الحركة والمؤشر الصوتي والمقدمة والخاتمة"), icon = Icons.Default.GraphicEq) {
        Text(studioText("أسلوب ظهور الآيات"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextAnimationStyle.entries.forEach { style ->
                FilterChip(selected = cfg.animationStyle == style, onClick = { onSetAnimationStyle(style) }, label = { Text(studioText(style.labelAr)) })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(studioText("شكل المؤشر الصوتي"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WaveformStyle.entries.forEach { style ->
                FilterChip(selected = cfg.waveformStyle == style, onClick = { onSetWaveformStyle(style) }, label = { Text(studioText(style.labelAr)) })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = cfg.customTopTag,
            onValueChange = onUpdateCustomTopTag,
            label = { Text(studioText("وسم علوي اختياري (مثال: تلاوة خاشعة • صلاة الفجر)")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        ToggleSettingRow(studioText("إظهار شارة السورة والقارئ"), cfg.showSurahHeader, onSetShowSurahHeader)
        ToggleSettingRow(studioText("إظهار البسملة في بداية السورة"), cfg.showBasmala, onSetShowBasmala)
        ToggleSettingRow(studioText("إضافة مقدمة احترافية (١.٦ ثانية)"), cfg.includeIntro, onSetIncludeIntro)
        ToggleSettingRow(studioText("إضافة مشهد الخاتمة (٢.٤ ثانية)"), cfg.includeOutro, onSetIncludeOutro)

        if (cfg.includeOutro) {
            ToggleSettingRow(studioText("إظهار «صدق الله العظيم»"), cfg.showOutroSadaqa, onSetShowOutroSadaqa)
            ToggleSettingRow(studioText("تحريك الشعار إلى موضع الخاتمة"), cfg.animateLogoToOutro, onSetAnimateLogoToOutro)

            Text(studioText("موضع الشعار في الخاتمة"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                WatermarkPosition.entries.forEach { position ->
                    FilterChip(
                        selected = cfg.outroLogoPosition == position,
                        onClick = { onSetOutroLogoPosition(position) },
                        label = { Text(studioText(position.labelAr)) }
                    )
                }
            }

            Text(studioText("موضع «صدق الله العظيم» في الخاتمة"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                WatermarkPosition.entries.forEach { position ->
                    FilterChip(
                        selected = cfg.outroSadaqaPosition == position,
                        onClick = { onSetOutroSadaqaPosition(position) },
                        label = { Text(studioText(position.labelAr)) }
                    )
                }
            }

            Text(studioText("أنيميشن انتقال الشعار إلى الخاتمة"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LogoAnimationStyle.entries.forEach { animation ->
                    FilterChip(
                        selected = cfg.outroLogoAnimation == animation,
                        onClick = { onSetOutroLogoAnimation(animation) },
                        label = { Text(studioText(animation.labelAr)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = cfg.outroCallToAction,
                onValueChange = onUpdateOutroCta,
                label = { Text(studioText("نص الدعوة في الخاتمة")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        color = ElevatedCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun AyahNumberStepper(
    label: String,
    value: Int,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ElevatedCardHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDecrement,
                    enabled = canDecrement,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_dec")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = studioText("إنقاص"), tint = BurnishedGold)
                }
                Text(
                    text = ShortFrameRenderer.toArabicDigits(value),
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory
                )
                IconButton(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_inc")
                ) {
                    Icon(Icons.Default.Add, contentDescription = studioText("زيادة"), tint = BurnishedGold)
                }
            }
        }
    }
}

@Composable
fun ToggleSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = WarmIvory,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
