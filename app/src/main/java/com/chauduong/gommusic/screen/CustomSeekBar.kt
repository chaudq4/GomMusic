package com.chauduong.gommusic.screen

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chauduong.gommusic.MainActivity.Companion.LocalColorThemeConfig

@Composable
fun CustomSeekbar(
    value: Float,
    onValueChange: (Float) -> Unit = {},
    onValueChangeFinished: () -> Unit = {},
    colorBackground: Color = LocalColorThemeConfig.current.colorBackground,
    colorTrack: Color = LocalColorThemeConfig.current.primaryColor,
    colorThumb: Color = LocalColorThemeConfig.current.primaryColor,
    modifier: Modifier
) {
    var isDragging by remember { mutableStateOf(false) }

    val glowAlpha by animateFloatAsState(
        targetValue = if (isDragging) 0.6f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "glowAlpha"
    )
    val glowRadius by animateFloatAsState(
        targetValue = if (isDragging) 16f else 0f, animationSpec = tween(250), label = "glowRadius"
    )
    val blurMask = if (glowRadius > 0f) BlurMaskFilter(
        glowRadius, BlurMaskFilter.Blur.NORMAL
    ) else null

    Box(modifier = modifier) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = {}) { offset ->
                    val newValue = (offset.x / size.width).coerceIn(0f, 1f)
                    onValueChange(newValue)
                    onValueChangeFinished()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = {
                    isDragging = true
                }, onDragEnd = {
                    isDragging = false
                    onValueChangeFinished()
                }) { change, _ ->
                    val newValue = (change.position.x / size.width).coerceIn(0f, 1f)
                    onValueChange(newValue)
                    change.consume()
                }
            }) {
            val padding = this.size.height / 4

            val seekWidth = padding + (this.size.width - 2 * padding) * value

            // draw background
            drawRoundRect(
                color = colorBackground,
                topLeft = Offset(padding, padding),
                size = Size(this.size.width - 2 * padding, this.size.height / 2),
                cornerRadius = CornerRadius(this.size.height / 2)
            )
            drawRoundRect(
                color = colorTrack,
                topLeft = Offset(padding, padding),
                size = Size(seekWidth, this.size.height / 2),
                cornerRadius = CornerRadius(this.size.height / 2)
            )

            val thumbX = (size.width - size.height) * value + 2 * padding
            val thumbCenter = Offset(thumbX, size.height / 2)

            if (glowAlpha > 0f && blurMask != null) {
                drawIntoCanvas { canvas ->
                    val paint = Paint().asFrameworkPaint().apply {
                        color = colorThumb.copy(alpha = glowAlpha).toArgb()
                        maskFilter = blurMask

                    }
                    canvas.nativeCanvas.drawCircle(
                        thumbCenter.x, thumbCenter.y, size.height / 2.5f + glowRadius, paint
                    )
                }
            }


            drawCircle(
                color = colorThumb,
                radius = this.size.height / 2f,
                center = Offset(thumbX, this.size.height / 2)
            )


        }
    }
}

@Preview
@Composable
fun CustomSeekbarPreview() {
    CustomSeekbar(
        value = 0.7f,
        colorTrack = Color.Blue,
        colorBackground = Color.Gray,
        colorThumb = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    )
}