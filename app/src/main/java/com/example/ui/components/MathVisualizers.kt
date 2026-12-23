package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.VisualizerKind
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyTertiary
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.StatusReviewAmber
import com.example.ui.theme.SurfaceVariantLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ChapterInteractiveVisualizer(
    kind: VisualizerKind,
    modifier: Modifier = Modifier
) {
    when (kind) {
        VisualizerKind.NUMBER_LINE -> IntegerNumberLineVisualizer(modifier)
        VisualizerKind.SYMMETRY_BOARD -> SymmetryBoardVisualizer(modifier)
        VisualizerKind.FRACTION_BAR -> FractionBarVisualizer(modifier)
        VisualizerKind.ANGLE_PROTRACTOR -> AngleProtractorVisualizer(modifier)
        VisualizerKind.NONE -> Unit
    }
}

/**
 * Chapter III Interactive Integer Number Line (step forward/backward with live equation)
 */
@Composable
fun IntegerNumberLineVisualizer(modifier: Modifier = Modifier) {
    var startNum by remember { mutableIntStateOf(-3) }
    var delta by remember { mutableIntStateOf(5) }
    val result = (startNum + delta).coerceIn(-10, 10)

    EditorialCard(
        modifier = modifier.testTag("visualizer_number_line"),
        containerColor = SurfaceVariantLight
    ) {
        Text(
            text = "Trục số nguyên tương tác (Tiến phải + / Lùi trái −)",
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        val expr = buildString {
            append(if (startNum < 0) "(${startNum})" else "$startNum")
            append(" + ")
            append(if (delta < 0) "(${delta})" else "$delta")
            append(" = $result")
        }
        Surface(
            color = EmeraldContainer,
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = expr,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val padX = 24f
            val axisY = size.height * 0.68f
            val span = size.width - padX * 2f
            fun xOf(n: Int): Float = padX + ((n + 10) / 20f) * span

            // Axis line
            drawLine(InkPrimary, Offset(padX - 10f, axisY), Offset(size.width - padX + 10f, axisY), 3f)
            // Ticks -10..10
            for (n in -10..10) {
                val x = xOf(n)
                val tickH = if (n == 0) 14f else if (n % 5 == 0) 10f else 6f
                drawLine(
                    color = if (n == 0) EmeraldPrimary else InkSecondary,
                    start = Offset(x, axisY - tickH),
                    end = Offset(x, axisY + tickH),
                    strokeWidth = if (n == 0) 3.5f else 2f
                )
            }
            // Jump arc from startNum to result
            val sx = xOf(startNum)
            val ex = xOf(result)
            val arcColor = if (delta >= 0) EmeraldPrimary else StatusGapRed
            val path = Path().apply {
                moveTo(sx, axisY - 8f)
                quadraticTo((sx + ex) / 2f, axisY - 64f, ex, axisY - 12f)
            }
            drawPath(path, color = arcColor, style = Stroke(width = 4f))
            // Start & End markers
            drawCircle(SkyTertiary, radius = 8f, center = Offset(sx, axisY))
            drawCircle(arcColor, radius = 10f, center = Offset(ex, axisY))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("−10", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            Text("−5", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            Text("0", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            Text("+5", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            Text("+10", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        }
        Spacer(Modifier.height(10.dp))
        Text("Số xuất phát a = $startNum", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
        Slider(
            value = startNum.toFloat(),
            onValueChange = { startNum = it.roundToInt() },
            valueRange = -8f..8f,
            steps = 15,
            colors = SliderDefaults.colors(thumbColor = SkyTertiary, activeTrackColor = SkyTertiary)
        )
        Text(
            text = if (delta >= 0) "Bước tiến b = +$delta (sang phải)" else "Bước lùi b = $delta (sang trái)",
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary
        )
        Slider(
            value = delta.toFloat(),
            onValueChange = { delta = it.roundToInt() },
            valueRange = -7f..7f,
            steps = 13,
            colors = SliderDefaults.colors(thumbColor = EmeraldPrimary, activeTrackColor = EmeraldPrimary)
        )
    }
}

private enum class PlaneShapeOption(
    val label: String,
    val axesCount: Int,
    val hasCenter: Boolean,
    val note: String
) {
    SQUARE("Hình vuông", 4, true, "4 trục đối xứng · 1 tâm đối xứng"),
    RECTANGLE("Hình chữ nhật", 2, true, "2 trục đối xứng (KHÔNG phải đường chéo) · 1 tâm"),
    EQ_TRIANGLE("Tam giác đều", 3, false, "3 trục đối xứng · KHÔNG có tâm đối xứng"),
    RHOMBUS("Hình thoi", 2, true, "2 trục (hai đường chéo) · 1 tâm đối xứng"),
    PARALLELOGRAM("Hình bình hành", 0, true, "0 trục đối xứng · 1 tâm đối xứng"),
    ISO_TRAPEZOID("Hình thang cân", 1, false, "1 trục đối xứng · KHÔNG có tâm đối xứng"),
    HEXAGON("Lục giác đều", 6, true, "6 trục đối xứng · 1 tâm đối xứng")
}

/**
 * Chapters IV & V Interactive Plane Geometry & Symmetry Board
 */
@Composable
fun SymmetryBoardVisualizer(modifier: Modifier = Modifier) {
    var selectedShape by remember { mutableStateOf(PlaneShapeOption.SQUARE) }
    var showAxes by remember { mutableStateOf(true) }
    var showCenter by remember { mutableStateOf(true) }

    EditorialCard(
        modifier = modifier.testTag("visualizer_symmetry_board"),
        containerColor = SurfaceVariantLight
    ) {
        Text(
            text = "Bảng hình phẳng tương tác — Bật/tắt Trục & Tâm đối xứng",
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlaneShapeOption.entries.forEach { shape ->
                FilterChip(
                    selected = selectedShape == shape,
                    onClick = { selectedShape = shape },
                    label = { Text(shape.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldContainer,
                        selectedLabelColor = EmeraldPrimary
                    )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Trục đối xứng", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                Switch(
                    checked = showAxes,
                    onCheckedChange = { showAxes = it },
                    modifier = Modifier.padding(start = 6.dp),
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tâm đối xứng", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                Switch(
                    checked = showCenter,
                    onCheckedChange = { showCenter = it },
                    modifier = Modifier.padding(start = 6.dp),
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StatusReviewAmber)
                )
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(size.width, size.height) * 0.36f
            val fillCol = Color(0xFFDCFCE7)
            val strokeCol = InkPrimary
            val axisDash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))

            val shapePath = Path()
            when (selectedShape) {
                PlaneShapeOption.SQUARE -> {
                    shapePath.moveTo(cx - r, cy - r)
                    shapePath.lineTo(cx + r, cy - r)
                    shapePath.lineTo(cx + r, cy + r)
                    shapePath.lineTo(cx - r, cy + r)
                    shapePath.close()
                }
                PlaneShapeOption.RECTANGLE -> {
                    val rw = r * 1.45f
                    val rh = r * 0.85f
                    shapePath.moveTo(cx - rw, cy - rh)
                    shapePath.lineTo(cx + rw, cy - rh)
                    shapePath.lineTo(cx + rw, cy + rh)
                    shapePath.lineTo(cx - rw, cy + rh)
                    shapePath.close()
                }
                PlaneShapeOption.EQ_TRIANGLE -> {
                    val triR = r * 1.15f
                    for (i in 0 until 3) {
                        val angle = -PI / 2.0 + i * (2.0 * PI / 3.0)
                        val px = cx + (triR * cos(angle)).toFloat()
                        val py = cy + 12f + (triR * sin(angle)).toFloat()
                        if (i == 0) shapePath.moveTo(px, py) else shapePath.lineTo(px, py)
                    }
                    shapePath.close()
                }
                PlaneShapeOption.RHOMBUS -> {
                    val rw = r * 1.35f
                    val rh = r * 0.95f
                    shapePath.moveTo(cx, cy - rh)
                    shapePath.lineTo(cx + rw, cy)
                    shapePath.lineTo(cx, cy + rh)
                    shapePath.lineTo(cx - rw, cy)
                    shapePath.close()
                }
                PlaneShapeOption.PARALLELOGRAM -> {
                    val rw = r * 1.2f
                    val rh = r * 0.78f
                    val skew = r * 0.45f
                    shapePath.moveTo(cx - rw + skew, cy - rh)
                    shapePath.lineTo(cx + rw + skew, cy - rh)
                    shapePath.lineTo(cx + rw - skew, cy + rh)
                    shapePath.lineTo(cx - rw - skew, cy + rh)
                    shapePath.close()
                }
                PlaneShapeOption.ISO_TRAPEZOID -> {
                    val topW = r * 0.8f
                    val botW = r * 1.45f
                    val rh = r * 0.8f
                    shapePath.moveTo(cx - topW, cy - rh)
                    shapePath.lineTo(cx + topW, cy - rh)
                    shapePath.lineTo(cx + botW, cy + rh)
                    shapePath.lineTo(cx - botW, cy + rh)
                    shapePath.close()
                }
                PlaneShapeOption.HEXAGON -> {
                    val hexR = r * 1.05f
                    for (i in 0 until 6) {
                        val angle = i * (PI / 3.0)
                        val px = cx + (hexR * cos(angle)).toFloat()
                        val py = cy + (hexR * sin(angle)).toFloat()
                        if (i == 0) shapePath.moveTo(px, py) else shapePath.lineTo(px, py)
                    }
                    shapePath.close()
                }
            }
            drawPath(shapePath, color = fillCol)
            drawPath(shapePath, color = strokeCol, style = Stroke(width = 3f))

            // Draw axes of symmetry if toggled
            if (showAxes && selectedShape.axesCount > 0) {
                val axisLen = r * 1.55f
                val anglesDeg = when (selectedShape) {
                    PlaneShapeOption.SQUARE -> listOf(0f, 45f, 90f, 135f)
                    PlaneShapeOption.RECTANGLE -> listOf(0f, 90f)
                    PlaneShapeOption.EQ_TRIANGLE -> listOf(90f, 30f, 150f)
                    PlaneShapeOption.RHOMBUS -> listOf(0f, 90f)
                    PlaneShapeOption.ISO_TRAPEZOID -> listOf(90f)
                    PlaneShapeOption.HEXAGON -> listOf(0f, 30f, 60f, 90f, 120f, 150f)
                    PlaneShapeOption.PARALLELOGRAM -> emptyList()
                }
                val centerY = if (selectedShape == PlaneShapeOption.EQ_TRIANGLE) cy + 12f else cy
                anglesDeg.forEach { deg ->
                    val rad = deg * PI / 180.0
                    val dx = (axisLen * cos(rad)).toFloat()
                    val dy = (axisLen * sin(rad)).toFloat()
                    drawLine(
                        color = EmeraldPrimary,
                        start = Offset(cx - dx, centerY - dy),
                        end = Offset(cx + dx, centerY + dy),
                        strokeWidth = 3f,
                        pathEffect = axisDash
                    )
                }
            }

            // Draw center of symmetry if applicable and toggled
            if (showCenter && selectedShape.hasCenter) {
                drawCircle(color = StatusReviewAmber, radius = 9f, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = 4f, center = Offset(cx, cy))
            }
        }
        Spacer(Modifier.height(6.dp))
        Surface(
            color = EmeraldContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
        ) {
            Text(
                text = selectedShape.note,
                style = MaterialTheme.typography.bodySmall,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

/**
 * Chapters VI & VII Interactive Fraction & Percentage Bar Visualizer
 */
@Composable
fun FractionBarVisualizer(modifier: Modifier = Modifier) {
    var denominator by remember { mutableIntStateOf(5) }
    var numerator by remember { mutableIntStateOf(3) }
    val safeNum = numerator.coerceIn(0, denominator)
    val decimalVal = safeNum.toDouble() / denominator.toDouble()
    val percentVal = (decimalVal * 100.0).roundToInt()

    EditorialCard(
        modifier = modifier.testTag("visualizer_fraction_bar"),
        containerColor = SurfaceVariantLight
    ) {
        Text(
            text = "Thanh trực quan Phân số ↔ Số thập phân ↔ Phần trăm",
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Surface(color = EmeraldContainer, shape = RoundedCornerShape(10.dp)) {
            Text(
                text = "$safeNum/$denominator  =  ${String.format(java.util.Locale("vi", "VN"), "%.2f", decimalVal)}  =  $percentVal%",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            val partW = size.width / denominator.toFloat()
            for (i in 0 until denominator) {
                val filled = i < safeNum
                drawRect(
                    color = if (filled) MintSecondary else Color.White,
                    topLeft = Offset(i * partW + 2f, 4f),
                    size = Size(partW - 4f, size.height - 8f)
                )
                drawRect(
                    color = InkPrimary,
                    topLeft = Offset(i * partW + 2f, 4f),
                    size = Size(partW - 4f, size.height - 8f),
                    style = Stroke(2f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Tử số (số phần tô màu): $safeNum", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
        Slider(
            value = safeNum.toFloat(),
            onValueChange = { numerator = it.roundToInt() },
            valueRange = 0f..denominator.toFloat(),
            steps = (denominator - 1).coerceAtLeast(0),
            colors = SliderDefaults.colors(thumbColor = EmeraldPrimary, activeTrackColor = EmeraldPrimary)
        )
        Text("Mẫu số (tổng số phần bằng nhau): $denominator", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
        Slider(
            value = denominator.toFloat(),
            onValueChange = {
                denominator = it.roundToInt().coerceIn(2, 10)
                if (numerator > denominator) numerator = denominator
            },
            valueRange = 2f..10f,
            steps = 7,
            colors = SliderDefaults.colors(thumbColor = SkyTertiary, activeTrackColor = SkyTertiary)
        )
    }
}

/**
 * Chapter VIII Interactive Angle & Protractor Visualizer
 */
@Composable
fun AngleProtractorVisualizer(modifier: Modifier = Modifier) {
    var angleDeg by remember { mutableFloatStateOf(60f) }
    val deg = angleDeg.roundToInt()
    val angleKind = when {
        deg == 0 -> "Góc không (0°)"
        deg < 90 -> "Góc nhọn (0° < α < 90°)"
        deg == 90 -> "Góc vuông (90°)"
        deg < 180 -> "Góc tù (90° < α < 180°)"
        else -> "Góc bẹt (180°)"
    }

    EditorialCard(
        modifier = modifier.testTag("visualizer_angle_protractor"),
        containerColor = SurfaceVariantLight
    ) {
        Text(
            text = "Thước đo góc tương tác (Nhọn / Vuông / Tù / Bẹt)",
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Surface(color = EmeraldContainer, shape = RoundedCornerShape(10.dp)) {
            Text(
                text = "∠xOy = $deg°  —  $angleKind",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val cx = size.width / 2f
            val baseY = size.height - 20f
            val r = minOf(size.width * 0.42f, size.height - 32f)

            // Semicircle protractor arc
            drawArc(
                color = Color.White,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r, baseY - r),
                size = Size(r * 2f, r * 2f)
            )
            // Filled angle wedge
            drawArc(
                color = EmeraldContainer,
                startAngle = 0f,
                sweepAngle = -angleDeg,
                useCenter = true,
                topLeft = Offset(cx - r * 0.72f, baseY - r * 0.72f),
                size = Size(r * 1.44f, r * 1.44f)
            )
            drawArc(
                color = BorderHairline,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r, baseY - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(2f)
            )
            // Base ray Ox
            drawLine(InkPrimary, Offset(cx, baseY), Offset(cx + r, baseY), strokeWidth = 4f)
            // Rotating ray Oy
            val rad = angleDeg * PI / 180.0
            val endX = cx + (r * cos(rad)).toFloat()
            val endY = baseY - (r * sin(rad)).toFloat()
            drawLine(EmeraldPrimary, Offset(cx, baseY), Offset(endX, endY), strokeWidth = 4.5f)
            drawCircle(EmeraldPrimary, radius = 7f, center = Offset(cx, baseY))
        }
        Slider(
            value = angleDeg,
            onValueChange = { angleDeg = (it / 5f).roundToInt() * 5f },
            valueRange = 5f..180f,
            colors = SliderDefaults.colors(thumbColor = EmeraldPrimary, activeTrackColor = EmeraldPrimary)
        )
    }
}
