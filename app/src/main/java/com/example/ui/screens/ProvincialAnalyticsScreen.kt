package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.ChapterWeightItem
import com.example.data.ClassicExamTrap
import com.example.data.ProvincialExamData
import com.example.data.YearlyTopicTrend
import com.example.model.ProvincialExamAnalysis
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.FriendlyErrorCard
import com.example.ui.components.MathText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyTertiary
import com.example.ui.theme.StatusGapBg
import com.example.ui.theme.StatusGapBorder
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.StatusMasteryBg
import com.example.ui.theme.StatusMasteryGreen
import com.example.ui.theme.StatusReviewAmber
import com.example.ui.theme.StatusReviewBg
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.SurfaceWhite
import com.example.viewmodel.Toan6ViewModel

@Composable
fun ProvincialAnalyticsScreen(
    viewModel: Toan6ViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aiAnalysis by viewModel.provincialAnalysis.collectAsStateWithLifecycle()
    val analysisLoading by viewModel.analysisLoading.collectAsStateWithLifecycle()
    val analysisError by viewModel.analysisError.collectAsStateWithLifecycle()

    var selectedProvince by remember { mutableStateOf(ProvincialExamData.provinces.first()) }
    var selectedPeriod by remember { mutableStateOf(ProvincialExamData.examPeriods.first()) }
    var selectedYear by remember { mutableStateOf(ProvincialExamData.schoolYears.first()) }

    // AI Exam Analyzer Inputs
    var inputProvinceOrSchool by remember { mutableStateOf("Sở GD&ĐT Hà Nội") }
    var inputExamText by remember { mutableStateOf("") }
    var selectedExamPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedExamPhotos = (selectedExamPhotos + uris).distinct().take(3)
        }
    }

    val chapterWeights = remember(selectedProvince, selectedPeriod) {
        ProvincialExamData.getChapterWeights(selectedProvince, selectedPeriod)
    }
    val yearlyTrends = remember(selectedProvince) {
        ProvincialExamData.getYearlyTrends(selectedProvince)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header & Filters
        item {
            EditorialCard {
                SectionHeader(
                    title = "Phân tích Đề thi Các tỉnh & Xu hướng",
                    subtitle = "Lọc theo Sở GD, kỳ thi và 5 năm học gần nhất (2022–2027)",
                    icon = Icons.Rounded.Analytics
                )
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Tỉnh / Thành phố",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProvincialExamData.provinces.forEach { province ->
                        FilterChip(
                            selected = selectedProvince == province,
                            onClick = { selectedProvince = province },
                            label = { Text(province) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = EmeraldPrimary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Kỳ thi",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProvincialExamData.examPeriods.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyContainer,
                                selectedLabelColor = SkyTertiary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Năm học tham chiếu",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProvincialExamData.schoolYears.forEach { year ->
                        FilterChip(
                            selected = selectedYear == year,
                            onClick = { selectedYear = year },
                            label = { Text(year) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusReviewBg,
                                selectedLabelColor = StatusReviewAmber
                            )
                        )
                    }
                }
            }
        }

        // 2. Chapter Point-Weight Bar Chart
        item {
            EditorialCard {
                SectionHeader(
                    title = "Tỉ trọng điểm (%) theo từng chương",
                    subtitle = "$selectedProvince · $selectedPeriod · $selectedYear",
                    icon = Icons.Rounded.Analytics
                )
                Spacer(Modifier.height(14.dp))
                ChapterWeightBarChart(weights = chapterWeights)
            }
        }

        // 3. 5-Year Topic Frequency Trend Chart
        item {
            EditorialCard {
                SectionHeader(
                    title = "Tần suất xuất hiện qua 5 năm học (2022–2027)",
                    subtitle = "Tỉ lệ (%) đề thi có mặt 5 dạng bài trụ cột tại $selectedProvince",
                    icon = Icons.Rounded.ShowChart
                )
                Spacer(Modifier.height(14.dp))
                YearlyTrendLineChart(trends = yearlyTrends)
            }
        }

        // 4. Old vs. New Competency Structure Comparison
        item {
            EditorialCard {
                SectionHeader(
                    title = "So sánh Cấu trúc Đề Cũ vs. Đánh giá Năng lực Mới",
                    subtitle = "Cập nhật theo định hướng đề thi mới 2025–2027",
                    icon = Icons.Rounded.CompareArrows
                )
                Spacer(Modifier.height(12.dp))
                ProvincialExamData.structureComparison.forEachIndexed { index, row ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = BorderHairline
                        )
                    }
                    Text(
                        text = row.criterion,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = SurfaceVariantLight,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderHairline)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Cấu trúc cũ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                MathText(
                                    text = row.oldFormat,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = EmeraldContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Đánh giá năng lực mới",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                MathText(
                                    text = row.newCompetencyFormat,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Classic Exam Traps Map
        item {
            SectionHeader(
                title = "Bản đồ \"Bẫy Mất Điểm Kinh Điển\"",
                subtitle = "Những lỗi học sinh lớp 6 hay mất 0,25–0,5 điểm nhất khi đi thi",
                icon = Icons.Rounded.WarningAmber
            )
        }
        items(ProvincialExamData.classicTraps, key = { "${it.chapterId}_${it.topicName}" }) { trap ->
            ClassicTrapCard(trap = trap)
        }

        // 6. AI Provincial / Past Exam Analyzer Tool
        item {
            EditorialCard(
                borderColor = EmeraldPrimary.copy(alpha = 0.45f)
            ) {
                SectionHeader(
                    title = "AI Phân Tích Đề Tỉnh / Đề Cũ",
                    subtitle = "Nhập tên Sở/trường, dán nội dung đề hoặc tải ảnh chụp đề thi thật để AI mổ xẻ ma trận",
                    icon = Icons.Rounded.AutoAwesome
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputProvinceOrSchool,
                    onValueChange = { inputProvinceOrSchool = it },
                    label = { Text("Tên tỉnh / quận / trường (VD: Sở Hà Nội, Phòng GD Quận 1)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analytics_province_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = inputExamText,
                    onValueChange = { inputExamText = it },
                    label = { Text("Dán nội dung đề thi cũ (không bắt buộc nếu có ảnh hoặc tên tỉnh)") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analytics_exam_text_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("analytics_pick_exam_photo_button"),
                        border = BorderStroke(1.dp, EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Chọn ảnh đề thi",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Tải ảnh đề (${selectedExamPhotos.size}/3)")
                    }
                }

                if (selectedExamPhotos.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        selectedExamPhotos.forEach { uri ->
                            Box(modifier = Modifier.size(88.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Ảnh đề thi đã chọn",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { selectedExamPhotos = selectedExamPhotos.filterNot { it == uri } },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = InkPrimary.copy(alpha = 0.75f),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Xóa ảnh đề",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        viewModel.analyzeProvincialExam(
                            context = context,
                            provinceOrSchool = inputProvinceOrSchool,
                            pastedText = inputExamText,
                            photoUris = selectedExamPhotos
                        )
                    },
                    enabled = !analysisLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("analytics_run_ai_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("AI Mổ Xẻ Ma Trận Đề", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (analysisLoading) {
            item {
                AiLoadingCard(message = "Gemini AI đang mổ xẻ ma trận mức độ NB/TH/VD/VDC và chỉ ra bẫy mất điểm...")
            }
        }

        if (!analysisError.isNullOrBlank()) {
            item {
                FriendlyErrorCard(
                    message = analysisError!!,
                    onRetry = {
                        viewModel.analyzeProvincialExam(
                            context = context,
                            provinceOrSchool = inputProvinceOrSchool,
                            pastedText = inputExamText,
                            photoUris = selectedExamPhotos
                        )
                    }
                )
            }
        }

        if (aiAnalysis != null) {
            item {
                ProvincialAnalysisResultCard(analysis = aiAnalysis!!)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChapterWeightBarChart(weights: List<ChapterWeightItem>) {
    val barColors = listOf(
        EmeraldPrimary,
        MintSecondary,
        SkyTertiary,
        StatusReviewAmber,
        Color(0xFF7C3AED)
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        weights.forEachIndexed { idx, item ->
            val color = barColors[idx % barColors.size]
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.chapterLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.percent}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (item.percent / 60f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = color,
                    trackColor = SurfaceVariantLight
                )
            }
        }
    }
}

@Composable
private fun YearlyTrendLineChart(trends: List<YearlyTopicTrend>) {
    val series = listOf(
        Triple("Tính hợp lý", EmeraldPrimary) { t: YearlyTopicTrend -> t.fastCalcPercent },
        Triple("Tìm x", SkyTertiary) { t: YearlyTopicTrend -> t.findXPercent },
        Triple("ƯCLN / BCNN", StatusReviewAmber) { t: YearlyTopicTrend -> t.gcdLcmWordPercent },
        Triple("Hình lát gạch", Color(0xFF7C3AED)) { t: YearlyTopicTrend -> t.walkwayGeometryPercent },
        Triple("Câu 9–10đ", StatusGapRed) { t: YearlyTopicTrend -> t.advanced910Percent }
    )

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val leftPad = 24f
            val rightPad = 20f
            val topPad = 14f
            val bottomPad = 18f
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Horizontal gridlines (60%, 80%, 100%)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = topPad + chartH * frac
                drawLine(
                    color = BorderHairline,
                    start = Offset(leftPad, y),
                    end = Offset(leftPad + chartW, y),
                    strokeWidth = 1.5f
                )
            }

            if (trends.size >= 2) {
                val stepX = chartW / (trends.size - 1)
                series.forEach { (_, color, selector) ->
                    val path = Path()
                    trends.forEachIndexed { idx, item ->
                        val pct = selector(item).coerceIn(55, 100)
                        val normY = 1f - ((pct - 55f) / 45f)
                        val px = leftPad + idx * stepX
                        val py = topPad + normY * chartH
                        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                    trends.forEachIndexed { idx, item ->
                        val pct = selector(item).coerceIn(55, 100)
                        val normY = 1f - ((pct - 55f) / 45f)
                        val px = leftPad + idx * stepX
                        val py = topPad + normY * chartH
                        drawCircle(color = SurfaceWhite, radius = 6.5f, center = Offset(px, py))
                        drawCircle(color = color, radius = 4.5f, center = Offset(px, py))
                    }
                }
            }
        }

        // X-axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            trends.forEach { item ->
                Text(
                    text = item.schoolYear,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = InkSecondary
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        // Legend pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            series.forEach { (label, color, selector) ->
                val latest = trends.lastOrNull()?.let(selector) ?: 0
                Surface(
                    color = SurfaceVariantLight,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(color, CircleShape)
                        )
                        Text(
                            text = "$label ($latest%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicTrapCard(trap: ClassicExamTrap) {
    EditorialCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusPill(
                label = "Chương ${trap.chapterId}",
                textColor = StatusReviewAmber,
                backgroundColor = StatusReviewBg
            )
            Text(
                text = trap.topicName,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(10.dp))
        Surface(
            color = StatusGapBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, StatusGapBorder)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Lỗi dễ dính bẫy:",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusGapRed,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                MathText(
                    text = trap.commonMistake,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            color = StatusMasteryBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Cách phòng tránh chắc điểm:",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusMasteryGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                MathText(
                    text = trap.preventionTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
            }
        }
    }
}

@Composable
private fun ProvincialAnalysisResultCard(analysis: ProvincialExamAnalysis) {
    EditorialCard(
        containerColor = SurfaceWhite,
        borderColor = EmeraldPrimary.copy(alpha = 0.5f)
    ) {
        StatusPill(
            label = "KẾT QUẢ PHÂN TÍCH AI",
            textColor = EmeraldPrimary,
            backgroundColor = EmeraldContainer
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = analysis.sourceLabel,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))
        Text(
            text = "Phân bổ mức độ tư duy",
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        val levelColors = listOf(EmeraldPrimary, SkyTertiary, StatusReviewAmber, StatusGapRed)
        analysis.levelBreakdown.forEachIndexed { idx, (label, pct) ->
            val barColor = levelColors[idx % levelColors.size]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    modifier = Modifier.width(108.dp)
                )
                LinearProgressIndicator(
                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = barColor,
                    trackColor = SurfaceVariantLight
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = barColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (analysis.matrixSummary.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Ma trận trọng tâm của đề",
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            analysis.matrixSummary.forEach { item ->
                MathText(
                    text = "• $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (analysis.priorityTopics.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Dạng bài cần luyện gấp",
                style = MaterialTheme.typography.titleSmall,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            analysis.priorityTopics.forEach { item ->
                MathText(
                    text = "✓ $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (analysis.trapsToAvoid.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Cảnh báo bẫy mất điểm",
                style = MaterialTheme.typography.titleSmall,
                color = StatusGapRed,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            analysis.trapsToAvoid.forEach { item ->
                MathText(
                    text = "⚠ $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (analysis.studyRecommendation.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                color = StatusMasteryBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Chiến lược ôn tập đề xuất",
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusMasteryGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    MathText(
                        text = analysis.studyRecommendation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}
