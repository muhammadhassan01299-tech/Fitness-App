package com.example.core.designsystem

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BelcTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 188.dp,
    segmentedTicks: Boolean = true,
    accentColor: Color? = null
) {
    val palette = BelcTheme.palette
    val reducedMotion = rememberReducedMotion()
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 550, easing = FastOutSlowInEasing),
        label = "progress_ring"
    )
    val activeColor = accentColor ?: palette.primaryEmerald

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "$centerTitle $centerSubtitle" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 12.dp.toPx()
            val radius = (this.size.minDimension - strokePx * 2.4f) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            if (segmentedTicks) {
                val tickCount = 36
                val activeTicks = (animatedProgress * tickCount).roundToInt()
                val startDeg = -220f
                val sweepDeg = 260f
                for (i in 0 until tickCount) {
                    val angleRad = Math.toRadians((startDeg + (sweepDeg / (tickCount - 1)) * i).toDouble())
                    val innerR = radius - 6.dp.toPx()
                    val outerR = radius + 6.dp.toPx()
                    val p1 = Offset(
                        center.x + (innerR * cos(angleRad)).toFloat(),
                        center.y + (innerR * sin(angleRad)).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (outerR * cos(angleRad)).toFloat(),
                        center.y + (outerR * sin(angleRad)).toFloat()
                    )
                    val tickColor = if (i < activeTicks) activeColor else palette.textSecondary.copy(alpha = 0.22f)
                    drawLine(
                        color = tickColor,
                        start = p1,
                        end = p2,
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                drawArc(
                    color = palette.textSecondary.copy(alpha = 0.18f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(activeColor, palette.accentMint, activeColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.displaySmall,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AnimatedCounter(
    targetValue: Int,
    suffix: String = "",
    modifier: Modifier = Modifier
) {
    val palette = BelcTheme.palette
    val reducedMotion = rememberReducedMotion()
    val animatedValue by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 450),
        label = "counter"
    )
    Text(
        text = if (suffix.isNotEmpty()) "$animatedValue $suffix" else "$animatedValue",
        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        color = palette.textPrimary,
        modifier = modifier
    )
}

@Composable
fun WaterProgress(
    consumedMl: Int,
    goalMl: Int,
    modifier: Modifier = Modifier
) {
    val palette = BelcTheme.palette
    val reducedMotion = rememberReducedMotion()
    val safeGoal = goalMl.coerceAtLeast(500)
    val fraction = (consumedMl.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 500, easing = FastOutSlowInEasing),
        label = "water_fill"
    )

    Box(
        modifier = modifier
            .size(width = 112.dp, height = 188.dp)
            .semantics {
                contentDescription = "Hydration bottle at ${(fraction * 100).roundToInt()} percent, $consumedMl of $safeGoal ml"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val neckW = w * 0.34f
            val neckH = h * 0.14f
            val bodyTop = neckH + 6.dp.toPx()
            val bodyLeft = w * 0.12f
            val bodyRight = w * 0.88f
            val bodyWidth = bodyRight - bodyLeft
            val bodyHeight = h - bodyTop - 6.dp.toPx()

            // Bottle cap
            drawRoundRect(
                color = palette.textSecondary.copy(alpha = 0.35f),
                topLeft = Offset((w - neckW) / 2f, 2.dp.toPx()),
                size = Size(neckW, neckH * 0.72f),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            // Bottle body outline
            drawRoundRect(
                color = palette.glassSurfaceElevated,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(24.dp.toPx())
            )
            // Liquid fill inside body
            val innerPad = 4.dp.toPx()
            val fillableH = (bodyHeight - innerPad * 2) * animatedFraction
            if (fillableH > 2f) {
                val fillTop = bodyTop + bodyHeight - innerPad - fillableH
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(palette.accentMint.copy(alpha = 0.88f), palette.primaryEmerald.copy(alpha = 0.72f))
                    ),
                    topLeft = Offset(bodyLeft + innerPad, fillTop),
                    size = Size(bodyWidth - innerPad * 2, fillableH),
                    cornerRadius = CornerRadius(18.dp.toPx())
                )
            }
            // Glass specular highlight and border
            drawRoundRect(
                color = palette.borderTop,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(24.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx())
            )
            // Measurement tick lines on right edge
            for (step in 1..4) {
                val y = bodyTop + bodyHeight - (bodyHeight / 5f) * step
                drawLine(
                    color = palette.textSecondary.copy(alpha = 0.45f),
                    start = Offset(bodyRight + 4.dp.toPx(), y),
                    end = Offset(bodyRight + 10.dp.toPx(), y),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color? = null,
    height: Dp = 8.dp
) {
    val palette = BelcTheme.palette
    val reducedMotion = rememberReducedMotion()
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 400),
        label = "linear_bar"
    )
    val barColor = color ?: palette.primaryEmerald
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(palette.textSecondary.copy(alpha = 0.16f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(Brush.horizontalGradient(listOf(barColor, palette.accentMint)))
        )
    }
}

data class ChartEntry(
    val label: String,
    val value: Float?,
    val isHighlighted: Boolean = false
)

@Composable
fun ChartCard(
    title: String,
    subtitle: String,
    entries: List<ChartEntry>,
    unitLabel: String,
    modifier: Modifier = Modifier,
    emptyNote: String = "No entries recorded in this range."
) {
    val palette = BelcTheme.palette
    val hasAnyData = entries.any { it.value != null }
    val missingCount = entries.count { it.value == null }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentMint
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (!hasAnyData) {
            Text(
                text = emptyNote,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        } else {
            val maxVal = entries.mapNotNull { it.value }.maxOrNull()?.coerceAtLeast(1f) ?: 1f
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .semantics {
                        contentDescription = "$title chart with ${entries.size - missingCount} recorded points out of ${entries.size}"
                    }
            ) {
                val count = entries.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.48f).coerceIn(10.dp.toPx(), 26.dp.toPx())
                entries.forEachIndexed { idx, item ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val value = item.value
                    if (value != null && value > 0f) {
                        val barH = ((value / maxVal) * (size.height - 16.dp.toPx())).coerceAtLeast(6.dp.toPx())
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    if (item.isHighlighted) palette.accentMint else palette.primaryEmerald,
                                    palette.deepEmerald
                                )
                            ),
                            topLeft = Offset(centerX - barWidth / 2f, size.height - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(6.dp.toPx())
                        )
                    } else {
                        // Honest dashed/dot gap marker so missing days are never fabricated
                        drawCircle(
                            color = palette.textSecondary.copy(alpha = 0.35f),
                            radius = 3.dp.toPx(),
                            center = Offset(centerX, size.height - 6.dp.toPx())
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                entries.forEach { item ->
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.value == null) palette.textSecondary.copy(alpha = 0.55f) else palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (missingCount > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$missingCount day(s) with no recorded data shown as dots.",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun SleepAtmosphereCard(
    durationLabel: String,
    qualityLabel: String,
    bedWakeLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = BelcTheme.palette
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.bgPrimary.copy(alpha = 0.85f),
                            palette.deepEmerald.copy(alpha = 0.45f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val starOffsets = listOf(
                    Offset(0.14f, 0.22f), Offset(0.32f, 0.14f), Offset(0.68f, 0.20f),
                    Offset(0.84f, 0.34f), Offset(0.48f, 0.30f), Offset(0.22f, 0.46f)
                )
                starOffsets.forEach { rel ->
                    drawCircle(
                        color = palette.accentMint.copy(alpha = 0.35f),
                        radius = 1.8.dp.toPx(),
                        center = Offset(size.width * rel.x, size.height * rel.y)
                    )
                }
                val cloudPath = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, size.height * 0.78f)
                    cubicTo(
                        size.width * 0.25f, size.height * 0.62f,
                        size.width * 0.52f, size.height * 0.86f,
                        size.width * 0.78f, size.height * 0.68f
                    )
                    lineTo(size.width, size.height * 0.76f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(cloudPath, color = palette.primaryEmerald.copy(alpha = 0.14f))
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sleep Recovery",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = qualityLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accentMint
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = durationLabel,
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bedWakeLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun SkeletonLoader(
    modifier: Modifier = Modifier,
    height: Dp = 84.dp
) {
    val palette = BelcTheme.palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(22.dp))
            .background(palette.glassSurface.copy(alpha = 0.55f))
            .border(1.dp, palette.borderBottom, RoundedCornerShape(22.dp))
    )
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = BelcTheme.palette
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.primaryEmerald,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
            if (actionText != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                GlassButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = BelcTheme.palette
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = palette.danger,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
        }
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(12.dp))
            GlassOutlinedButton(text = "Retry", onClick = onRetry)
        }
    }
}

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val palette = BelcTheme.palette
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
        supportingText = if (!supportingText.isNullOrBlank()) ({ Text(supportingText) }) else null,
        isError = isError,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primaryEmerald,
            unfocusedBorderColor = palette.borderTop,
            focusedLabelColor = palette.accentMint,
            unfocusedLabelColor = palette.textSecondary,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            cursorColor = palette.primaryEmerald,
            focusedContainerColor = palette.glassSurface.copy(alpha = 0.55f),
            unfocusedContainerColor = palette.glassSurface.copy(alpha = 0.35f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun WellnessDisclaimerBanner(
    text: String,
    modifier: Modifier = Modifier,
    isSafetyWarning: Boolean = false
) {
    val palette = BelcTheme.palette
    val icon = if (isSafetyWarning) Icons.Outlined.Info else Icons.Outlined.VerifiedUser
    val tint = if (isSafetyWarning) palette.warning else palette.accentMint
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(tint.copy(alpha = 0.10f))
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}
