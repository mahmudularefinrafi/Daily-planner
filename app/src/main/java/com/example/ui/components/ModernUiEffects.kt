package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// --------------------------------------------------
// 1. Aurora Animated Background Canvas
// --------------------------------------------------
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AuroraTransition")

    val t1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora1"
    )

    val t2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora2"
    )

    val baseBg = MaterialTheme.colorScheme.background
    val pCol = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val sCol = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
    val tCol = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)

    Box(modifier = modifier.background(baseBg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (w == 0f || h == 0f) return@Canvas

            // Dynamic Blob 1
            val c1 = Offset(
                x = w * 0.3f + sin(t1) * w * 0.2f,
                y = h * 0.2f + cos(t1) * h * 0.15f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pCol, Color.Transparent),
                    center = c1,
                    radius = w * 0.6f
                ),
                center = c1,
                radius = w * 0.6f
            )

            // Dynamic Blob 2
            val c2 = Offset(
                x = w * 0.7f + cos(t2) * w * 0.25f,
                y = h * 0.6f + sin(t2) * h * 0.2f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(sCol, Color.Transparent),
                    center = c2,
                    radius = w * 0.7f
                ),
                center = c2,
                radius = w * 0.7f
            )

            // Dynamic Blob 3
            val c3 = Offset(
                x = w * 0.4f + sin(t2 * 1.3f) * w * 0.3f,
                y = h * 0.8f + cos(t1 * 1.1f) * h * 0.15f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tCol, Color.Transparent),
                    center = c3,
                    radius = w * 0.5f
                ),
                center = c3,
                radius = w * 0.5f
            )
        }

        content()
    }
}

// --------------------------------------------------
// 2. Glassmorphism Surface Container
// --------------------------------------------------
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    cardStyle: String = "Glassmorphic",
    backgroundColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
    borderColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
    elevation: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val effectiveBg = when (cardStyle) {
        "Minimal" -> MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        "Outlined" -> MaterialTheme.colorScheme.surface
        "Elevated" -> MaterialTheme.colorScheme.surface
        "Neon" -> MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        else -> backgroundColor
    }

    val effectiveElevation = when (cardStyle) {
        "Minimal" -> 1.dp
        "Outlined" -> 0.dp
        "Elevated" -> 10.dp
        "Neon" -> 4.dp
        else -> elevation
    }

    val primaryCol = MaterialTheme.colorScheme.primary

    val cardBorderModifier = when (cardStyle) {
        "Outlined" -> Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, shape)
        "Neon" -> Modifier.border(2.dp, Brush.linearGradient(listOf(primaryCol, primaryCol.copy(alpha = 0.3f))), shape)
        "Minimal" -> Modifier.border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), shape)
        else -> {
            val glassBorder = Brush.linearGradient(
                colors = listOf(
                    borderColor.copy(alpha = 0.4f),
                    borderColor.copy(alpha = 0.05f)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
            Modifier.border(1.dp, glassBorder, shape)
        }
    }

    Card(
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = effectiveElevation),
        colors = CardDefaults.cardColors(containerColor = effectiveBg),
        modifier = modifier
            .then(cardBorderModifier)
            .then(
                if (onClick != null) {
                    Modifier.bounceClick(onClick = onClick)
                } else Modifier
            )
    ) {
        Column(content = content)
    }
}

// --------------------------------------------------
// 3. Floating Floating Motion & Bounce Micro-Interaction
// --------------------------------------------------
fun Modifier.floatingMotion(): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "FloatingMotion")
    val dy by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatingY"
    )

    this.graphicsLayer {
        translationY = dy
    }
}

fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bounceScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    isPressed = true
                    tryAwaitRelease()
                    isPressed = false
                },
                onTap = { onClick() }
            )
        }
}

// --------------------------------------------------
// 4. Shimmer Skeleton Loading Effect
// --------------------------------------------------
fun Modifier.shimmerLoading(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f)
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 300f, translateAnim - 300f),
        end = Offset(translateAnim, translateAnim)
    )

    this.background(brush)
}

// --------------------------------------------------
// 5. Custom Animated Checkmark Component
// --------------------------------------------------
@Composable
fun AnimatedCheckmark(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkColor: Color = MaterialTheme.colorScheme.primary
) {
    val progress = remember { Animatable(if (checked) 1f else 0f) }

    LaunchedEffect(checked) {
        progress.animateTo(
            targetValue = if (checked) 1f else 0f,
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = if (checked) checkColor else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .background(
                if (checked) checkColor.copy(alpha = 0.15f) else Color.Transparent
            )
            .bounceClick { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        if (progress.value > 0f) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val p = progress.value
                val path = Path().apply {
                    val w = size.width
                    val h = size.height

                    val p1 = Offset(w * 0.15f, h * 0.5f)
                    val p2 = Offset(w * 0.42f, h * 0.78f)
                    val p3 = Offset(w * 0.88f, h * 0.22f)

                    moveTo(p1.x, p1.y)

                    if (p <= 0.4f) {
                        val segP = p / 0.4f
                        val currentX = p1.x + (p2.x - p1.x) * segP
                        val currentY = p1.y + (p2.y - p1.y) * segP
                        lineTo(currentX, currentY)
                    } else {
                        lineTo(p2.x, p2.y)
                        val segP = (p - 0.4f) / 0.6f
                        val currentX = p2.x + (p3.x - p2.x) * segP
                        val currentY = p2.y + (p3.y - p2.y) * segP
                        lineTo(currentX, currentY)
                    }
                }

                drawPath(
                    path = path,
                    color = checkColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

// --------------------------------------------------
// 6. Confetti Burst Physics Particle System
// --------------------------------------------------
private data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var color: Color,
    var rotation: Float,
    var vRot: Float,
    var alpha: Float = 1f
)

@Composable
fun ConfettiOverlay(
    trigger: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!trigger) return

    val particles = remember {
        mutableStateListOf<ConfettiParticle>().apply {
            val colors = listOf(
                Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
                Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFEC4899)
            )
            for (i in 0..60) {
                val angle = Random.nextFloat() * Math.PI.toFloat() * 2f
                val speed = Random.nextFloat() * 18f + 8f
                add(
                    ConfettiParticle(
                        x = 0f,
                        y = 0f,
                        vx = cos(angle) * speed,
                        vy = sin(angle) * speed - 12f,
                        size = Random.nextFloat() * 12f + 8f,
                        color = colors[Random.nextInt(colors.size)],
                        rotation = Random.nextFloat() * 360f,
                        vRot = Random.nextFloat() * 20f - 10f
                    )
                )
            }
        }
    }

    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(trigger) {
        val startTime = System.currentTimeMillis()
        val duration = 1800L
        while (true) {
            val elapsed = System.currentTimeMillis() - startTime
            val frac = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
            progress = frac

            // Update particle positions
            particles.forEach { p ->
                p.x += p.vx
                p.y += p.vy
                p.vy += 0.85f // gravity
                p.rotation += p.vRot
                p.alpha = (1f - frac).coerceIn(0f, 1f)
            }

            if (frac >= 1f) {
                onFinished()
                break
            }
            delay(16)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width / 2f
        val centerY = size.height / 3f

        particles.forEach { p ->
            val px = centerX + p.x
            val py = centerY + p.y

            if (p.alpha > 0f) {
                rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                    drawRect(
                        color = p.color.copy(alpha = p.alpha),
                        topLeft = Offset(px - p.size / 2f, py - p.size / 2f),
                        size = Size(p.size, p.size * 0.6f)
                    )
                }
            }
        }
    }
}
