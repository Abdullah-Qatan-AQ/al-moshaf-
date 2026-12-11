package com.qatan.quranoffline.studio.ui.screens

import com.qatan.quranoffline.studio.studioText
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.LogoAnimationStyle
import com.qatan.quranoffline.studio.model.LogoShape
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.ui.components.WatermarkPreviewOverlay
import com.qatan.quranoffline.studio.ui.theme.AmiriFontFamily
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.ElevatedCardHigh
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrandingScreen(
    brandingConfig: BrandingConfig,
    onUpdateChannelName: (String) -> Unit,
    onUpdateBrandTagline: (String) -> Unit,
    onUpdateLogoFromUri: (Uri) -> Unit,
    onRemoveLogo: () -> Unit,
    onUpdatePosition: (WatermarkPosition) -> Unit,
    onUpdateOpacity: (Float) -> Unit,
    onUpdateSize: (Float) -> Unit,
    onUpdateOffsets: (Float, Float) -> Unit,
    onSetLogoShape: (LogoShape) -> Unit,
    onSetLogoGlowBorder: (Boolean) -> Unit,
    onSetLogoAnimationStyle: (LogoAnimationStyle) -> Unit,
    onSetShowChannelBadge: (Boolean) -> Unit,
    onOpenLicensesTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewOutroGlide by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(onUpdateLogoFromUri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.branding_section_title),
            style = MaterialTheme.typography.headlineSmall,
            color = BurnishedGold,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = studioText("تحكم كامل في شعار قناتك وشكله وحركته وموقعه الدقيق على الفيديو وفي الخاتمة."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        // Live Animated 9:16 Miniature Watermark Preview
        Box(
            modifier = Modifier
                .widthIn(max = 224.dp)
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, BurnishedGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_bg_mosque_night),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.52f))
            )
            if (!previewOutroGlide) {
                Text(
                    text = "﴿ وَذَكِّرْ فَإِنَّ الذِّكْرَىٰ تَنفَعُ الْمُؤْمِنِينَ ﴾",
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp)
                )
            } else {
                Text(
                    text = "﴿ صَدَقَ اللَّهُ الْعَظِيمُ ﴾",
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = BurnishedGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                )
            }
            WatermarkPreviewOverlay(
                brandingConfig = brandingConfig,
                isOutroActive = previewOutroGlide,
                outroCallToAction = brandingConfig.brandTagline.ifBlank { studioText("اشترك في القناة") },
                modifier = Modifier.fillMaxSize()
            )
        }

        FilterChip(
            selected = previewOutroGlide,
            onClick = { previewOutroGlide = !previewOutroGlide },
            leadingIcon = { Icon(Icons.Default.Animation, contentDescription = null, modifier = Modifier.size(18.dp)) },
            label = {
                Text(
                    studioText(if (previewOutroGlide) "العودة لمشهد التلاوة" else "تجربة حركة انتقال الشعار لوسط الخاتمة")
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = BurnishedGold
            ),
            modifier = Modifier.testTag("preview_outro_glide_chip")
        )

        // Logo Picker Card
        Surface(
            color = ElevatedCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (brandingConfig.logoPath != null) {
                        AsyncImage(
                            model = File(brandingConfig.logoPath),
                            contentDescription = studioText("الشعار الحالي"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElevatedCardHigh)
                                .border(1.dp, BurnishedGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElevatedCardHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = BurnishedGold)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = studioText(if (brandingConfig.logoPath != null) "تم اختيار شعارك" else "لم يتم اختيار شعار بعد"),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                        Text(
                            text = studioText("يفضّل صورة PNG بخلفية شفافة أو شعار مربع"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            logoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pick_logo_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.pick_logo_button))
                    }

                    if (brandingConfig.logoPath != null) {
                        OutlinedButton(
                            onClick = onRemoveLogo,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("remove_logo_button")
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.remove_logo_button))
                        }
                    }
                }
            }
        }

        // Channel Handle, Shape, Animation & Position
        Surface(
            color = ElevatedCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = brandingConfig.channelName,
                    onValueChange = onUpdateChannelName,
                    label = { Text(stringResource(R.string.channel_name_label)) },
                    placeholder = { Text(stringResource(R.string.channel_name_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_name_input")
                )

                OutlinedTextField(
                    value = brandingConfig.brandTagline,
                    onValueChange = onUpdateBrandTagline,
                    label = { Text(studioText("عبارة تعريفية تظهر في الخاتمة (اختياري)")) },
                    placeholder = { Text(studioText("مثال: تلاوات خاشعة تلامس القلوب")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(studioText("إظهار شارة اسم القناة"), style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    Switch(checked = brandingConfig.showChannelBadge, onCheckedChange = onSetShowChannelBadge)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(studioText("إطار ذهبي مضيء حول الشعار"), style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    Switch(checked = brandingConfig.logoGlowBorder, onCheckedChange = onSetLogoGlowBorder)
                }

                Text(studioText("شكل قص الشعار"), style = MaterialTheme.typography.titleSmall, color = BurnishedGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LogoShape.entries.forEach { shape ->
                        FilterChip(
                            selected = brandingConfig.logoShape == shape,
                            onClick = { onSetLogoShape(shape) },
                            label = { Text(studioText(shape.labelAr)) }
                        )
                    }
                }

                Text(studioText("حركة الشعار (الأنيميشن)"), style = MaterialTheme.typography.titleSmall, color = BurnishedGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LogoAnimationStyle.entries.forEach { anim ->
                        FilterChip(
                            selected = brandingConfig.logoAnimationStyle == anim,
                            onClick = { onSetLogoAnimationStyle(anim) },
                            label = { Text(studioText(anim.labelAr)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = SanctuaryEmerald
                            )
                        )
                    }
                }

                Text(studioText("موقع الشعار على الفيديو"), style = MaterialTheme.typography.titleSmall, color = BurnishedGold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    WatermarkPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = brandingConfig.watermarkPosition == pos,
                            onClick = { onUpdatePosition(pos) },
                            label = { Text(studioText(pos.labelAr)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = BurnishedGold
                            )
                        )
                    }
                }

                Text(studioText("حجم الشعار (${(brandingConfig.watermarkSizeRatio * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
                Slider(
                    value = brandingConfig.watermarkSizeRatio,
                    onValueChange = onUpdateSize,
                    valueRange = 0.10f..0.30f,
                    colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold)
                )

                Text(studioText("شفافية الشعار (${(brandingConfig.watermarkOpacity * 100).toInt()}%)"), style = MaterialTheme.typography.labelMedium, color = WarmIvory)
                Slider(
                    value = brandingConfig.watermarkOpacity,
                    onValueChange = onUpdateOpacity,
                    valueRange = 0.25f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(studioText("إزاحة دقيقة لموقع الشعار (أفقي / عمودي)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (brandingConfig.watermarkOffsetX != 0f || brandingConfig.watermarkOffsetY != 0f) {
                        IconButton(onClick = { onUpdateOffsets(0f, 0f) }) {
                            Icon(Icons.Default.RestartAlt, contentDescription = studioText("إعادة ضبط الموقع"), tint = BurnishedGold)
                        }
                    }
                }
                Slider(
                    value = brandingConfig.watermarkOffsetX,
                    onValueChange = { onUpdateOffsets(it, brandingConfig.watermarkOffsetY) },
                    valueRange = -0.35f..0.35f,
                    colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald)
                )
                Slider(
                    value = brandingConfig.watermarkOffsetY,
                    onValueChange = { onUpdateOffsets(brandingConfig.watermarkOffsetX, it) },
                    valueRange = -0.35f..0.35f,
                    colors = SliderDefaults.colors(thumbColor = SanctuaryEmerald, activeTrackColor = SanctuaryEmerald)
                )
            }
        }

        // Open Licenses Tab CTA
        OutlinedButton(
            onClick = onOpenLicensesTab,
            border = BorderStroke(1.dp, SanctuaryEmerald.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SanctuaryEmerald)
            Spacer(modifier = Modifier.width(8.dp))
            Text(studioText("الانتقال إلى قسم التراخيص والحقوق (Google Play)"), color = SanctuaryEmerald)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
