package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EchoGlassBackdropBottom
import com.example.ui.theme.EchoGlassBackdropTop
import com.example.ui.theme.EchoGlassRimHighlight
import com.example.ui.theme.EchoGlowCyan
import com.example.ui.theme.EchoGlowMint
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMint
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple
import com.example.ui.theme.EchoSignInPurpleDark

/**
 * Rich luminous aurora gradient backdrop behind all translucent glass surfaces.
 */
@Composable
fun EchoGlassBackdrop(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        EchoGlassBackdropTop,
                        Color(0xFFF6F8FC),
                        EchoGlassBackdropBottom
                    )
                )
            )
    ) {
        val w = size.width
        val h = size.height

        // Top-left luminous violet aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EchoGlowViolet.copy(alpha = 0.24f),
                    EchoGlowViolet.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.14f, h * 0.16f),
                radius = w.coerceAtLeast(h) * 0.55f
            ),
            radius = w.coerceAtLeast(h) * 0.55f,
            center = Offset(w * 0.14f, h * 0.16f)
        )

        // Bottom-right mint-emerald aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EchoSignInMint.copy(alpha = 0.24f),
                    EchoGlowMint.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.86f, h * 0.82f),
                radius = w.coerceAtLeast(h) * 0.58f
            ),
            radius = w.coerceAtLeast(h) * 0.58f,
            center = Offset(w * 0.86f, h * 0.82f)
        )

        // Center-right soft sky cyan glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EchoGlowCyan.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(w * 0.72f, h * 0.24f),
                radius = w.coerceAtLeast(h) * 0.42f
            ),
            radius = w.coerceAtLeast(h) * 0.42f,
            center = Offset(w * 0.72f, h * 0.24f)
        )
    }
}

/**
 * Draws an animated ambient glow halo behind a component when selected/chosen or clicked/pressed.
 */
fun Modifier.echoGlow(
    glowColor: Color = EchoGlowViolet,
    isActive: Boolean = false,
    isPressed: Boolean = false,
    cornerRadius: Dp = 24.dp,
    baseAlpha: Float = 0f
): Modifier = composed {
    val targetAlpha = when {
        isPressed -> 0.58f
        isActive -> 0.36f
        else -> baseAlpha
    }
    val targetSpread by animateDpAsState(
        targetValue = when {
            isPressed -> 14.dp
            isActive -> 9.dp
            baseAlpha > 0f -> 5.dp
            else -> 0.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glowSpread"
    )
    val animatedAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glowAlpha"
    )

    drawBehind {
        if (animatedAlpha > 0.01f && targetSpread > 0.dp) {
            val spreadPx = targetSpread.toPx()
            val radiusPx = cornerRadius.toPx() + spreadPx * 0.7f
            // Outer soft bloom
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = animatedAlpha * 0.65f),
                        glowColor.copy(alpha = animatedAlpha * 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = (maxOf(size.width, size.height) * 0.75f) + spreadPx
                ),
                topLeft = Offset(-spreadPx, -spreadPx),
                size = Size(size.width + spreadPx * 2f, size.height + spreadPx * 2f),
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
            // Tight inner luminous halo
            val innerSpread = spreadPx * 0.42f
            drawRoundRect(
                color = glowColor.copy(alpha = animatedAlpha * 0.42f),
                topLeft = Offset(-innerSpread, -innerSpread),
                size = Size(size.width + innerSpread * 2f, size.height + innerSpread * 2f),
                cornerRadius = CornerRadius(cornerRadius.toPx() + innerSpread, cornerRadius.toPx() + innerSpread)
            )
        }
    }
}

/**
 * Submits an action when pressing Enter/NumPadEnter on a laptop/hardware keyboard (unless Shift is held).
 */
fun Modifier.onHardwareEnterSubmit(
    enabled: Boolean = true,
    onSubmit: () -> Unit
): Modifier = onPreviewKeyEvent { event ->
    if (
        enabled &&
        event.type == KeyEventType.KeyDown &&
        !event.isShiftPressed &&
        (event.key == Key.Enter || event.key == Key.NumPadEnter)
    ) {
        onSubmit()
        true
    } else {
        false
    }
}

/**
 * Translucent frosted glass panel with specular highlight rim and optional selection/hover/press glow.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    cornerRadius: Dp = 20.dp,
    topAlpha: Float = 0.92f,
    bottomAlpha: Float = 0.85f,
    tintColor: Color = Color.White,
    borderTint: Color = EchoGlowViolet,
    isSelected: Boolean = false,
    glowColor: Color = EchoGlowViolet,
    showBorder: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isLit = isSelected || isPressed || (onClick != null && isHovered)
    val pressScale by animateFloatAsState(
        targetValue = when {
            onClick != null && isPressed -> 0.985f
            onClick != null && isHovered -> 1.008f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glassCardScale"
    )
    val borderBrush = if (isLit) {
        Brush.linearGradient(
            colors = listOf(
                glowColor.copy(alpha = 0.90f),
                EchoGlowCyan.copy(alpha = 0.55f),
                glowColor.copy(alpha = 0.75f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                EchoGlassRimHighlight,
                borderTint.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.65f)
            )
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(
                if (shape != RectangleShape && isLit) {
                    Modifier.echoGlow(
                        glowColor = glowColor,
                        isActive = isSelected || isHovered,
                        isPressed = isPressed,
                        cornerRadius = cornerRadius
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tintColor.copy(alpha = if (isSelected) (topAlpha + 0.06f).coerceAtMost(0.99f) else topAlpha),
                        tintColor.copy(alpha = if (isSelected) (bottomAlpha + 0.08f).coerceAtMost(0.96f) else bottomAlpha)
                    )
                )
            )
            .then(
                if (showBorder) {
                    Modifier.border(
                        width = if (isLit) 1.5.dp else 1.dp,
                        brush = borderBrush,
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (onClick != null) {
                    Modifier
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = glowColor),
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        content = content
    )
}

/**
 * Primary luminous glass button with glowing halo at rest and radiant bloom when pressed/clicked.
 */
@Composable
fun GlowGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glowColor: Color = EchoSignInPurple,
    secondaryColor: Color = EchoSignInPurpleDark,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            enabled && isPressed -> 0.96f
            enabled && isHovered -> 1.015f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glowButtonScale"
    )
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .echoGlow(
                glowColor = glowColor,
                isActive = enabled,
                isPressed = enabled && (isPressed || isHovered),
                cornerRadius = 28.dp,
                baseAlpha = if (enabled) 0.28f else 0f
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.94f),
                        secondaryColor.copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        glowColor,
                        EchoGlowCyan.copy(alpha = 0.8f)
                    )
                ),
                shape = shape
            )
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        ProvideTextStyle(
            value = MaterialTheme.typography.labelLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Secondary frosted translucent glass button with radiant click glow.
 */
@Composable
fun GlowOutlinedGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glowColor: Color = EchoGlowViolet,
    contentColor: Color = EchoSignInInk,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            enabled && isPressed -> 0.97f
            enabled && isHovered -> 1.012f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glowOutlinedScale"
    )
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .echoGlow(
                glowColor = glowColor,
                isActive = enabled && isHovered,
                isPressed = enabled && isPressed,
                cornerRadius = 26.dp
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isPressed || isHovered) 0.98f else 0.94f),
                        Color.White.copy(alpha = if (isPressed || isHovered) 0.92f else 0.86f)
                    )
                )
            )
            .border(
                width = if (isPressed || isHovered) 1.8.dp else 1.4.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.98f),
                        glowColor,
                        EchoGlowCyan
                    )
                ),
                shape = shape
            )
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = glowColor),
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        ProvideTextStyle(
            value = MaterialTheme.typography.labelLarge.copy(
                color = contentColor,
                fontWeight = FontWeight.Medium
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Selectable frosted glass pill/tab/chip with glowing rim + outer halo when chosen OR clicked.
 */
@Composable
fun GlowChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glowColor: Color = EchoGlowViolet,
    cornerRadius: Dp = 50.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.96f
            isHovered -> 1.012f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "choicePillScale"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            selected -> Color.White
            isPressed || isHovered -> glowColor
            else -> EchoSignInInk
        },
        label = "choicePillText"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .echoGlow(
                glowColor = glowColor,
                isActive = selected || isHovered,
                isPressed = isPressed,
                cornerRadius = 22.dp
            )
            .clip(shape)
            .background(
                brush = if (selected) {
                    Brush.linearGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.96f),
                            EchoSignInPurpleDark.copy(alpha = 0.98f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isPressed || isHovered) 0.96f else 0.90f),
                            Color.White.copy(alpha = if (isPressed || isHovered) 0.88f else 0.82f)
                        )
                    )
                }
            )
            .border(
                width = if (selected || isPressed || isHovered) 1.6.dp else 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        glowColor,
                        EchoGlowCyan
                    )
                ),
                shape = shape
            )
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (selected) Color.White else glowColor),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            androidx.compose.material3.Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Circular translucent glass icon button with radiant hover/press glow.
 */
@Composable
fun GlowIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glowColor: Color = EchoGlowViolet,
    containerColor: Color = Color.White.copy(alpha = 0.90f),
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            enabled && isPressed -> 0.92f
            enabled && isHovered -> 1.05f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glowIconScale"
    )

    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.5f
            }
            .echoGlow(
                glowColor = glowColor,
                isActive = enabled && isHovered,
                isPressed = enabled && isPressed,
                cornerRadius = 22.dp
            )
            .clip(CircleShape)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (isPressed || isHovered) glowColor.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.7f),
                shape = CircleShape
            )
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = glowColor),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
