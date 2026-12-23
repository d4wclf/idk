package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.ProvincialExamData
import com.example.model.AppRole
import com.example.model.EssayGradeItem
import com.example.model.ExamEssayProblem
import com.example.model.ExamGradeReport
import com.example.model.MainTab
import com.example.model.MathExam
import com.example.service.ExamPdfExporter
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.FriendlyErrorCard
import com.example.ui.components.GeometryDiagramCard
import com.example.ui.components.MathText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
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
import com.example.viewmodel.ExamPhase
import com.example.viewmodel.ExamSessionState
import com.example.viewmodel.Toan6ViewModel
import com.example.viewmodel.formatScore

@Composable
fun ExamRoomScreen(
    viewModel: Toan6ViewModel,
    role: AppRole,
    isMentorAuthorized: Boolean,
    modifier: Modifier = Modifier
) {
    val session by viewModel.examSession.collectAsStateWithLifecycle()

    when (session.phase) {
        ExamPhase.LOBBY -> ExamLobbyView(viewModel = viewModel, modifier = modifier)
        ExamPhase.IN_PROGRESS -> ExamInProgressView(
            session = session,
            viewModel = viewModel,
            modifier = modifier
        )
        ExamPhase.GRADING -> ExamGradingLoadingView(modifier = modifier)
        ExamPhase.GRADED -> ExamGradedReportView(
            session = session,
            role = role,
            isMentorAuthorized = isMentorAuthorized,
            viewModel = viewModel,
            modifier = modifier
        )
    }
}

@Composable
private fun ExamLobbyView(
    viewModel: Toan6ViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val availableExams by viewModel.availableExams.collectAsStateWithLifecycle()
    val examAttempts by viewModel.examAttempts.collectAsStateWithLifecycle()
    val genLoading by viewModel.examGenLoading.collectAsStateWithLifecycle()
    val genError by viewModel.examGenError.collectAsStateWithLifecycle()

    var showGenerator by remember { mutableStateOf(false) }
    var genPeriod by remember { mutableStateOf("Cuối HKI") }
    var genProvince by remember { mutableStateOf("Hà Nội") }
    var genStructure by remember { mutableStateOf("3đ Trắc nghiệm + 7đ Tự luận") }
    var genDifficulty by remember { mutableStateOf("Chắc nền 7–8đ") }

    val structureOptions = listOf(
        "3đ Trắc nghiệm + 7đ Tự luận",
        "Đánh giá năng lực mới (TN + Đúng/Sai + Tự luận)"
    )
    val difficultyOptions = listOf("Chắc nền 7–8đ", "Phân loại 8,5–10đ")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // AI Exam Generator Card
        item {
            EditorialCard(
                borderColor = EmeraldPrimary.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showGenerator = !showGenerator },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "AI Sinh Đề Chuẩn Theo Phong Cách Tỉnh",
                        subtitle = "Tự động tạo đề mới bám sát SGK Kết nối tri thức kèm đáp án & biểu điểm",
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showGenerator = !showGenerator }) {
                        Icon(
                            imageVector = if (showGenerator) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (showGenerator) "Thu gọn" else "Mở rộng",
                            tint = InkSecondary
                        )
                    }
                }

                if (showGenerator) {
                    Spacer(Modifier.height(12.dp))
                    Text("Kỳ thi", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProvincialExamData.examPeriods.forEach { period ->
                            FilterChip(
                                selected = genPeriod == period,
                                onClick = { genPeriod = period },
                                label = { Text(period) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = EmeraldPrimary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Phong cách Sở GD", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProvincialExamData.provinces.drop(1).forEach { prov ->
                            FilterChip(
                                selected = genProvince == prov,
                                onClick = { genProvince = prov },
                                label = { Text(prov) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyContainer,
                                    selectedLabelColor = SkyTertiary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Cấu trúc đề", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        structureOptions.forEach { st ->
                            FilterChip(
                                selected = genStructure == st,
                                onClick = { genStructure = st },
                                label = { Text(st) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Mức độ phân hóa", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        difficultyOptions.forEach { diff ->
                            FilterChip(
                                selected = genDifficulty == diff,
                                onClick = { genDifficulty = diff },
                                label = { Text(diff) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.generateProvincialExam(
                                period = genPeriod,
                                province = genProvince,
                                structureStyle = genStructure,
                                difficulty = genDifficulty
                            )
                        },
                        enabled = !genLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_exam_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Tạo đề thi mới ngay", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (genLoading) {
            item {
                AiLoadingCard(message = "Gemini AI đang biên soạn đề thi chuẩn phong cách $genProvince ($genPeriod)...")
            }
        }

        if (!genError.isNullOrBlank()) {
            item {
                FriendlyErrorCard(
                    message = genError!!,
                    onRetry = {
                        viewModel.generateProvincialExam(genPeriod, genProvince, genStructure, genDifficulty)
                    }
                )
            }
        }

        // Exam Bank Header
        item {
            SectionHeader(
                title = "Ngân hàng Đề Thi Chuẩn (${availableExams.size} đề)",
                subtitle = "Chế độ thi thật 2 pha: Làm bài không gợi ý → Nộp bài AI chấm chi tiết từng 0,25đ",
                icon = Icons.Rounded.Assignment
            )
        }

        items(availableExams, key = { it.id }) { exam ->
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = exam.period,
                        textColor = EmeraldPrimary,
                        backgroundColor = EmeraldContainer
                    )
                    StatusPill(
                        label = "${exam.durationMinutes} phút",
                        textColor = SkyTertiary,
                        backgroundColor = SkyContainer
                    )
                    StatusPill(
                        label = exam.levelLabel,
                        textColor = StatusReviewAmber,
                        backgroundColor = StatusReviewBg
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = exam.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Phong cách: ${exam.provinceStyle} · ${exam.mcqQuestions.size} câu Trắc nghiệm + ${exam.essayProblems.size} bài Tự luận",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.startExam(exam) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("start_exam_${exam.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Vào phòng thi", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = {
                            val res = ExamPdfExporter.exportAndShareExamPdf(context, exam)
                            if (res.isFailure) {
                                Toast.makeText(
                                    context,
                                    "Không thể xuất PDF đề thi. Vui lòng thử lại.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_pdf_${exam.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderHairline)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Xuất PDF đề giấy",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("PDF Giấy", color = InkPrimary)
                    }
                }
            }
        }

        // Exam History from Cloud Firestore
        if (examAttempts.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = "Lịch sử làm đề đã đồng bộ (${examAttempts.size})",
                    subtitle = "Điểm số và nhận xét lưu tự động trên tài khoản Google",
                    icon = Icons.Rounded.History
                )
            }
            items(examAttempts.take(8), key = { it.id.ifBlank { "${it.examId}_${it.totalScore}" } }) { attempt ->
                val pct = if (attempt.maxScore > 0) (attempt.totalScore / attempt.maxScore) * 100.0 else 0.0
                val (scoreColor, scoreBg) = when {
                    pct >= 80.0 -> StatusMasteryGreen to StatusMasteryBg
                    pct >= 50.0 -> StatusReviewAmber to StatusReviewBg
                    else -> StatusGapRed to StatusGapBg
                }
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.examTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "TN: ${formatScore(attempt.mcqScore)}đ · TL: ${formatScore(attempt.essayScore)}đ",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Surface(
                            color = scoreBg,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${formatScore(attempt.totalScore)}/${formatScore(attempt.maxScore)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = scoreColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (attempt.feedbackSummary.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        MathText(
                            text = attempt.feedbackSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

/**
 * PHASE 1: STRICT REAL EXAM MODE
 * Zero hints, zero answers, zero rubrics, zero EXP gamification.
 */
@Composable
private fun ExamInProgressView(
    session: ExamSessionState,
    viewModel: Toan6ViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exam = session.activeExam ?: return

    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler { showExitConfirm = true }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addExamPhotos(uris)
        }
    }

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)
    val timerColor = when {
        session.remainingSeconds <= 180 -> StatusGapRed
        session.remainingSeconds <= 600 -> StatusReviewAmber
        else -> EmeraldPrimary
    }

    val totalItems = exam.mcqQuestions.size + exam.essayProblems.size
    val answeredEssayCount = exam.essayProblems.count { p ->
        !session.essayTypedAnswers[p.number].isNullOrBlank()
    }
    val completedCount = session.mcqSelections.size + answeredEssayCount
    val progressFrac = if (totalItems > 0) (completedCount.toFloat() / totalItems).coerceIn(0f, 1f) else 0f

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky Distraction-Free Exam Header
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline),
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Đồng hồ đếm ngược",
                            tint = timerColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = timerColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = { showExitConfirm = true }) {
                            Text("Thoát", color = InkSecondary)
                        }
                        Button(
                            onClick = { showSubmitConfirm = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("submit_exam_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nộp bài & Chấm", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = exam.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "TN ${session.mcqSelections.size}/${exam.mcqQuestions.size} · Ảnh ${session.uploadedPhotoUris.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = InkPrimary
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = EmeraldPrimary,
                    trackColor = SurfaceVariantLight
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!session.gradingError.isNullOrBlank()) {
                item {
                    FriendlyErrorCard(
                        message = session.gradingError,
                        onRetry = { viewModel.submitExamAndGrade(context) }
                    )
                }
            }

            // Part I: MCQ
            item {
                Text(
                    text = "PHẦN I. TRẮC NGHIỆM KHÁCH QUAN (${formatScore(exam.mcqQuestions.sumOf { it.points })} điểm)",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            val labels = listOf("A", "B", "C", "D")
            items(exam.mcqQuestions, key = { "mcq_${it.number}" }) { q ->
                val picked = session.mcqSelections[q.number]
                EditorialCard {
                    MathText(
                        text = "Câu ${q.number}. ${q.prompt}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    q.options.forEachIndexed { idx, opt ->
                        val isSelected = picked == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectExamMcq(q.number, idx) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) EmeraldContainer else SurfaceVariantLight,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) EmeraldPrimary else BorderHairline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${labels.getOrElse(idx) { "" }}.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) EmeraldPrimary else InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                MathText(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Part II: Essay Problems (strictly NO model solution or rubric shown!)
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "PHẦN II. TỰ LUẬN (${formatScore(exam.essayProblems.sumOf { it.maxPoints })} điểm)",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Em có thể gõ bài làm trực tiếp vào từng ô bên dưới HOẶC làm ra giấy rồi chụp ảnh tải lên ở cuối bài.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            items(exam.essayProblems, key = { "essay_${it.number}" }) { problem ->
                val typed = session.essayTypedAnswers[problem.number].orEmpty()
                EditorialCard {
                    Text(
                        text = problem.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    MathText(
                        text = problem.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                    if (problem.diagramCaption.isNotBlank() || problem.diagramType.name != "NONE") {
                        Spacer(Modifier.height(10.dp))
                        GeometryDiagramCard(
                            diagramType = problem.diagramType,
                            caption = problem.diagramCaption
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { viewModel.updateExamEssayText(problem.number, it) },
                        label = { Text("Gõ bài giải Bài ${problem.number} (hoặc để trống nếu chụp ảnh giấy)") },
                        minLines = 3,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Multi-Photo Handwritten Essay Upload Card
            item {
                EditorialCard(borderColor = SkyTertiary.copy(alpha = 0.45f)) {
                    SectionHeader(
                        title = "Chụp / Tải ảnh bài tự luận viết tay trên giấy",
                        subtitle = "Chọn tối đa 6 ảnh bài làm rõ nét để Gemini Vision AI đọc và chấm từng bước 0,25đ",
                        icon = Icons.Rounded.AddPhotoAlternate
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upload_handwritten_photos_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SkyTertiary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyTertiary)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Chọn ảnh bài viết tay (${session.uploadedPhotoUris.size}/6)")
                    }

                    if (session.uploadedPhotoUris.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            session.uploadedPhotoUris.forEach { uri ->
                                HandwrittenPhotoThumbnail(
                                    uri = uri,
                                    onRemove = { viewModel.removeExamPhoto(uri) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { showSubmitConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_exam_bottom_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Nộp bài & Chấm 1 thể", style = MaterialTheme.typography.titleSmall)
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showSubmitConfirm) {
        val unansweredMcq = exam.mcqQuestions.size - session.mcqSelections.size
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Xác nhận nộp bài thi?",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "• Trắc nghiệm đã chọn: ${session.mcqSelections.size}/${exam.mcqQuestions.size} câu" +
                            if (unansweredMcq > 0) " (còn $unansweredMcq câu chưa chọn)." else " (đã đủ).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "• Tự luận: $answeredEssayCount bài gõ chữ · ${session.uploadedPhotoUris.size} ảnh bài viết tay.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Sau khi nộp, hệ thống sẽ chấm tự động Trắc nghiệm và dùng Gemini Vision AI chấm chi tiết từng bước Tự luận.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        viewModel.submitExamAndGrade(context)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Nộp bài & Chấm 1 thể")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("Kiểm tra thêm", color = InkSecondary)
                }
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = SurfaceWhite,
            title = { Text("Rời khỏi phòng thi?", fontWeight = FontWeight.Bold, color = InkPrimary) },
            text = {
                Text(
                    text = "Bài làm đang làm dở sẽ không được lưu điểm nếu thoát trước khi nộp.",
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        viewModel.exitExamToLobby()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusGapRed, contentColor = Color.White)
                ) {
                    Text("Thoát phòng thi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Tiếp tục làm bài", color = EmeraldPrimary)
                }
            }
        )
    }
}

@Composable
private fun HandwrittenPhotoThumbnail(uri: Uri, onRemove: () -> Unit) {
    Box(modifier = Modifier.size(96.dp)) {
        AsyncImage(
            model = uri,
            contentDescription = "Ảnh bài làm viết tay",
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Surface(
                shape = CircleShape,
                color = InkPrimary.copy(alpha = 0.78f),
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Gỡ ảnh bài làm",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamGradingLoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        AiLoadingCard(
            message = "Gemini Vision AI đang đọc bài viết tay, đối chiếu đáp án chuẩn và chấm từng bước 0,25 điểm..."
        )
    }
}

/**
 * PHASE 2: DETAILED GRADING REPORT & MENTOR ±0.25 MANUAL OVERRIDE
 */
@Composable
private fun ExamGradedReportView(
    session: ExamSessionState,
    role: AppRole,
    isMentorAuthorized: Boolean,
    viewModel: Toan6ViewModel,
    modifier: Modifier = Modifier
) {
    val exam = session.activeExam ?: return
    val report = session.gradeReport ?: return

    BackHandler { viewModel.exitExamToLobby() }

    var showMcqReview by remember { mutableStateOf(false) }

    val pct = if (report.totalMax > 0) (report.totalScore / report.totalMax) * 100.0 else 0.0
    val (scoreColor, scoreBg) = when {
        pct >= 80.0 -> StatusMasteryGreen to StatusMasteryBg
        pct >= 50.0 -> StatusReviewAmber to StatusReviewBg
        else -> StatusGapRed to StatusGapBg
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Score Summary Banner
        item {
            EditorialCard(
                containerColor = scoreBg,
                borderColor = scoreColor.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            label = "BẢNG ĐIỂM CHI TIẾT",
                            textColor = scoreColor,
                            backgroundColor = SurfaceWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = report.examTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, scoreColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = formatScore(report.totalScore),
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = scoreColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "/ ${formatScore(report.totalMax)} điểm",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Trắc nghiệm", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Text(
                                text = "${formatScore(report.mcqScore)} / ${formatScore(report.mcqMax)}đ",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Tự luận (AI + Người kèm)", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Text(
                                text = "${formatScore(report.essayScore)} / ${formatScore(report.essayMax)}đ",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                MathText(
                    text = report.overallFeedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary
                )

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.exitExamToLobby()
                            viewModel.selectTab(MainTab.AI_TUTOR)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("jump_to_ai_remedial_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Vá lỗ hổng với AI")
                    }
                    OutlinedButton(
                        onClick = { viewModel.exitExamToLobby() },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("back_to_exam_lobby_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Về danh sách đề", color = InkPrimary)
                    }
                }
            }
        }

        // 2. Objective MCQ Review (HARD GUARD: Only mount full answer key in Mentor mode!)
        if (isMentorAuthorized) {
            item {
                EditorialCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMcqReview = !showMcqReview },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(
                            title = "Bảng đáp án Phần I — Trắc nghiệm (${exam.mcqQuestions.size} câu)",
                            subtitle = if (showMcqReview) "Bấm để thu gọn" else "Bấm để xem đáp án chuẩn & giải thích chi tiết",
                            icon = Icons.Rounded.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showMcqReview = !showMcqReview }) {
                            Icon(
                                imageVector = if (showMcqReview) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Mở rộng chi tiết trắc nghiệm",
                                tint = InkSecondary
                            )
                        }
                    }

                    if (showMcqReview) {
                        val labels = listOf("A", "B", "C", "D")
                        Spacer(Modifier.height(10.dp))
                        exam.mcqQuestions.forEachIndexed { idx, q ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderHairline)
                            val picked = session.mcqSelections[q.number]
                            val isRight = picked == q.correctIndex
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Câu ${q.number}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusPill(
                                    label = if (isRight) "+${formatScore(q.points)}đ" else "0đ",
                                    textColor = if (isRight) StatusMasteryGreen else StatusGapRed,
                                    backgroundColor = if (isRight) StatusMasteryBg else StatusGapBg
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            MathText(
                                text = q.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            val pickedText = if (picked != null) "${labels.getOrElse(picked) { "" }}. ${q.options.getOrElse(picked) { "" }}" else "Chưa chọn"
                            val correctText = "${labels.getOrElse(q.correctIndex) { "" }}. ${q.options.getOrElse(q.correctIndex) { "" }}"
                            MathText(
                                text = "Em chọn: $pickedText  |  Đáp án đúng: $correctText",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isRight) StatusMasteryGreen else StatusGapRed,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(2.dp))
                            MathText(
                                text = "Giải thích: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        } else {
            item {
                EditorialCard(borderColor = EmeraldPrimary.copy(alpha = 0.35f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Khóa bằng PIN Người kèm",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bảng đáp án, biểu điểm chuẩn & chỉnh điểm ±0,25đ đang khóa",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cần nhập mã PIN 4 chữ số của Người kèm để xem lời giải mẫu hoặc cộng/trừ điểm thủ công.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.requestMentorUnlockModal() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_mentor_from_exam_report"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
                    ) {
                        Text("Mở khóa chế độ Người kèm", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 3. Detailed Essay Grading + Side-by-Side Comparison + ±0.25 Manual Override
        item {
            SectionHeader(
                title = "Chấm chi tiết Phần II — Tự luận từng bước 0,25đ",
                subtitle = if (isMentorAuthorized) {
                    "Chế độ Người kèm: Xem biểu điểm chuẩn và cộng/trừ ±0,25đ trực tiếp"
                } else {
                    "Nhận xét từ AI về bài làm của em (đáp án mẫu & chỉnh điểm ẩn ở chế độ Học sinh)"
                },
                icon = Icons.Rounded.AutoAwesome
            )
        }

        items(report.essayItems, key = { "grade_essay_${it.problemNumber}" }) { item ->
            val problem = exam.essayProblems.firstOrNull { it.number == item.problemNumber }
            EssayGradeComparisonCard(
                item = item,
                problem = problem,
                isMentorAuthorized = isMentorAuthorized,
                onAdjustScore = { delta -> viewModel.adjustEssayManualScore(item.problemNumber, delta) }
            )
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun EssayGradeComparisonCard(
    item: EssayGradeItem,
    problem: ExamEssayProblem?,
    isMentorAuthorized: Boolean,
    onAdjustScore: (Double) -> Unit
) {
    EditorialCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = problem?.title ?: "Bài ${item.problemNumber}",
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            StatusPill(
                label = "${formatScore(item.finalScore)} / ${formatScore(item.maxPoints)}đ",
                textColor = if (item.finalScore >= item.maxPoints * 0.75) StatusMasteryGreen else StatusReviewAmber,
                backgroundColor = if (item.finalScore >= item.maxPoints * 0.75) StatusMasteryBg else StatusReviewBg
            )
        }

        Spacer(Modifier.height(10.dp))

        // Student Work Summary
        Surface(
            color = SurfaceVariantLight,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Bài làm của em (AI đọc từ chữ gõ / ảnh chụp):",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                MathText(
                    text = item.studentSummary.ifBlank { "Chưa thấy lời giải cho bài này." },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
            }
        }

        // HARD GUARD: Model Solution & Official Rubric ONLY mount in Mentor mode
        if (isMentorAuthorized && problem != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = EmeraldContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Lời giải mẫu & Biểu điểm chuẩn (Người kèm):",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    MathText(
                        text = problem.modelSolution,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    if (problem.rubricSteps.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        problem.rubricSteps.forEach { rubric ->
                            MathText(
                                text = "• $rubric",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }

        if (item.correctSteps.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Các bước em làm đúng:",
                style = MaterialTheme.typography.labelMedium,
                color = StatusMasteryGreen,
                fontWeight = FontWeight.Bold
            )
            item.correctSteps.forEach { step ->
                MathText(
                    text = "✓ $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (item.mistakeHighlights.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Lỗi cần sửa ngay:",
                style = MaterialTheme.typography.labelMedium,
                color = StatusGapRed,
                fontWeight = FontWeight.Bold
            )
            item.mistakeHighlights.forEach { err ->
                MathText(
                    text = "✕ $err",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusGapRed,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (item.advice.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            MathText(
                text = "Lời khuyên: ${item.advice}",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }

        // HARD GUARD: Manual ±0.25 Mentor Score Adjustment ONLY mounts in Mentor mode
        if (isMentorAuthorized) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = BorderHairline)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Người kèm chấm lại (±0,25đ)",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    val deltaLabel = when {
                        item.manualDelta > 0 -> "AI: ${formatScore(item.aiScore)}đ (+${formatScore(item.manualDelta)}đ)"
                        item.manualDelta < 0 -> "AI: ${formatScore(item.aiScore)}đ (${formatScore(item.manualDelta)}đ)"
                        else -> "AI chấm: ${formatScore(item.aiScore)}đ"
                    }
                    Text(
                        text = deltaLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAdjustScore(-0.25) },
                        enabled = item.finalScore > 0.0,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("essay_minus_${item.problemNumber}"),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Trừ 0,25 điểm", modifier = Modifier.size(16.dp))
                        Text("0,25", fontFamily = JetBrainsMonoFontFamily)
                    }
                    OutlinedButton(
                        onClick = { onAdjustScore(0.25) },
                        enabled = item.finalScore < item.maxPoints,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("essay_plus_${item.problemNumber}"),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Cộng 0,25 điểm", modifier = Modifier.size(16.dp))
                        Text("0,25", fontFamily = JetBrainsMonoFontFamily)
                    }
                }
            }
        }
    }
}
