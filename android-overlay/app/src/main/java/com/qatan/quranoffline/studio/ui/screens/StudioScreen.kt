package com.qatan.quranoffline.studio.ui.screens

import com.qatan.quranoffline.studio.AppBridge
import com.qatan.quranoffline.studio.studioText
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.model.AmbientSoundPreset
import com.qatan.quranoffline.studio.model.AudioReverbPreset
import com.qatan.quranoffline.studio.model.AyahBracketStyle
import com.qatan.quranoffline.studio.model.AyahGapMode
import com.qatan.quranoffline.studio.model.BackgroundMotionMode
import com.qatan.quranoffline.studio.model.BackgroundPreset
import com.qatan.quranoffline.studio.model.BackgroundTransitionStyle
import com.qatan.quranoffline.studio.model.ExportProgressState
import com.qatan.quranoffline.studio.model.ExportQuality
import com.qatan.quranoffline.studio.model.FrameBorderStyle
import com.qatan.quranoffline.studio.model.ParticleStyle
import com.qatan.quranoffline.studio.model.QuickClipPreset
import com.qatan.quranoffline.studio.model.QuranFontChoice
import com.qatan.quranoffline.studio.model.Reciter
import com.qatan.quranoffline.studio.model.ScrimTint
import com.qatan.quranoffline.studio.model.SlideTimingMode
import com.qatan.quranoffline.studio.model.StudioStyleTemplate
import com.qatan.quranoffline.studio.model.SurahInfo
import com.qatan.quranoffline.studio.model.TextAnimationStyle
import com.qatan.quranoffline.studio.model.TextColorTheme
import com.qatan.quranoffline.studio.model.TranslationMode
import com.qatan.quranoffline.studio.model.VideoAspectRatio
import com.qatan.quranoffline.studio.model.VideoColorFilter
import com.qatan.quranoffline.studio.model.WaveformStyle
import com.qatan.quranoffline.studio.model.WordHighlightMode
import com.qatan.quranoffline.studio.ui.AyahLoadState
import com.qatan.quranoffline.studio.ui.StudioUiState
import com.qatan.quranoffline.studio.ui.StudioViewModel
import com.qatan.quranoffline.studio.ui.components.ShortPreviewCard
import com.qatan.quranoffline.studio.ui.components.SurahPickerBottomSheet
import com.qatan.quranoffline.studio.ui.theme.AmiriFontFamily
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.ElevatedCardHigh
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory
import com.qatan.quranoffline.studio.video.AudioPreviewState
import com.qatan.quranoffline.studio.video.ShortFrameRenderer

data class StudioActions(
    val onSelectPreset: (QuickClipPreset) -> Unit,
    val onApplyStyleTemplate: (StudioStyleTemplate) -> Unit,
    val onSelectSurah: (SurahInfo) -> Unit,
    val onUpdateAyahRange: (Int, Int) -> Unit,
    val onSelectPreviewAyahIndex: (Int) -> Unit,
    val onSelectReciter: (Reciter) -> Unit,
    val onSelectBackgroundPreset: (String) -> Unit,
    val onPickCustomBackground: (Uri) -> Unit,
    val onAddMixedSlides: (List<Uri>) -> Unit,
    val onAddPresetSlide: (BackgroundPreset) -> Unit,
    val onRemoveSlide: (String) -> Unit,
    val onMoveSlide: (Int, Int) -> Unit,
    val onClearSlideshow: () -> Unit,
    val onSetTransitionStyle: (BackgroundTransitionStyle) -> Unit,
    val onSetSlideTimingMode: (SlideTimingMode) -> Unit,
    val onUpdateTransitionDurationMs: (Long) -> Unit,
    val onSetVideoColorFilter: (VideoColorFilter) -> Unit,
    val onSetBackgroundMotion: (BackgroundMotionMode) -> Unit,
    val onUpdateVideoSlideSpeed: (Float) -> Unit,
    val onUpdateDarkness: (Float) -> Unit,
    val onSetScrimTint: (ScrimTint) -> Unit,
    val onSetParticleStyle: (ParticleStyle) -> Unit,
    val onUpdateFontScale: (Float) -> Unit,
    val onUpdateLineSpacing: (Float) -> Unit,
    val onUpdateTextVerticalOffset: (Float) -> Unit,
    val onUpdateTextGlowIntensity: (Float) -> Unit,
    val onUpdateTextBoxBackdropAlpha: (Float) -> Unit,
    val onSetAyahBracketStyle: (AyahBracketStyle) -> Unit,
    val onSetWordHighlightMode: (WordHighlightMode) -> Unit,
    val onSetShowSurahHeader: (Boolean) -> Unit,
    val onUpdateCustomTopTag: (String) -> Unit,
    val onSetShowBasmala: (Boolean) -> Unit,
    val onSetTranslationMode: (TranslationMode) -> Unit,
    val onSetAnimationStyle: (TextAnimationStyle) -> Unit,
    val onSetAspectRatio: (VideoAspectRatio) -> Unit,
    val onSetExportQuality: (ExportQuality) -> Unit,
    val onSetExportFps: (Int) -> Unit,
    val onSetFontChoice: (QuranFontChoice) -> Unit,
    val onSetColorTheme: (TextColorTheme) -> Unit,
    val onSetWaveformStyle: (WaveformStyle) -> Unit,
    val onSetFrameStyle: (FrameBorderStyle) -> Unit,
    val onSetAmbientSound: (AmbientSoundPreset) -> Unit,
    val onUpdateAmbientVolume: (Float) -> Unit,
    val onSetAudioReverb: (AudioReverbPreset) -> Unit,
    val onSetAyahGapMode: (AyahGapMode) -> Unit,
    val onSetIncludeIntro: (Boolean) -> Unit,
    val onSetIncludeOutro: (Boolean) -> Unit,
    val onSetShowOutroSadaqa: (Boolean) -> Unit,
    val onSetAnimateLogoToOutro: (Boolean) -> Unit,
    val onSetOutroLogoPosition: (com.qatan.quranoffline.studio.model.WatermarkPosition) -> Unit,
    val onSetOutroLogoAnimation: (com.qatan.quranoffline.studio.model.LogoAnimationStyle) -> Unit,
    val onUpdateOutroCta: (String) -> Unit,
    val onSetShowSafeZonesGuide: (Boolean) -> Unit,
    val onTogglePlayPreview: () -> Unit,
    val onStepPreviewAyah: (Int) -> Unit,
    val onRetryFetch: () -> Unit,
    val onGenerateVideo: () -> Unit,
    val onExportCoverPng: () -> Unit,
    val onCopiedAyahText: () -> Unit,
    val onResetStudioDefaults: () -> Unit,
    val onOpenBrandingTab: () -> Unit,
    val onOpenLicensesTab: () -> Unit
)

@Composable
fun StudioScreen(
    uiState: StudioUiState,
    audioPreviewState: AudioPreviewState,
    actions: StudioActions,
    modifier: Modifier = Modifier
) {
    var showSurahSheet by remember { mutableStateOf(false) }

    val bgPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(actions.onPickCustomBackground) }

    val multiSlideLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = StudioViewModel.MAX_SLIDESHOW_IMAGES)
    ) { uris -> if (uris.isNotEmpty()) actions.onAddMixedSlides(uris) }

    if (showSurahSheet) {
        SurahPickerBottomSheet(
            selectedSurah = uiState.videoConfig.surah,
            onSelectSurah = actions.onSelectSurah,
            onDismiss = { showSurahSheet = false }
        )
    }

    val launchSingleBg = {
        bgPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    val launchMixedSlides = {
        multiSlideLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    val launchVideoSlides = {
        multiSlideLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }
    val launchPhotoSlides = {
        multiSlideLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val loadedAyahs = (uiState.ayahLoadState as? AyahLoadState.Loaded)?.ayahs.orEmpty()
    val estimatedSeconds = remember(loadedAyahs, uiState.videoConfig) {
        val cfg = uiState.videoConfig
        val audioMs = if (loadedAyahs.isNotEmpty()) {
            loadedAyahs.sumOf { a ->
                if (a.durationMs > 0L) a.durationMs else (a.arabicText.length * 65L).coerceIn(3200L, 15000L)
            }
        } else {
            ((cfg.endAyah - cfg.startAyah + 1).coerceAtLeast(1)) * 5500L
        }
        val extraMs = (if (cfg.includeIntro) 1600L else 0L) +
            (if (cfg.includeOutro) 2400L else 0L) +
            ((loadedAyahs.size - 1).coerceAtLeast(0) * cfg.ayahGapMode.gapMs)
        ((audioMs + extraMs + 500L) / 1000L).toInt().coerceAtLeast(2)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 760.dp

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.44f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ShortPreviewCard(
                        videoConfig = uiState.videoConfig,
                        brandingConfig = uiState.brandingConfig,
                        ayahLoadState = uiState.ayahLoadState,
                        activePreviewIndex = uiState.activePreviewAyahIndex,
                        audioPreviewState = audioPreviewState,
                        isPreparingAudio = uiState.isPreparingPreviewAudio,
                        onTogglePlay = actions.onTogglePlayPreview,
                        onStepAyah = actions.onStepPreviewAyah,
                        exportedPreviewPath = uiState.latestExportedPreview?.filePath,
                        exportedPreviewAspectRatioLabel = uiState.latestExportedPreview?.aspectRatioLabel,
                        pauseVideoPlayback = uiState.exportState is ExportProgressState.PreparingMedia ||
                            uiState.exportState is ExportProgressState.RenderingVideo ||
                            uiState.exportState == ExportProgressState.FinalizingMux
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SafeZoneAndDurationRow(
                        showSafeZones = uiState.videoConfig.showSafeZonesGuide,
                        ayahCount = (uiState.videoConfig.endAyah - uiState.videoConfig.startAyah + 1).coerceAtLeast(1),
                        estimatedSeconds = estimatedSeconds,
                        onToggleSafeZone = { actions.onSetShowSafeZonesGuide(!uiState.videoConfig.showSafeZonesGuide) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GenerateVideoCtaButton(
                        enabled = uiState.ayahLoadState is AyahLoadState.Loaded,
                        qualityLabel = uiState.videoConfig.exportQuality.labelAr,
                        ratioLabel = uiState.videoConfig.aspectRatio.shortLabel,
                        fps = uiState.videoConfig.exportFps,
                        onClick = actions.onGenerateVideo,
                        modifier = Modifier.fillMaxWidth(0.92f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    QuickExportAndToolsRow(
                        uiState = uiState,
                        onExportCoverPng = actions.onExportCoverPng,
                        onCopiedAyahText = actions.onCopiedAyahText,
                        onResetStudioDefaults = actions.onResetStudioDefaults
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.56f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StudioHeaderBanner(
                        hasBranding = uiState.brandingConfig.logoPath != null ||
                            uiState.brandingConfig.channelName.isNotBlank(),
                        onOpenBrandingTab = actions.onOpenBrandingTab,
                        onOpenLicensesTab = actions.onOpenLicensesTab
                    )
                    StudioPrimaryAndAdvancedBody(
                        uiState = uiState,
                        actions = actions,
                        onOpenSurahPicker = { showSurahSheet = true },
                        onLaunchSingleBg = launchSingleBg,
                        onLaunchMixedSlides = launchMixedSlides,
                        onLaunchVideoSlides = launchVideoSlides,
                        onLaunchPhotoSlides = launchPhotoSlides
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                StudioHeaderBanner(
                    hasBranding = uiState.brandingConfig.logoPath != null ||
                        uiState.brandingConfig.channelName.isNotBlank(),
                    onOpenBrandingTab = actions.onOpenBrandingTab,
                    onOpenLicensesTab = actions.onOpenLicensesTab
                )
                Spacer(modifier = Modifier.height(14.dp))

                ShortPreviewCard(
                    videoConfig = uiState.videoConfig,
                    brandingConfig = uiState.brandingConfig,
                    ayahLoadState = uiState.ayahLoadState,
                    activePreviewIndex = uiState.activePreviewAyahIndex,
                    audioPreviewState = audioPreviewState,
                    isPreparingAudio = uiState.isPreparingPreviewAudio,
                    onTogglePlay = actions.onTogglePlayPreview,
                    onStepAyah = actions.onStepPreviewAyah,
                    exportedPreviewPath = uiState.latestExportedPreview?.filePath,
                    exportedPreviewAspectRatioLabel = uiState.latestExportedPreview?.aspectRatioLabel,
                    pauseVideoPlayback = uiState.exportState is ExportProgressState.PreparingMedia ||
                        uiState.exportState is ExportProgressState.RenderingVideo ||
                        uiState.exportState == ExportProgressState.FinalizingMux
                )

                Spacer(modifier = Modifier.height(8.dp))
                SafeZoneAndDurationRow(
                    showSafeZones = uiState.videoConfig.showSafeZonesGuide,
                    ayahCount = (uiState.videoConfig.endAyah - uiState.videoConfig.startAyah + 1).coerceAtLeast(1),
                    estimatedSeconds = estimatedSeconds,
                    onToggleSafeZone = { actions.onSetShowSafeZonesGuide(!uiState.videoConfig.showSafeZonesGuide) }
                )

                Spacer(modifier = Modifier.height(10.dp))
                GenerateVideoCtaButton(
                    enabled = uiState.ayahLoadState is AyahLoadState.Loaded,
                    qualityLabel = uiState.videoConfig.exportQuality.labelAr,
                    ratioLabel = uiState.videoConfig.aspectRatio.shortLabel,
                    fps = uiState.videoConfig.exportFps,
                    onClick = actions.onGenerateVideo,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                QuickExportAndToolsRow(
                    uiState = uiState,
                    onExportCoverPng = actions.onExportCoverPng,
                    onCopiedAyahText = actions.onCopiedAyahText,
                    onResetStudioDefaults = actions.onResetStudioDefaults
                )

                Spacer(modifier = Modifier.height(16.dp))
                StudioPrimaryAndAdvancedBody(
                    uiState = uiState,
                    actions = actions,
                    onOpenSurahPicker = { showSurahSheet = true },
                    onLaunchSingleBg = launchSingleBg,
                    onLaunchMixedSlides = launchMixedSlides,
                    onLaunchVideoSlides = launchVideoSlides,
                    onLaunchPhotoSlides = launchPhotoSlides
                )
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioPrimaryAndAdvancedBody(
    uiState: StudioUiState,
    actions: StudioActions,
    onOpenSurahPicker: () -> Unit,
    onLaunchSingleBg: () -> Unit,
    onLaunchMixedSlides: () -> Unit,
    onLaunchVideoSlides: () -> Unit,
    onLaunchPhotoSlides: () -> Unit
) {
    val cfg = uiState.videoConfig

    if (uiState.ayahLoadState is AyahLoadState.Error) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.error_network_title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text(studioText(uiState.ayahLoadState.message), style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                }
                IconButton(onClick = actions.onRetryFetch) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.retry_button), tint = BurnishedGold)
                }
            }
        }
    }

    // 0. Style Templates
    SectionCard(title = studioText("قوالب تصميم جاهزة بضغطة واحدة"), icon = Icons.Default.Style) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(QuranCatalog.styleTemplates, key = { it.id }) { tpl ->
                val active = cfg.colorTheme == tpl.colorTheme && cfg.fontChoice == tpl.fontChoice && cfg.frameStyle == tpl.frameStyle
                Surface(
                    onClick = { actions.onApplyStyleTemplate(tpl) },
                    color = if (active) MaterialTheme.colorScheme.secondaryContainer else ElevatedCardHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (active) SanctuaryEmerald else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("template_${tpl.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(tpl.colorTheme.accentArgb)))
                        Column {
                            Text(studioText(tpl.titleAr), style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                            Text(studioText(tpl.subtitleAr), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    // 1. Quick Presets
    SectionCard(title = stringResource(R.string.quick_presets_title), icon = Icons.Default.AutoAwesome) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(QuranCatalog.quickPresets, key = { it.id }) { preset ->
                val active = cfg.surah.number == preset.surahNumber &&
                    cfg.startAyah == preset.startAyah &&
                    cfg.endAyah == preset.endAyah
                Surface(
                    onClick = { actions.onSelectPreset(preset) },
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else ElevatedCardHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (active) BurnishedGold else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("preset_${preset.id}")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(studioText(preset.titleAr), style = MaterialTheme.typography.labelLarge, color = if (active) BurnishedGold else WarmIvory)
                        Text(studioText(preset.subtitleAr), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    // 2. Surah & Ayah Range + Quick Inspector
    SectionCard(title = studioText("السورة والآيات المطلوبة"), icon = Icons.Default.MenuBook) {
        Surface(
            onClick = onOpenSurahPicker,
            color = ElevatedCardHigh,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().testTag("open_surah_picker")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(BurnishedGold.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ShortFrameRenderer.toArabicDigits(cfg.surah.number), style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(studioText("سورة ${if (AppBridge.lang == "ar") cfg.surah.arabicName else cfg.surah.englishName}"), fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleLarge, color = WarmIvory)
                        Text(studioText("${if (cfg.surah.isMeccan) "مكية" else "مدنية"} • ${ShortFrameRenderer.toArabicDigits(cfg.surah.ayahsCount)} آية"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Default.UnfoldMore, contentDescription = studioText("تغيير السورة"), tint = BurnishedGold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AyahNumberStepper(
                label = stringResource(R.string.from_ayah_label),
                value = cfg.startAyah,
                canDecrement = cfg.startAyah > 1,
                canIncrement = cfg.startAyah < cfg.surah.ayahsCount,
                onDecrement = {
                    val ns = cfg.startAyah - 1
                    actions.onUpdateAyahRange(ns, cfg.endAyah.coerceAtLeast(ns))
                },
                onIncrement = {
                    val ns = cfg.startAyah + 1
                    actions.onUpdateAyahRange(ns, cfg.endAyah.coerceAtLeast(ns))
                },
                modifier = Modifier.weight(1f),
                testTagPrefix = "start_ayah"
            )
            AyahNumberStepper(
                label = stringResource(R.string.to_ayah_label),
                value = cfg.endAyah,
                canDecrement = cfg.endAyah > cfg.startAyah,
                canIncrement = cfg.endAyah < minOf(cfg.surah.ayahsCount, cfg.startAyah + StudioViewModel.MAX_AYAHS_PER_SHORT - 1),
                onDecrement = { actions.onUpdateAyahRange(cfg.startAyah, cfg.endAyah - 1) },
                onIncrement = { actions.onUpdateAyahRange(cfg.startAyah, cfg.endAyah + 1) },
                modifier = Modifier.weight(1f),
                testTagPrefix = "end_ayah"
            )
        }

        val loadedAyahs = (uiState.ayahLoadState as? AyahLoadState.Loaded)?.ayahs.orEmpty()
        if (loadedAyahs.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(studioText("انتقال سريع لمعاينة أي آية:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(loadedAyahs, key = { _, a -> a.numberInSurah }) { idx, ayah ->
                    FilterChip(
                        selected = uiState.activePreviewAyahIndex == idx,
                        onClick = { actions.onSelectPreviewAyahIndex(idx) },
                        label = { Text(studioText("آية ${ShortFrameRenderer.toArabicDigits(ayah.numberInSurah)}")) }
                    )
                }
            }
        }
    }

    // 3. Reciter, Seamless Ayah Gap & Ambient Mixer
    SectionCard(title = studioText("القارئ ووصل الآيات والمؤثرات الصوتية"), icon = Icons.Default.Mic) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(QuranCatalog.reciters, key = { it.id }) { reciter ->
                val selected = reciter.id == cfg.reciter.id
                Surface(
                    onClick = { actions.onSelectReciter(reciter) },
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else ElevatedCardHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) SanctuaryEmerald else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.width(152.dp).testTag("reciter_${reciter.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(studioText(reciter.styleLabel), style = MaterialTheme.typography.labelSmall, color = if (selected) SanctuaryEmerald else BurnishedGold)
                            if (selected) Icon(Icons.Default.CheckCircle, contentDescription = studioText("مختار"), tint = SanctuaryEmerald, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(if (AppBridge.lang == "ar" || reciter.latinName.isBlank()) reciter.arabicName else reciter.latinName, style = MaterialTheme.typography.titleSmall, color = WarmIvory, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(studioText("وصل الصوت بين الآيات (لمنع التقطيع)"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AyahGapMode.entries.forEach { mode ->
                FilterChip(
                    selected = cfg.ayahGapMode == mode,
                    onClick = { actions.onSetAyahGapMode(mode) },
                    label = { Text(studioText(mode.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = BurnishedGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(studioText("صدى الصوت الاحترافي (تأثير المسجد والحرم)"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AudioReverbPreset.entries.forEach { reverb ->
                FilterChip(
                    selected = cfg.audioReverb == reverb,
                    onClick = { actions.onSetAudioReverb(reverb) },
                    label = { Text(studioText(reverb.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = SanctuaryEmerald
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(studioText("خلفية صوتية طبيعية هادئة (توليد رقمي خالٍ من الحقوق)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AmbientSoundPreset.entries.forEach { preset ->
                FilterChip(
                    selected = cfg.ambientSound == preset,
                    onClick = { actions.onSetAmbientSound(preset) },
                    label = { Text(studioText(preset.labelAr)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = SanctuaryEmerald
                    )
                )
            }
        }
        if (cfg.ambientSound != AmbientSoundPreset.NONE) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(studioText("مستوى الصوت الخلفي (${(cfg.ambientVolume * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
            Slider(
                value = cfg.ambientVolume,
                onValueChange = actions.onUpdateAmbientVolume,
                valueRange = 0.05f..0.42f,
                colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald)
            )
        }
    }

    // Sections 4-7 Modularized
    StudioAdvancedControls(
        cfg = cfg,
        onSelectBackgroundPreset = actions.onSelectBackgroundPreset,
        onLaunchCustomBgPicker = onLaunchSingleBg,
        onLaunchMultiMixedPicker = onLaunchMixedSlides,
        onLaunchMultiVideoPicker = onLaunchVideoSlides,
        onLaunchMultiPhotoPicker = onLaunchPhotoSlides,
        onAddPresetSlide = actions.onAddPresetSlide,
        onRemoveSlide = actions.onRemoveSlide,
        onMoveSlide = actions.onMoveSlide,
        onClearSlideshow = actions.onClearSlideshow,
        onSetTransitionStyle = actions.onSetTransitionStyle,
        onSetSlideTimingMode = actions.onSetSlideTimingMode,
        onUpdateTransitionDurationMs = actions.onUpdateTransitionDurationMs,
        onSetVideoColorFilter = actions.onSetVideoColorFilter,
        onSetBackgroundMotion = actions.onSetBackgroundMotion,
        onUpdateVideoSlideSpeed = actions.onUpdateVideoSlideSpeed,
        onUpdateDarkness = actions.onUpdateDarkness,
        onSetScrimTint = actions.onSetScrimTint,
        onSetParticleStyle = actions.onSetParticleStyle,
        onSetFrameStyle = actions.onSetFrameStyle,
        onSetAspectRatio = actions.onSetAspectRatio,
        onSetExportQuality = actions.onSetExportQuality,
        onSetExportFps = actions.onSetExportFps,
        onSetFontChoice = actions.onSetFontChoice,
        onSetColorTheme = actions.onSetColorTheme,
        onSetTranslationMode = actions.onSetTranslationMode,
        onSetAyahBracketStyle = actions.onSetAyahBracketStyle,
        onSetWordHighlightMode = actions.onSetWordHighlightMode,
        onUpdateFontScale = actions.onUpdateFontScale,
        onUpdateLineSpacing = actions.onUpdateLineSpacing,
        onUpdateTextVerticalOffset = actions.onUpdateTextVerticalOffset,
        onUpdateTextGlowIntensity = actions.onUpdateTextGlowIntensity,
        onUpdateTextBoxBackdropAlpha = actions.onUpdateTextBoxBackdropAlpha,
        onSetAnimationStyle = actions.onSetAnimationStyle,
        onSetWaveformStyle = actions.onSetWaveformStyle,
        onSetShowSurahHeader = actions.onSetShowSurahHeader,
        onUpdateCustomTopTag = actions.onUpdateCustomTopTag,
        onSetShowBasmala = actions.onSetShowBasmala,
        onSetIncludeIntro = actions.onSetIncludeIntro,
        onSetIncludeOutro = actions.onSetIncludeOutro,
        onSetShowOutroSadaqa = actions.onSetShowOutroSadaqa,
        onSetAnimateLogoToOutro = actions.onSetAnimateLogoToOutro,
        onSetOutroLogoPosition = actions.onSetOutroLogoPosition,
        onSetOutroLogoAnimation = actions.onSetOutroLogoAnimation,
        onUpdateOutroCta = actions.onUpdateOutroCta
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafeZoneAndDurationRow(
    showSafeZones: Boolean,
    ayahCount: Int,
    estimatedSeconds: Int,
    onToggleSafeZone: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FilterChip(
            selected = showSafeZones,
            onClick = onToggleSafeZone,
            leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text(studioText("منطقة الأمان (Shorts)")) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = SanctuaryEmerald
            )
        )
        Surface(
            color = ElevatedCard,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = studioText("${ShortFrameRenderer.toArabicDigits(ayahCount)} آية • ~${ShortFrameRenderer.toArabicDigits(estimatedSeconds)} ث"),
                style = MaterialTheme.typography.labelMedium,
                color = BurnishedGold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickExportAndToolsRow(
    uiState: StudioUiState,
    onExportCoverPng: () -> Unit,
    onCopiedAyahText: () -> Unit,
    onResetStudioDefaults: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val loadedAyahs = (uiState.ayahLoadState as? AyahLoadState.Loaded)?.ayahs.orEmpty()

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OutlinedButton(
            onClick = onExportCoverPng,
            enabled = loadedAyahs.isNotEmpty(),
            border = BorderStroke(1.dp, SanctuaryEmerald.copy(alpha = 0.65f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("export_cover_button")
        ) {
            Icon(Icons.Default.Image, contentDescription = null, tint = SanctuaryEmerald, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(studioText("غلاف PNG"), style = MaterialTheme.typography.labelMedium, color = SanctuaryEmerald)
        }

        OutlinedButton(
            onClick = {
                if (loadedAyahs.isNotEmpty()) {
                    val formatted = buildString {
                        appendLine("﴿ سورة ${uiState.videoConfig.surah.arabicName} ﴾")
                        loadedAyahs.forEach { a ->
                            appendLine("${a.arabicText} ﴿${ShortFrameRenderer.toArabicDigits(a.numberInSurah)}﴾")
                            a.tafsirArabic?.takeIf { it.isNotBlank() }?.let { appendLine("التفسير: $it") }
                        }
                        appendLine("بصوت القارئ: ${uiState.videoConfig.reciter.arabicName}")
                    }
                    clipboard.setText(AnnotatedString(formatted))
                    onCopiedAyahText()
                }
            },
            enabled = loadedAyahs.isNotEmpty(),
            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("copy_ayah_text_button")
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(studioText("نسخ الآيات"), style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
        }

        OutlinedButton(
            onClick = onResetStudioDefaults,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("reset_defaults_button")
        ) {
            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(studioText("افتراضي"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
        }
    }
}

@Composable
private fun StudioHeaderBanner(
    hasBranding: Boolean,
    onOpenBrandingTab: () -> Unit,
    onOpenLicensesTab: () -> Unit
) {
    Surface(
        color = ElevatedCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.studio_header_title), style = MaterialTheme.typography.titleLarge, color = BurnishedGold)
                Text(stringResource(R.string.studio_header_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                    onClick = onOpenBrandingTab,
                    border = BorderStroke(1.dp, if (hasBranding) SanctuaryEmerald else BurnishedGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("quick_branding_button")
                ) {
                    Text(
                        text = studioText(if (hasBranding) "تعديل الشعار" else "أضف شعارك"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (hasBranding) SanctuaryEmerald else BurnishedGold
                    )
                }
            }
        }
    }
}

@Composable
private fun GenerateVideoCtaButton(
    enabled: Boolean,
    qualityLabel: String,
    ratioLabel: String,
    fps: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(54.dp).testTag("generate_video_button")
    ) {
        Icon(Icons.Default.MovieCreation, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = studioText("إنتاج الفيديو ($ratioLabel • ${if (qualityLabel.contains("1080")) "1080p" else "720p"} • ${fps}fps)"),
            style = MaterialTheme.typography.titleMedium,
            color = ObsidianNight
        )
    }
}
