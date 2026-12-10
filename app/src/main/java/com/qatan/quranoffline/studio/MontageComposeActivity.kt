package com.qatan.quranoffline.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.model.ExportedShort
import com.qatan.quranoffline.studio.ui.StudioViewModel
import com.qatan.quranoffline.studio.ui.components.ExportProgressDialog
import com.qatan.quranoffline.studio.ui.components.VideoPlayerDialog
import com.qatan.quranoffline.studio.ui.screens.BrandingScreen
import com.qatan.quranoffline.studio.ui.screens.LibraryScreen
import com.qatan.quranoffline.studio.ui.screens.LicensesScreen
import com.qatan.quranoffline.studio.ui.screens.StudioActions
import com.qatan.quranoffline.studio.ui.screens.StudioScreen
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.MidnightSlate
import com.qatan.quranoffline.studio.ui.theme.MutedSand
import com.qatan.quranoffline.studio.ui.theme.MushafBackground
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.TilawahShortsTheme

object Routes {
    const val STUDIO = "studio"
    const val BRANDING = "branding"
    const val LIBRARY = "library"
    const val LICENSES = "licenses"
}

private data class NavTab(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MontageComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TilawahShortsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    TilawahShortsApp()
                }
            }
        }
    }
}

@Composable
fun TilawahShortsApp(
    viewModel: StudioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val audioPreviewState by viewModel.audioPreviewState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.STUDIO

    val snackbarHostState = remember { SnackbarHostState() }
    var playingShort by remember { mutableStateOf<ExportedShort?>(null) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatus()
        }
    }

    val tabs = remember {
        listOf(
            NavTab(Routes.STUDIO, R.string.tab_studio, Icons.Filled.MovieCreation, Icons.Outlined.MovieCreation),
            NavTab(Routes.BRANDING, R.string.tab_branding, Icons.Filled.Badge, Icons.Outlined.Badge),
            NavTab(Routes.LIBRARY, R.string.tab_library, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
            NavTab(Routes.LICENSES, R.string.tab_licenses, Icons.Filled.Gavel, Icons.Outlined.Gavel)
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.STUDIO) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ExportProgressDialog(
        exportState = uiState.exportState,
        channelName = uiState.brandingConfig.channelName,
        onCancel = viewModel::cancelExport,
        onDismiss = viewModel::dismissExportDialog,
        onWatchVideo = { item ->
            viewModel.dismissExportDialog()
            playingShort = item
        },
        onSaveToGallery = viewModel::saveShortToGallery,
        onShareVideo = viewModel::shareShort,
        onCopiedCaption = { viewModel.showStatus("تم نسخ الوصف والهاشتاقات بنجاح") }
    )

    playingShort?.let { item ->
        VideoPlayerDialog(
            exportedShort = item,
            onDismiss = { playingShort = null },
            onSaveToGallery = { viewModel.saveShortToGallery(item) },
            onShare = { viewModel.shareShort(item) }
        )
    }

    val studioActions = remember(viewModel) {
        StudioActions(
            onSelectPreset = viewModel::selectPreset,
            onApplyStyleTemplate = viewModel::applyStyleTemplate,
            onSelectSurah = viewModel::selectSurah,
            onUpdateAyahRange = viewModel::updateAyahRange,
            onSelectPreviewAyahIndex = viewModel::selectPreviewAyahIndex,
            onSelectReciter = viewModel::selectReciter,
            onSelectBackgroundPreset = viewModel::selectBackgroundPreset,
            onPickCustomBackground = viewModel::setCustomBackgroundFromUri,
            onAddMixedSlides = viewModel::addMixedMediaSlides,
            onAddPresetSlide = viewModel::addPresetSlide,
            onRemoveSlide = viewModel::removeSlide,
            onMoveSlide = viewModel::moveSlide,
            onClearSlideshow = viewModel::clearSlideshow,
            onSetTransitionStyle = viewModel::setTransitionStyle,
            onSetSlideTimingMode = viewModel::setSlideTimingMode,
            onUpdateTransitionDurationMs = viewModel::updateTransitionDurationMs,
            onSetVideoColorFilter = viewModel::setVideoColorFilter,
            onSetBackgroundMotion = viewModel::setBackgroundMotion,
            onUpdateVideoSlideSpeed = viewModel::updateVideoSlideSpeed,
            onUpdateDarkness = viewModel::updateOverlayDarkness,
            onSetScrimTint = viewModel::setScrimTint,
            onSetParticleStyle = viewModel::setParticleStyle,
            onUpdateFontScale = viewModel::updateFontScale,
            onUpdateLineSpacing = viewModel::updateLineSpacing,
            onUpdateTextVerticalOffset = viewModel::updateTextVerticalOffset,
            onUpdateTextGlowIntensity = viewModel::updateTextGlowIntensity,
            onUpdateTextBoxBackdropAlpha = viewModel::updateTextBoxBackdropAlpha,
            onSetAyahBracketStyle = viewModel::setAyahBracketStyle,
            onSetWordHighlightMode = viewModel::setWordHighlightMode,
            onSetShowSurahHeader = viewModel::setShowSurahHeader,
            onUpdateCustomTopTag = viewModel::updateCustomTopTag,
            onSetShowBasmala = viewModel::setShowBasmala,
            onSetTranslationMode = viewModel::setTranslationMode,
            onSetAnimationStyle = viewModel::setAnimationStyle,
            onSetAspectRatio = viewModel::setAspectRatio,
            onSetExportQuality = viewModel::setExportQuality,
            onSetExportFps = viewModel::setExportFps,
            onSetFontChoice = viewModel::setFontChoice,
            onSetColorTheme = viewModel::setColorTheme,
            onSetWaveformStyle = viewModel::setWaveformStyle,
            onSetFrameStyle = viewModel::setFrameStyle,
            onSetAmbientSound = viewModel::setAmbientSound,
            onUpdateAmbientVolume = viewModel::updateAmbientVolume,
            onSetAudioReverb = viewModel::setAudioReverb,
            onSetAyahGapMode = viewModel::setAyahGapMode,
            onSetIncludeIntro = viewModel::setIncludeIntro,
            onSetIncludeOutro = viewModel::setIncludeOutro,
            onUpdateOutroCta = viewModel::updateOutroCallToAction,
            onSetShowSafeZonesGuide = viewModel::setShowSafeZonesGuide,
            onTogglePlayPreview = viewModel::toggleAudioPreview,
            onStepPreviewAyah = viewModel::stepPreviewAyah,
            onRetryFetch = viewModel::loadSelectedAyahs,
            onGenerateVideo = viewModel::generateVideoShort,
            onExportCoverPng = viewModel::exportCoverThumbnail,
            onCopiedAyahText = { viewModel.showStatus("تم نسخ نص الآيات والترجمة") },
            onResetStudioDefaults = viewModel::resetStudioDefaults,
            onOpenBrandingTab = { navigateToTab(Routes.BRANDING) },
            onOpenLicensesTab = { navigateToTab(Routes.LICENSES) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 760.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MushafBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                androidx.compose.material3.Surface(
                    color = SanctuaryEmerald,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("المصحف الإلكتروني", style = MaterialTheme.typography.titleMedium)
                        Text("مونتاج", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondaryContainer)
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MidnightSlate) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelResId)
                                    )
                                },
                                label = { Text(stringResource(tab.labelResId)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BurnishedGold,
                                    selectedTextColor = BurnishedGold,
                                    indicatorColor = ElevatedCard,
                                    unselectedIconColor = MutedSand,
                                    unselectedTextColor = MutedSand
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(containerColor = MidnightSlate) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelResId)
                                    )
                                },
                                label = { Text(stringResource(tab.labelResId)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BurnishedGold,
                                    selectedTextColor = BurnishedGold,
                                    indicatorColor = ElevatedCard,
                                    unselectedIconColor = MutedSand,
                                    unselectedTextColor = MutedSand
                                ),
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.STUDIO,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.STUDIO) {
                        StudioScreen(
                            uiState = uiState,
                            audioPreviewState = audioPreviewState,
                            actions = studioActions
                        )
                    }
                    composable(Routes.BRANDING) {
                        BrandingScreen(
                            brandingConfig = uiState.brandingConfig,
                            onUpdateChannelName = viewModel::updateChannelName,
                            onUpdateBrandTagline = viewModel::updateBrandTagline,
                            onUpdateLogoFromUri = viewModel::updateLogoFromUri,
                            onRemoveLogo = viewModel::removeLogo,
                            onUpdatePosition = viewModel::updateWatermarkPosition,
                            onUpdateOpacity = viewModel::updateWatermarkOpacity,
                            onUpdateSize = viewModel::updateWatermarkSize,
                            onUpdateOffsets = viewModel::updateWatermarkOffsets,
                            onSetLogoShape = viewModel::setLogoShape,
                            onSetLogoGlowBorder = viewModel::setLogoGlowBorder,
                            onSetLogoAnimationStyle = viewModel::setLogoAnimationStyle,
                            onSetShowChannelBadge = viewModel::setShowChannelBadge,
                            onOpenLicensesTab = { navigateToTab(Routes.LICENSES) }
                        )
                    }
                    composable(Routes.LIBRARY) {
                        LibraryScreen(
                            exportedShorts = uiState.exportedShorts,
                            channelName = uiState.brandingConfig.channelName,
                            onWatchShort = { playingShort = it },
                            onSaveToGallery = viewModel::saveShortToGallery,
                            onShareShort = viewModel::shareShort,
                            onDeleteShort = viewModel::deleteShort,
                            onCopiedCaption = { viewModel.showStatus("تم نسخ الوصف والهاشتاقات بنجاح") },
                            onGoToStudio = { navigateToTab(Routes.STUDIO) }
                        )
                    }
                    composable(Routes.LICENSES) {
                        LicensesScreen(
                            onCopiedSummary = { viewModel.showStatus("تم نسخ ملخص التراخيص والإسناد") }
                        )
                    }
                }
            }
        }
    }
}
