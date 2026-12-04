@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
    ExperimentalFoundationApi::class
)

package com.soumit.lavishly.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soumit.lavishly.data.settings.HapticIntensity
import com.soumit.lavishly.ui.theme.LocalBlurEffectEnabled
import com.soumit.lavishly.ui.theme.LocalHapticEnabled
import com.soumit.lavishly.ui.theme.LocalHapticIntensity
import com.soumit.lavishly.ui.theme.LocalNavBarBlurEffectEnabled
import com.soumit.lavishly.ui.theme.LocalNavBarIsFloating
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.ltfan.m3x.backdrop.BackdropBlur
import top.ltfan.m3x.backdrop.BackdropFill
import top.ltfan.m3x.backdrop.BackdropLayerHandle
import top.ltfan.m3x.backdrop.BackdropLens
import top.ltfan.m3x.backdrop.BackdropStyle
import top.ltfan.m3x.backdrop.drawBackdrop
import top.ltfan.m3x.backdrop.highlight.Highlight
import top.ltfan.m3x.backdrop.styledSurface

fun performExpressiveHaptic(view: View, intensity: HapticIntensity) {
    val constant = when (intensity) {
        HapticIntensity.LIGHT -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        HapticIntensity.MEDIUM -> HapticFeedbackConstants.KEYBOARD_TAP
        HapticIntensity.STRONG -> HapticFeedbackConstants.CONTEXT_CLICK
    }
    view.performHapticFeedback(constant)
}

@Composable
fun rememberHapticOnClick(onClick: () -> Unit): () -> Unit {
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val intensity = LocalHapticIntensity.current
    return remember(view, hapticEnabled, intensity, onClick) {
        {
            if (hapticEnabled) {
                performExpressiveHaptic(view, intensity)
            }
            onClick()
        }
    }
}

fun Modifier.hapticClickable(
    enabled: Boolean = true,
    ripple: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val intensity = LocalHapticIntensity.current
    val interactionSource = remember { MutableInteractionSource() }
    this.clickable(
        interactionSource = interactionSource,
        indication = if (ripple) ripple() else null,
        enabled = enabled
    ) {
        if (hapticEnabled) {
            performExpressiveHaptic(view, intensity)
        }
        onClick()
    }
}

fun Modifier.hapticCombinedClickable(
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val intensity = LocalHapticIntensity.current
    this.combinedClickable(
        enabled = enabled,
        onClick = {
            if (hapticEnabled) {
                performExpressiveHaptic(view, intensity)
            }
            onClick()
        },
        onLongClick = onLongClick?.let { handler ->
            {
                if (hapticEnabled) {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
                handler()
            }
        }
    )
}

@Composable
fun Modifier.expressiveLiquidGlass(
    backdrop: BackdropLayerHandle?,
    shape: Shape,
    fallbackColor: Color,
    tintAlpha: Float = 0.42f,
    blurDp: Dp = 8.dp,
    tintColor: Color? = null
): Modifier {
    val blurEnabled = LocalBlurEffectEnabled.current && LocalNavBarBlurEffectEnabled.current
    if (!blurEnabled || backdrop == null) {
        return this
            .clip(shape)
            .background(fallbackColor)
    }

    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val surfaceTint = (tintColor ?: if (isLight) Color(0xFFFAFAFA) else Color(0xFF121216))
        .copy(alpha = tintAlpha)
    val glassStyle = remember(surfaceTint, blurDp) {
        BackdropStyle {
            blur = { BackdropBlur.Uniform(blurDp) }
            vibrancy = { 1.5f }
            lens = {
                BackdropLens(
                    refractionHeight = 24.dp,
                    refractionAmount = 24.dp,
                    depthEffect = true,
                    chromaticAberration = true
                )
            }
            fill = { BackdropFill(surfaceTint) }
            highlight = { Highlight.Default }
        }
    }

    return this
        .clip(shape)
        .drawBackdrop(
            backdrop = backdrop.backdrop,
            shape = { shape },
            render = { styledSurface(glassStyle) }
        )
}

@Composable
fun AnimatedMotionBlurSubtitle(
    subtitle: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier
) {
    val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()
    val scaleSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val motionBlurRadius = if (LocalBlurEffectEnabled.current) 8f else 0f

    AnimatedContent(
        targetState = subtitle,
        transitionSpec = {
            (slideInHorizontally(animationSpec = spatialSpec) + scaleIn(animationSpec = scaleSpec))
                .togetherWith(
                    slideOutHorizontally(animationSpec = spatialSpec) + scaleOut(animationSpec = scaleSpec)
                )
        },
        modifier = modifier,
        label = "ExpressiveSubtitleAnimation"
    ) { targetSubtitle ->
        val blurRadius by transition.animateFloat(
            transitionSpec = { scaleSpec },
            label = "SubtitleMotionBlur"
        ) { state ->
            when (state) {
                EnterExitState.PreEnter -> motionBlurRadius
                EnterExitState.Visible -> 0f
                EnterExitState.PostExit -> motionBlurRadius
            }
        }

        Text(
            text = targetSubtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = color,
            modifier = Modifier.blur(
                radiusX = blurRadius.dp,
                radiusY = (blurRadius * 0.25f).dp,
                edgeTreatment = BlurredEdgeTreatment.Unbounded
            )
        )
    }
}

@Composable
fun ExpressiveSubtitleTopBar(
    title: String,
    subtitle: String,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
        },
        subtitle = {
            if (subtitle.isNotBlank()) {
                AnimatedMotionBlurSubtitle(
                    subtitle = subtitle,
                    color = subtitleColor
                )
            }
        },
        navigationIcon = navigationIcon,
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = titleColor,
            navigationIconContentColor = titleColor,
            actionIconContentColor = titleColor
        )
    )
}

@Composable
fun ExpressiveTooltipIconButton(
    tooltipText: String,
    onClick: () -> Unit,
    anchorPosition: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    content: @Composable () -> Unit
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(anchorPosition),
        tooltip = {
            PlainTooltip {
                Text(tooltipText)
            }
        },
        state = rememberTooltipState()
    ) {
        IconButton(onClick = rememberHapticOnClick(onClick)) {
            content()
        }
    }
}

@Composable
fun ExpressiveMediumBackTopBar(
    title: String,
    onNavigateBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    containerColor: Color = Color.Transparent
) {
    val collapsed = scrollBehavior.state.collapsedFraction > 0.5f
    val titleStartPadding by animateDpAsState(
        targetValue = if (collapsed) 6.dp else 0.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "titleStartPadding"
    )
    MediumTopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = titleStartPadding.coerceAtLeast(0.dp))
            )
        },
        navigationIcon = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Right),
                tooltip = { PlainTooltip { Text("Back") } },
                state = rememberTooltipState()
            ) {
                Crossfade(
                    targetState = collapsed,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                    label = "backButtonMorph"
                ) { isCollapsed ->
                    if (isCollapsed) {
                        FilledIconButton(onClick = rememberHapticOnClick(onNavigateBack)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    } else {
                        FilledTonalIconButton(onClick = rememberHapticOnClick(onNavigateBack)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = containerColor
        ),
        scrollBehavior = scrollBehavior
    )
}

@Immutable
data class ExpressiveCardData(
    val title: String,
    val headline: String,
    val subhead: String = "",
    val icon: ImageVector,
    val backgroundIcon: ImageVector = icon,
    val backgroundIconOffset: Dp = 28.dp,
    val badges: List<String> = emptyList(),
    val secondaryBadgeIndices: Set<Int> = setOf(0),
    val accentColor: Color? = null,
    val onAccentColor: Color? = null,
    val containerColor: Color? = null,
    val onHelpClick: (() -> Unit)? = null,
    val onClick: (() -> Unit)? = null
)

@Composable
fun ExpressiveOverviewCard(
    data: ExpressiveCardData,
    modifier: Modifier = Modifier
) {
    val hapticClick = data.onClick?.let { rememberHapticOnClick(it) }
    val cardColors = CardDefaults.cardColors(
        containerColor = data.containerColor ?: MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        disabledContentColor = MaterialTheme.colorScheme.onSurface
    )
    val cardElevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    val cardShape = RoundedCornerShape(24.dp)

    if (hapticClick != null) {
        Card(
            onClick = hapticClick,
            modifier = modifier.fillMaxWidth(),
            shape = cardShape,
            colors = cardColors,
            elevation = cardElevation
        ) {
            ExpressiveOverviewCardContent(data)
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = cardShape,
            colors = cardColors,
            elevation = cardElevation
        ) {
            ExpressiveOverviewCardContent(data)
        }
    }
}

@Composable
private fun ExpressiveOverviewCardContent(data: ExpressiveCardData) {
    val primaryTint = data.accentColor ?: MaterialTheme.colorScheme.primary
    val onPrimaryTint = data.onAccentColor ?: MaterialTheme.colorScheme.onPrimary

    Box(modifier = Modifier.fillMaxWidth()) {
        Icon(
            imageVector = data.backgroundIcon,
            contentDescription = null,
            tint = primaryTint,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(152.dp)
                .offset(x = 12.dp, y = data.backgroundIconOffset)
                .alpha(0.24f)
        )

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryTint)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = data.icon,
                            contentDescription = null,
                            tint = onPrimaryTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = primaryTint,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (data.onHelpClick != null) {
                    IconButton(
                        onClick = rememberHapticOnClick(data.onHelpClick),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Help",
                            tint = primaryTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = data.headline,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (data.subhead.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = data.subhead,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (data.badges.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    data.badges.forEachIndexed { index, badge ->
                        val isSecondary = index in data.secondaryBadgeIndices
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSecondary) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.tertiary
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSecondary) MaterialTheme.colorScheme.onSecondary
                                else MaterialTheme.colorScheme.onTertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

fun expressiveGroupItemShape(index: Int, count: Int): RoundedCornerShape {
    return when {
        count <= 1 -> RoundedCornerShape(24.dp)
        index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
        index == count - 1 -> RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
        else -> RoundedCornerShape(8.dp)
    }
}

@Composable
fun ExpressiveGroupedNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeContainerColor: Color = MaterialTheme.colorScheme.primary,
    badgeContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    trailing: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .hapticClickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeContentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Immutable
data class ExpressiveNavItem(
    val label: String,
    val iconUnselected: ImageVector,
    val iconSelected: ImageVector,
    val badgeCount: Int = 0,
    val showDotBadge: Boolean = false
)

@Composable
fun ExpressiveFloatingNavBar(
    items: List<ExpressiveNavItem>,
    pagerState: PagerState,
    coroutineScope: CoroutineScope,
    backdrop: BackdropLayerHandle,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onAccentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val navBarIsFloating = LocalNavBarIsFloating.current
    val navBarBlurEffectEnabled = LocalNavBarBlurEffectEnabled.current && LocalBlurEffectEnabled.current

    if (!navBarIsFloating) {
        ShortNavigationBar(modifier = modifier) {
            items.forEachIndexed { index, item ->
                val isSelected = pagerState.currentPage == index
                ShortNavigationBarItem(
                    selected = isSelected,
                    onClick = rememberHapticOnClick {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    icon = {
                        NavIconWithBadge(
                            item = item,
                            isSelected = isSelected,
                            tint = null,
                            accentColor = accentColor,
                            onAccentColor = onAccentColor
                        )
                    },
                    label = {
                        Text(text = item.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                )
            }
        }
        return
    }

    val solidBackgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val surfaceTint = if (isLightSurface) {
        Color(0xFFFAFAFA).copy(alpha = 0.42f)
    } else {
        Color(0xFF121216).copy(alpha = 0.42f)
    }
    val glassStyle = remember(surfaceTint) {
        BackdropStyle {
            blur = { BackdropBlur.Uniform(8.dp) }
            vibrancy = { 1.5f }
            lens = {
                BackdropLens(
                    refractionHeight = 24.dp,
                    refractionAmount = 24.dp,
                    depthEffect = true,
                    chromaticAberration = true
                )
            }
            fill = { BackdropFill(surfaceTint) }
            highlight = { Highlight.Default }
        }
    }

    val indicatorColor = if (navBarBlurEffectEnabled) {
        if (isLightSurface) {
            Color.White.copy(alpha = 0.55f)
        } else {
            Color.White.copy(alpha = 0.16f)
        }
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }

    val barShape = CircleShape
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val intensity = LocalHapticIntensity.current

    Surface(
        modifier = modifier
            .clip(barShape)
            .then(
                if (navBarBlurEffectEnabled) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop.backdrop,
                        shape = { barShape },
                        render = { styledSurface(glassStyle) }
                    )
                } else {
                    Modifier.background(solidBackgroundColor)
                }
            ),
        shape = barShape,
        color = Color.Transparent,
        border = if (!navBarBlurEffectEnabled) {
            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        } else {
            null
        },
        shadowElevation = if (navBarBlurEffectEnabled) 0.dp else 4.dp
    ) {
        Box(modifier = Modifier.padding(4.dp)) {
            BoxWithConstraints(modifier = Modifier.matchParentSize()) {
                val spacing = 6.dp
                val itemWidth = (maxWidth - spacing * (items.size - 1)) / items.size

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(itemWidth)
                        .graphicsLayer {
                            val spacingPx = spacing.toPx()
                            val itemWidthPx = itemWidth.toPx()
                            val offset = pagerState.currentPage + pagerState.currentPageOffsetFraction
                            translationX = offset * (itemWidthPx + spacingPx)
                        }
                        .clip(CircleShape)
                        .background(indicatorColor)
                )
            }

            var lastTargetIndex by remember { mutableIntStateOf(pagerState.currentPage) }

            LaunchedEffect(pagerState.currentPage) {
                if (!pagerState.isScrollInProgress) {
                    lastTargetIndex = pagerState.currentPage
                }
            }

            Row(
                modifier = Modifier.pointerInput(items.size) {
                    detectHorizontalDragGestures(
                        onDragEnd = { lastTargetIndex = pagerState.currentPage },
                        onDragCancel = { lastTargetIndex = pagerState.currentPage },
                        onHorizontalDrag = { change, _ ->
                            val x = change.position.x
                            val targetIndex = (x / (size.width.toFloat() / items.size))
                                .toInt()
                                .coerceIn(0, items.size - 1)
                            if (targetIndex != lastTargetIndex) {
                                lastTargetIndex = targetIndex
                                if (hapticEnabled) {
                                    performExpressiveHaptic(view, intensity)
                                }
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(targetIndex)
                                }
                            }
                        }
                    )
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = pagerState.currentPage == index
                    ExpressiveFloatingNavBarItem(
                        item = item,
                        isSelected = isSelected,
                        accentColor = accentColor,
                        onAccentColor = onAccentColor,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveFloatingNavBarItem(
    item: ExpressiveNavItem,
    isSelected: Boolean,
    accentColor: Color,
    onAccentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navBarBlurEffectEnabled = LocalNavBarBlurEffectEnabled.current && LocalBlurEffectEnabled.current
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (navBarBlurEffectEnabled) {
                if (isDarkSurface) Color.White else Color.Black
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "NavItemContentColor"
    )

    Box(
        modifier = modifier.hapticClickable(onClick = onClick, ripple = false),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 6.5.dp)
        ) {
            NavIconWithBadge(
                item = item,
                isSelected = isSelected,
                tint = contentColor,
                accentColor = accentColor,
                onAccentColor = onAccentColor
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = item.label,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.4.sp)
            )
        }
    }
}

@Composable
private fun NavIconWithBadge(
    item: ExpressiveNavItem,
    isSelected: Boolean,
    tint: Color?,
    accentColor: Color,
    onAccentColor: Color
) {
    BadgedBox(
        badge = {
            if (item.badgeCount > 0) {
                Badge(
                    containerColor = accentColor,
                    contentColor = onAccentColor
                ) {
                    Text(if (item.badgeCount > 99) "99+" else item.badgeCount.toString())
                }
            } else if (item.showDotBadge) {
                Badge(containerColor = accentColor)
            }
        }
    ) {
        Crossfade(
            targetState = isSelected,
            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
            label = "NavIconCrossfade"
        ) { selected ->
            val icon = if (selected) item.iconSelected else item.iconUnselected
            if (tint != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = item.label,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
