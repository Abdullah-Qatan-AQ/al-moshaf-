package com.qatan.quranoffline.studio.ui.components

import com.qatan.quranoffline.studio.studioText
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.LogoAnimationStyle
import com.qatan.quranoffline.studio.model.LogoShape
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.ui.theme.VideoGold
import com.qatan.quranoffline.studio.ui.theme.VideoObsidian
import java.io.File

@Composable
fun WatermarkPreviewOverlay(
    brandingConfig: BrandingConfig,
    accentColor: Color = VideoGold,
    isOutroActive: Boolean = false,
    outroCallToAction: String = "",
    onDragOffsets: ((Float, Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val currentOnDragOffsets by rememberUpdatedState(onDragOffsets)
    var dragOffsetX by remember { mutableFloatStateOf(brandingConfig.watermarkOffsetX) }
    var dragOffsetY by remember { mutableFloatStateOf(brandingConfig.watermarkOffsetY) }
    var isDragging by remember { mutableStateOf(false) }
    LaunchedEffect(brandingConfig.watermarkOffsetX, brandingConfig.watermarkOffsetY) {
        if (!isDragging) {
            dragOffsetX = brandingConfig.watermarkOffsetX
            dragOffsetY = brandingConfig.watermarkOffsetY
        }
    }
    val hasLogo = brandingConfig.logoPath != null
    val channelText = brandingConfig.channelName.trim()
        .takeIf { brandingConfig.showChannelBadge && it.isNotEmpty() }
    if (!hasLogo && channelText == null && !isOutroActive) return

    val infiniteTransition = rememberInfiniteTransition(label = "logo_motion")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse_scale"
    )
    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float_y"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_glow_alpha"
    )

    val clipShape = when (brandingConfig.logoShape) {
        LogoShape.ROUNDED -> RoundedCornerShape(12.dp)
        LogoShape.CIRCLE -> CircleShape
        LogoShape.ORIGINAL -> RectangleShape
    }

    val effectivePos = if (isOutroActive && brandingConfig.logoAnimationStyle == LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER) {
        WatermarkPosition.CENTER
    } else {
        brandingConfig.watermarkPosition
    }

    val sizeScaleTarget = if (isOutroActive) 1.38f else 1.0f
    val animatedOutroScale by animateFloatAsState(
        targetValue = sizeScaleTarget,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "outro_logo_scale"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .clipToBounds()
                .then(
                    if (!isOutroActive && onDragOffsets != null) {
                        Modifier.pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { isDragging = true },
                                onDragEnd = {
                                    isDragging = false
                                    currentOnDragOffsets?.invoke(dragOffsetX, dragOffsetY)
                                },
                                onDragCancel = {
                                    isDragging = false
                                    dragOffsetX = brandingConfig.watermarkOffsetX
                                    dragOffsetY = brandingConfig.watermarkOffsetY
                                }
                            ) { _, dragAmount ->
                                dragOffsetX += dragAmount.x / size.width.toFloat().coerceAtLeast(1f)
                                dragOffsetY += dragAmount.y / size.height.toFloat().coerceAtLeast(1f)
                            }
                        }
                    } else Modifier
                )
        ) {
        val baseLogoDp = minOf(maxWidth, maxHeight) * brandingConfig.watermarkSizeRatio.coerceIn(0.10f, 0.30f)
        val blockWidth = (baseLogoDp + 54.dp).coerceAtMost(maxWidth * 0.72f)
        val blockHeight = baseLogoDp + (if (channelText != null) 28.dp else 4.dp)

        // Keep legacy anchor values for existing saved configurations. Once the
        // user drags, the full-frame offset becomes the source of truth.
        val rawXFraction = when (effectivePos) {
            WatermarkPosition.TOP_START, WatermarkPosition.BOTTOM_START -> 1f
            WatermarkPosition.TOP_CENTER, WatermarkPosition.CENTER, WatermarkPosition.BOTTOM_CENTER -> 0.5f
            WatermarkPosition.TOP_END, WatermarkPosition.BOTTOM_END -> 0f
        }
        val rawYFraction = when (effectivePos) {
            WatermarkPosition.TOP_START, WatermarkPosition.TOP_CENTER, WatermarkPosition.TOP_END -> 0f
            WatermarkPosition.CENTER -> 0.5f
            WatermarkPosition.BOTTOM_START, WatermarkPosition.BOTTOM_CENTER, WatermarkPosition.BOTTOM_END -> 1f
        }

        // The preview is the complete video frame. Keep only a tiny physical
        // inset so the logo remains visible at the edge; do not reserve large
        // UI-safe margins that make strips of the video unreachable.
        val edgeInset = 2.dp
        val hMargin = edgeInset
        val topMargin = edgeInset
        val bottomMargin = edgeInset

        val availableW = (maxWidth - blockWidth - hMargin * 2).coerceAtLeast(0.dp)
        val availableH = (maxHeight - blockHeight - topMargin - bottomMargin).coerceAtLeast(0.dp)

        // The offset is normalized to the entire visible video frame. This is
        // deliberately not limited to a small slider range: dragging anywhere
        // in the frame must move the logo by the same physical distance.
        val extraX = if (isOutroActive) 0.dp else maxWidth * dragOffsetX
        val extraY = if (isOutroActive) (-16).dp else maxHeight * dragOffsetY

        val targetX = (hMargin + availableW * rawXFraction + extraX)
            .let { blockX ->
                // The column is wider than the image when the channel badge is
                // present. Allow that invisible badge slack to extend outside
                // the frame so the actual logo can reach both video edges.
                val logoSlack = ((blockWidth - baseLogoDp) / 2f).coerceAtLeast(0.dp)
                blockX.coerceIn(
                    edgeInset - logoSlack,
                    (maxWidth - baseLogoDp - edgeInset - logoSlack)
                        .coerceAtLeast(edgeInset - logoSlack)
                )
            }
        val targetY = (topMargin + availableH * rawYFraction + extraY)
            .coerceIn(edgeInset, (maxHeight - blockHeight - edgeInset).coerceAtLeast(edgeInset))

        // Do not animate position while dragging: a long tween makes the logo
        // lag behind the finger and makes the control feel heavy.
        val animatedX = targetX
        val animatedY = targetY

        val animScale = when (brandingConfig.logoAnimationStyle) {
            LogoAnimationStyle.PULSE_GLOW -> pulseScale * animatedOutroScale
            else -> animatedOutroScale
        }
        val animFloatY = when (brandingConfig.logoAnimationStyle) {
            LogoAnimationStyle.FLOAT_SMOOTH, LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER -> floatOffsetDp.dp
            else -> 0.dp
        }

        Box(
            modifier = Modifier
                .then(
                    if (isOutroActive) {
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .align(Alignment.Center)
                            .offset(y = (-16).dp)
                    } else {
                        Modifier
                            .absoluteOffset(x = animatedX, y = animatedY + animFloatY)
                            .size(width = blockWidth, height = blockHeight)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .then(if (isOutroActive) Modifier.fillMaxWidth(0.88f) else Modifier)
                    .scale(animScale)
                    .alpha(if (isOutroActive) 1f else brandingConfig.watermarkOpacity),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (brandingConfig.logoPath != null) {
                    val borderMod = if (brandingConfig.logoGlowBorder) {
                        Modifier.border(
                            width = 1.6.dp,
                            color = accentColor.copy(
                                alpha = if (brandingConfig.logoAnimationStyle == LogoAnimationStyle.PULSE_GLOW) {
                                    glowAlpha
                                } else 0.78f
                            ),
                            shape = clipShape
                        )
                    } else Modifier

                    AsyncImage(
                        model = File(brandingConfig.logoPath),
                        contentDescription = studioText("شعار المستخدم"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(baseLogoDp)
                            .clip(clipShape)
                            .then(borderMod)
                    )
                }

                if (channelText != null) {
                    Surface(
                        color = VideoObsidian.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = channelText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFF6F1E7),
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                if (isOutroActive && outroCallToAction.isNotBlank()) {
                    Text(
                        text = outroCallToAction,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accentColor,
                            fontSize = 9.5.sp,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1
                        ,modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        }
    }
}
