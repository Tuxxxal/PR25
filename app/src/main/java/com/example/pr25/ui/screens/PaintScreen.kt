package com.example.pr25.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.pr25.R
import com.example.pr25.ui.theme.Pr25Theme
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private enum class SceneMode(
    val title: String,
    val skyTop: Color,
    val skyBottom: Color,
    val sun: Color,
    val meadow: Color,
    val text: Color,
    val accent: Color,
) {
    Day(
        title = "День",
        skyTop = Color(0xFF76C7F2),
        skyBottom = Color(0xFFE7F7FF),
        sun = Color(0xFFFFD84D),
        meadow = Color(0xFF43A047),
        text = Color(0xFF1565C0),
        accent = Color(0xFF6E6E6E),
    ),
    Sunset(
        title = "Закат",
        skyTop = Color(0xFFFF9A62),
        skyBottom = Color(0xFFFFE2A8),
        sun = Color(0xFFFFC247),
        meadow = Color(0xFF5E9F4C),
        text = Color(0xFF7A3F00),
        accent = Color(0xFF75533B),
    ),
    Night(
        title = "Ночь",
        skyTop = Color(0xFF172A55),
        skyBottom = Color(0xFF596A8A),
        sun = Color(0xFFF8E7A1),
        meadow = Color(0xFF2F6D45),
        text = Color(0xFFE8F1FF),
        accent = Color(0xFFD9DEEA),
    ),
}

@Composable
fun PaintScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    @DrawableRes catImageRes: Int = R.drawable.cat_for_drawing,
) {
    val context = LocalContext.current
    var sceneMode by remember { mutableStateOf(SceneMode.Day) }

    val catImage = remember(catImageRes) {
        ImageBitmap.imageResource(context.resources, catImageRes)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .safeDrawingPadding()
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("paint_canvas")
        ) {
            drawScene(
                mode = sceneMode,
                catImage = catImage,
            )
        }

        SceneModeSelector(
            selectedMode = sceneMode,
            onModeSelected = { sceneMode = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("scene_mode_selector"),
        )
    }
}

private fun DrawScope.drawScene(
    mode: SceneMode,
    catImage: ImageBitmap,
) {
    val canvasWidth = size.width
    val canvasHeight = size.height
    val shortSide = min(canvasWidth, canvasHeight)
    val isPortrait = canvasHeight > canvasWidth
    val safeEdge = shortSide * if (isPortrait) 0.06f else 0.045f

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(mode.skyTop, mode.skyBottom),
            startY = 0f,
            endY = canvasHeight,
        ),
        size = Size(canvasWidth, canvasHeight),
    )

    val sunRadius = shortSide * if (isPortrait) 0.105f else 0.1f
    val sunCenter = Offset(
        x = canvasWidth - safeEdge - sunRadius,
        y = safeEdge + sunRadius,
    )

    drawSunWithRays(
        center = sunCenter,
        radius = sunRadius,
        color = mode.sun,
        rayColor = mode.sun.copy(alpha = 0.34f),
    )

    if (mode == SceneMode.Night) {
        drawStars(shortSide = shortSide)
    } else {
        drawClouds(shortSide = shortSide, isPortrait = isPortrait)
    }

    val meadowTop = canvasHeight * if (isPortrait) 0.72f else 0.6f

    drawMeadow(
        top = meadowTop,
        width = canvasWidth,
        height = canvasHeight,
        color = mode.meadow,
    )

    drawFlowers(
        meadowTop = meadowTop,
        shortSide = shortSide,
        isPortrait = isPortrait,
    )

    val catTargetWidth = canvasWidth * if (isPortrait) 0.36f else 0.26f
    val catTargetHeight = catTargetWidth * catImage.height.toFloat() / catImage.width.toFloat()
    val maxCatHeight = if (isPortrait) {
        meadowTop - canvasHeight * 0.42f
    } else {
        canvasHeight * 0.44f
    }
    val catSize = Size(
        width = catTargetWidth,
        height = min(catTargetHeight, maxCatHeight),
    )
    val catGroundY = meadowTop + shortSide * if (isPortrait) 0.035f else 0.045f
    val catOffset = Offset(
        x = if (isPortrait) canvasWidth - safeEdge - catSize.width else canvasWidth * 0.6f,
        y = catGroundY - catSize.height,
    )

    drawImage(
        image = catImage,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(catImage.width, catImage.height),
        dstOffset = IntOffset(catOffset.x.toInt(), catOffset.y.toInt()),
        dstSize = IntSize(catSize.width.toInt(), catSize.height.toInt()),
    )

    drawPawPrints(
        start = Offset(safeEdge * 1.5f, meadowTop + shortSide * 0.19f),
        step = shortSide * 0.105f,
        size = shortSide * 0.017f,
        color = Color(0xFF1D4C2C).copy(alpha = 0.26f),
    )

    val blueTextSize = shortSide * if (isPortrait) 0.041f else 0.052f
    val grayTextSize = shortSide * if (isPortrait) 0.043f else 0.048f
    val bluePaint = textPaint(
        color = mode.text,
        textSize = blueTextSize,
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD),
    )
    val grayPaint = textPaint(
        color = mode.accent,
        textSize = grayTextSize,
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC),
    )

    val blueTextOffset = if (isPortrait) {
        Offset(safeEdge, meadowTop + shortSide * 0.085f)
    } else {
        Offset(safeEdge * 1.35f, meadowTop + shortSide * 0.12f)
    }

    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawText(
            "Лужайка только для котов",
            blueTextOffset.x,
            blueTextOffset.y,
            bluePaint,
        )
    }

    val rayPivot = if (isPortrait) {
        Offset(sunCenter.x - sunRadius * 0.25f, sunCenter.y + sunRadius * 0.55f)
    } else {
        Offset(sunCenter.x - sunRadius * 0.35f, sunCenter.y + sunRadius * 0.65f)
    }
    val rayTextOffset = if (isPortrait) {
        Offset(canvasWidth - safeEdge - shortSide * 0.43f, sunCenter.y + sunRadius * 1.35f)
    } else {
        Offset(canvasWidth - safeEdge - shortSide * 0.39f, sunCenter.y + sunRadius * 1.55f)
    }

    rotate(degrees = -15f, pivot = rayPivot) {
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawText(
                if (mode == SceneMode.Night) "Лунный луч!" else "Лучик солнца!",
                rayTextOffset.x,
                rayTextOffset.y,
                grayPaint,
            )
        }
    }
}

@Composable
private fun SceneModeSelector(
    selectedMode: SceneMode,
    onModeSelected: (SceneMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SceneMode.entries.forEach { mode ->
                val selected = selectedMode == mode
                Text(
                    text = mode.title,
                    modifier = Modifier
                        .background(
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(6.dp),
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(6.dp),
                        )
                        .clickable(
                            role = Role.RadioButton,
                            onClick = { onModeSelected(mode) },
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private fun DrawScope.drawSunWithRays(
    center: Offset,
    radius: Float,
    color: Color,
    rayColor: Color,
) {
    repeat(14) { index ->
        val angle = (index * 360f / 14f) * Math.PI / 180f
        val start = Offset(
            x = center.x + cos(angle).toFloat() * radius * 1.22f,
            y = center.y + sin(angle).toFloat() * radius * 1.22f,
        )
        val end = Offset(
            x = center.x + cos(angle).toFloat() * radius * 1.72f,
            y = center.y + sin(angle).toFloat() * radius * 1.72f,
        )
        drawLine(
            color = rayColor,
            start = start,
            end = end,
            strokeWidth = radius * 0.08f,
            cap = StrokeCap.Round,
        )
    }

    drawCircle(
        color = color.copy(alpha = 0.25f),
        radius = radius * 1.32f,
        center = center,
    )
    drawCircle(
        color = color,
        radius = radius,
        center = center,
    )
}

private fun DrawScope.drawClouds(
    shortSide: Float,
    isPortrait: Boolean,
) {
    val cloudColor = Color.White.copy(alpha = 0.82f)
    val cloudY = shortSide * if (isPortrait) 0.32f else 0.24f
    val cloudX = shortSide * if (isPortrait) 0.26f else 0.42f

    drawCloud(
        origin = Offset(cloudX, cloudY),
        size = shortSide * 0.13f,
        color = cloudColor,
    )
    drawCloud(
        origin = Offset(shortSide * 0.09f, shortSide * 0.16f),
        size = shortSide * 0.09f,
        color = cloudColor.copy(alpha = 0.66f),
    )
}

private fun DrawScope.drawCloud(
    origin: Offset,
    size: Float,
    color: Color,
) {
    drawCircle(color = color, radius = size * 0.45f, center = origin)
    drawCircle(color = color, radius = size * 0.55f, center = origin + Offset(size * 0.42f, -size * 0.14f))
    drawCircle(color = color, radius = size * 0.38f, center = origin + Offset(size * 0.9f, size * 0.08f))
    drawRoundRect(
        color = color,
        topLeft = origin + Offset(-size * 0.24f, size * 0.04f),
        size = Size(size * 1.45f, size * 0.42f),
    )
}

private fun DrawScope.drawStars(shortSide: Float) {
    val stars = listOf(
        Offset(shortSide * 0.16f, shortSide * 0.16f),
        Offset(shortSide * 0.34f, shortSide * 0.27f),
        Offset(shortSide * 0.54f, shortSide * 0.13f),
        Offset(shortSide * 0.74f, shortSide * 0.32f),
        Offset(shortSide * 0.88f, shortSide * 0.18f),
    )

    stars.forEachIndexed { index, center ->
        drawCircle(
            color = Color.White.copy(alpha = if (index % 2 == 0) 0.86f else 0.58f),
            radius = shortSide * if (index % 2 == 0) 0.006f else 0.0045f,
            center = center,
        )
    }
}

private fun DrawScope.drawMeadow(
    top: Float,
    width: Float,
    height: Float,
    color: Color,
) {
    val hill = Path().apply {
        moveTo(0f, top)
        quadraticTo(width * 0.35f, top - height * 0.07f, width, top + height * 0.02f)
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }

    drawPath(
        path = hill,
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.95f), color.copy(alpha = 1f), Color(0xFF237234)),
            startY = top,
            endY = height,
        ),
    )
}

private fun DrawScope.drawFlowers(
    meadowTop: Float,
    shortSide: Float,
    isPortrait: Boolean,
) {
    val flowerCount = if (isPortrait) 8 else 13
    repeat(flowerCount) { index ->
        val x = shortSide * (0.12f + index * 0.095f)
        val y = meadowTop + shortSide * (0.18f + (index % 3) * 0.055f)
        val stem = shortSide * 0.035f
        val petal = shortSide * 0.008f

        drawLine(
            color = Color(0xFF1F6D35),
            start = Offset(x, y),
            end = Offset(x, y - stem),
            strokeWidth = shortSide * 0.004f,
            cap = StrokeCap.Round,
        )
        drawCircle(Color(0xFFFFF176), radius = petal * 0.9f, center = Offset(x, y - stem))
        drawCircle(Color(0xFFE91E63), radius = petal, center = Offset(x - petal, y - stem))
        drawCircle(Color(0xFFE91E63), radius = petal, center = Offset(x + petal, y - stem))
        drawCircle(Color(0xFFFF8A65), radius = petal, center = Offset(x, y - stem - petal))
    }
}

private fun DrawScope.drawPawPrints(
    start: Offset,
    step: Float,
    size: Float,
    color: Color,
) {
    repeat(4) { index ->
        val center = start + Offset(step * index, if (index % 2 == 0) 0f else size * 3f)
        drawCircle(color = color, radius = size * 1.3f, center = center)
        drawCircle(color = color, radius = size * 0.65f, center = center + Offset(-size * 1.5f, -size * 1.4f))
        drawCircle(color = color, radius = size * 0.65f, center = center + Offset(0f, -size * 1.8f))
        drawCircle(color = color, radius = size * 0.65f, center = center + Offset(size * 1.5f, -size * 1.4f))
    }
}

private fun textPaint(
    color: Color,
    textSize: Float,
    typeface: Typeface,
): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    this.color = color.toArgb()
    this.textSize = textSize
    this.typeface = typeface
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun PaintScreenPortraitPreview() {
    Pr25Theme {
        PaintScreen()
    }
}

@Preview(showBackground = true, widthDp = 720, heightDp = 360)
@Composable
private fun PaintScreenLandscapePreview() {
    Pr25Theme {
        PaintScreen()
    }
}
