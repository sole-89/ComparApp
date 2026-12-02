package com.comparapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.comparapp.ui.theme.PriceWinner

/**
 * Superposición gráfica que enmarca el área de lectura para códigos de barras.
 * Proporciona un visor recortado transparente, esquinas de guía y una línea láser animada.
 */
@Composable
fun ScannerOverlay(
    modifier: Modifier = Modifier
) {
    // Animación de la línea láser de escaneo
    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_progress"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Lienzo que recorta el área transparente y dibuja esquinas y láser
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(alpha = 0.99f) // Necesario para BlendMode.Clear en hardware acceleration
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Dimensiones del recuadro de escaneo (óptimo para códigos de barras horizontales)
            val boxWidth = canvasWidth * 0.82f
            val boxHeight = boxWidth * 0.58f
            val boxLeft = (canvasWidth - boxWidth) / 2f
            val boxTop = (canvasHeight - boxHeight) / 2f

            // 1. Fondo oscuro semitransparente sobre toda la pantalla
            drawRect(
                color = Color.Black.copy(alpha = 0.62f),
                size = size
            )

            // 2. Recorte transparente del visor
            val cutoutPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(
                            offset = Offset(boxLeft, boxTop),
                            size = Size(boxWidth, boxHeight)
                        ),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                )
            }
            drawPath(
                path = cutoutPath,
                color = Color.Transparent,
                blendMode = BlendMode.Clear
            )

            // 3. Esquinas estilizadas en verde Ahorro
            val cornerLength = 28.dp.toPx()
            val strokeWidth = 4.dp.toPx()
            val cornerColor = PriceWinner

            // Esquina Superior Izquierda
            drawLine(cornerColor, Offset(boxLeft, boxTop), Offset(boxLeft + cornerLength, boxTop), strokeWidth, StrokeCap.Round)
            drawLine(cornerColor, Offset(boxLeft, boxTop), Offset(boxLeft, boxTop + cornerLength), strokeWidth, StrokeCap.Round)

            // Esquina Superior Derecha
            val right = boxLeft + boxWidth
            drawLine(cornerColor, Offset(right, boxTop), Offset(right - cornerLength, boxTop), strokeWidth, StrokeCap.Round)
            drawLine(cornerColor, Offset(right, boxTop), Offset(right, boxTop + cornerLength), strokeWidth, StrokeCap.Round)

            // Esquina Inferior Izquierda
            val bottom = boxTop + boxHeight
            drawLine(cornerColor, Offset(boxLeft, bottom), Offset(boxLeft + cornerLength, bottom), strokeWidth, StrokeCap.Round)
            drawLine(cornerColor, Offset(boxLeft, bottom), Offset(boxLeft, bottom - cornerLength), strokeWidth, StrokeCap.Round)

            // Esquina Inferior Derecha
            drawLine(cornerColor, Offset(right, bottom), Offset(right - cornerLength, bottom), strokeWidth, StrokeCap.Round)
            drawLine(cornerColor, Offset(right, bottom), Offset(right, bottom - cornerLength), strokeWidth, StrokeCap.Round)

            // 4. Línea láser animada de lectura
            val laserY = boxTop + (boxHeight * laserProgress)
            drawLine(
                color = PriceWinner.copy(alpha = 0.85f),
                start = Offset(boxLeft + 12.dp.toPx(), laserY),
                end = Offset(right - 12.dp.toPx(), laserY),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Guías de texto sobre el visor
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Instrucción superior
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Text(
                    text = "Apunta al código de barras del producto",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Etiquetas de formatos soportados en la parte inferior
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 30.dp)
            ) {
                Text(
                    text = "Formatos soportados (HU01 / RF01):",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("EAN-13", "EAN-8", "UPC-A").forEach { formato ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PriceWinner.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = formato,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
