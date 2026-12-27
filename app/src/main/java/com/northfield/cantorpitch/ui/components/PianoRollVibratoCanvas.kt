package com.northfield.cantorpitch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.model.PitchFrame
import com.northfield.cantorpitch.domain.model.VibratoMetrics
import com.northfield.cantorpitch.ui.theme.CanvasStageBrass
import com.northfield.cantorpitch.ui.theme.CanvasStageCobalt
import com.northfield.cantorpitch.ui.theme.CanvasStageCrimson
import com.northfield.cantorpitch.ui.theme.TabularCaptionStyle
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PianoRollVibratoCanvas(
    targetMidi: Int,
    toleranceCents: Int,
    contourHistory: List<PitchFrame>,
    vibrato: VibratoMetrics,
    modifier: Modifier = Modifier,
) {
    val canvasDescription = stringResource(R.string.stage_canvas_description)
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainer
    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val gridLineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    val laneLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val targetLabelColor = MaterialTheme.colorScheme.tertiary
    val leftPadPx = with(LocalDensity.current) { 52.dp.toPx() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceBg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = canvasDescription },
            ) {
                val rollHeight = size.height * 0.68f
                val vibratoTop = rollHeight + 12f
                val vibratoHeight = size.height - vibratoTop
                val leftPad = leftPadPx
                val plotWidth = (size.width - leftPad - 8f).coerceAtLeast(1f)

                val minLaneMidi = targetMidi - 2
                val maxLaneMidi = targetMidi + 2
                val totalSemitones = 4f
                val pxPerSemitone = rollHeight / totalSemitones

                // Semitone lanes
                for (lane in minLaneMidi..maxLaneMidi) {
                    val y = rollHeight - ((lane - minLaneMidi) * pxPerSemitone)
                    drawLine(
                        color = if (lane == targetMidi) CanvasStageBrass.copy(alpha = 0.45f) else gridLineColor,
                        start = Offset(leftPad, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (lane == targetMidi) 2.2f else 1f,
                    )
                }

                // Human-ear tolerance corridor around targetMidi
                val targetY = rollHeight - ((targetMidi - minLaneMidi) * pxPerSemitone)
                val bandHalfPx = (toleranceCents / 100f) * pxPerSemitone
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            CanvasStageCobalt.copy(alpha = 0.10f),
                            CanvasStageCobalt.copy(alpha = 0.24f),
                            CanvasStageCobalt.copy(alpha = 0.10f),
                        ),
                        startY = (targetY - bandHalfPx).coerceAtLeast(0f),
                        endY = (targetY + bandHalfPx).coerceAtMost(rollHeight),
                    ),
                    topLeft = Offset(leftPad, (targetY - bandHalfPx).coerceAtLeast(0f)),
                    size = Size(plotWidth, (bandHalfPx * 2f).coerceAtMost(rollHeight)),
                )

                // Smoothed scrolling pitch-contour ribbon
                if (contourHistory.size >= 2) {
                    val stepX = plotWidth / 109f
                    val startIdx = (110 - contourHistory.size).coerceAtLeast(0)
                    for (i in 1 until contourHistory.size) {
                        val prev = contourHistory[i - 1]
                        val curr = contourHistory[i]
                        val x1 = leftPad + (startIdx + i - 1) * stepX
                        val x2 = leftPad + (startIdx + i) * stepX
                        val prevSemis = (prev.midiNote + prev.smoothedCentsOffset / 100.0) - minLaneMidi
                        val currSemis = (curr.midiNote + curr.smoothedCentsOffset / 100.0) - minLaneMidi
                        val y1 = (rollHeight - prevSemis.toFloat() * pxPerSemitone).coerceIn(4f, rollHeight - 4f)
                        val y2 = (rollHeight - currSemis.toFloat() * pxPerSemitone).coerceIn(4f, rollHeight - 4f)
                        val segColor = if (curr.inTolerance) CanvasStageCobalt else CanvasStageCrimson
                        drawLine(
                            color = segColor,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                        )
                    }
                    val last = contourHistory.last()
                    val lastSemis = (last.midiNote + last.smoothedCentsOffset / 100.0) - minLaneMidi
                    val headY = (rollHeight - lastSemis.toFloat() * pxPerSemitone).coerceIn(6f, rollHeight - 6f)
                    val headColor = if (last.inTolerance) CanvasStageCobalt else CanvasStageCrimson
                    drawCircle(
                        color = headColor.copy(alpha = 0.28f),
                        radius = 15f,
                        center = Offset(size.width - 8f, headY),
                    )
                    drawCircle(
                        color = headColor,
                        radius = 7f,
                        center = Offset(size.width - 8f, headY),
                    )
                }

                // Divider before vibrato sinusoid strip
                drawLine(
                    color = gridLineColor,
                    start = Offset(0f, vibratoTop - 6f),
                    end = Offset(size.width, vibratoTop - 6f),
                    strokeWidth = 1.5f,
                )

                // Vibrato zero-baseline + envelope
                val vibMidY = vibratoTop + vibratoHeight * 0.52f
                drawLine(
                    color = CanvasStageBrass.copy(alpha = 0.5f),
                    start = Offset(leftPad, vibMidY),
                    end = Offset(size.width, vibMidY),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )

                val envPx = ((vibrato.extentCents.coerceIn(5.0, 65.0) / 70.0) * (vibratoHeight * 0.42)).toFloat()
                drawRect(
                    color = CanvasStageBrass.copy(alpha = 0.12f),
                    topLeft = Offset(leftPad, vibMidY - envPx),
                    size = Size(plotWidth, envPx * 2f),
                )

                val vibPath = Path()
                val cycles = if (vibrato.isActive) (vibrato.rateHz / 2.2).coerceIn(1.5, 4.5) else 0.5
                val amp = if (vibrato.isActive) envPx else 3f
                val samples = 64
                for (s in 0..samples) {
                    val frac = s / samples.toFloat()
                    val x = leftPad + frac * plotWidth
                    val y = vibMidY - amp * sin(2.0 * PI * cycles * frac).toFloat()
                    if (s == 0) vibPath.moveTo(x, y) else vibPath.lineTo(x, y)
                }
                drawPath(
                    path = vibPath,
                    color = if (vibrato.isActive) CanvasStageBrass else Color.Gray.copy(alpha = 0.45f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            // Left semitone lane note labels
            Column(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .height(146.dp),
            ) {
                for (offset in 2 downTo -2) {
                    val note = PitchMath.midiToNoteName(targetMidi + offset)
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = note,
                            style = TabularCaptionStyle,
                            color = if (offset == 0) targetLabelColor else laneLabelColor,
                        )
                    }
                }
            }
        }
    }
}
