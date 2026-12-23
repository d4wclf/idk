package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ChapterProgressDoc
import com.example.model.MathChapter
import com.example.model.PracticeQuestion
import com.example.model.QuestionLevel
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.ChapterInteractiveVisualizer
import com.example.ui.components.EditorialCard
import com.example.ui.components.FriendlyErrorCard
import com.example.ui.components.MathText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpGold
import com.example.ui.theme.ExpGoldBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyTertiary
import com.example.ui.theme.StatusGapBg
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.StatusMasteryBg
import com.example.ui.theme.StatusMasteryGreen
import com.example.ui.theme.StatusReviewAmber
import com.example.ui.theme.StatusReviewBg
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.SurfaceWhite
import com.example.viewmodel.Toan6ViewModel
import kotlinx.coroutines.delay

@Composable
fun ChapterDetailScreen(
    chapter: MathChapter,
    progress: ChapterProgressDoc?,
    viewModel: Toan6ViewModel,
    onBack: () -> Unit,
    onOpenVideos: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedBlock by remember { mutableIntStateOf(0) }
    val blockTitles = listOf("Lý thuyết & Mô hình", "Luyện tập (3 mức)", "Khởi động 15s", "Video thầy cô")

    val extraQuestionsMap by viewModel.extraQuestionsByChapter.collectAsStateWithLifecycle()
    val aiLoadingChapter by viewModel.aiQuestionLoadingChapter.collectAsStateWithLifecycle()
    val aiError by viewModel.aiQuestionError.collectAsStateWithLifecycle()
    val allQuestions = remember(chapter, extraQuestionsMap) {
        chapter.practiceQuestions + extraQuestionsMap[chapter.id].orEmpty()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Chapter Header Bar
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chapter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại lộ trình",
                            tint = InkPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${chapter.romanNumeral} · ${chapter.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "Tiến độ: ${progress?.masteryPercent ?: 0}% · Đúng ${progress?.practiceCorrect ?: 0}/${progress?.practiceAttempted ?: 0} câu",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                ScrollableTabRow(
                    selectedTabIndex = selectedBlock,
                    containerColor = SurfaceWhite,
                    contentColor = EmeraldPrimary,
                    edgePadding = 12.dp
                ) {
                    blockTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedBlock == idx,
                            onClick = { selectedBlock = idx },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedBlock == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }
            }
        }

        when (selectedBlock) {
            0 -> ChapterTheoryBlock(chapter)
            1 -> ChapterPracticeBlock(
                chapter = chapter,
                questions = allQuestions,
                isGenerating = aiLoadingChapter == chapter.id,
                errorMsg = aiError,
                onGenerateMore = { viewModel.generateExtraQuestions(chapter) },
                onAnswerRecorded = { q, ok -> viewModel.recordPracticeAnswer(q, ok) }
            )
            2 -> SpeedWarmupGameBlock(
                chapter = chapter,
                onGameCompleted = { score, exp -> viewModel.recordSpeedGameFinished(chapter.id, score, exp) }
            )
            3 -> ChapterVideoShortcutBlock(
                chapter = chapter,
                videoMastered = progress?.videoMastered == true,
                onOpenLibrary = onOpenVideos
            )
        }
    }
}

@Composable
private fun ChapterTheoryBlock(chapter: MathChapter) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                SectionHeader(
                    title = "Kiến thức cốt lõi cần nắm chắc",
                    subtitle = "Bám sát SGK Toán 6 Kết nối tri thức",
                    icon = Icons.Rounded.MenuBook
                )
                Spacer(Modifier.height(12.dp))
                chapter.coreTheory.forEachIndexed { idx, point ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        StatusPill(
                            label = "${idx + 1}",
                            textColor = EmeraldPrimary,
                            backgroundColor = EmeraldContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        MathText(
                            text = point,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            EditorialCard(
                containerColor = StatusReviewBg,
                borderColor = StatusReviewAmber.copy(alpha = 0.35f)
            ) {
                SectionHeader(
                    title = "Mẹo nhớ vui & Tránh bẫy",
                    subtitle = "Ghi nhớ trong 10 giây để không mất điểm oan",
                    icon = Icons.Rounded.Lightbulb
                )
                Spacer(Modifier.height(10.dp))
                chapter.memoryTricks.forEach { trick ->
                    MathText(
                        text = "• $trick",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }

        if (chapter.visualizerKind != com.example.model.VisualizerKind.NONE) {
            item {
                ChapterInteractiveVisualizer(kind = chapter.visualizerKind)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChapterPracticeBlock(
    chapter: MathChapter,
    questions: List<PracticeQuestion>,
    isGenerating: Boolean,
    errorMsg: String?,
    onGenerateMore: () -> Unit,
    onAnswerRecorded: (PracticeQuestion, Boolean) -> Unit
) {
    val selectedAnswers = remember(chapter.id) { mutableStateMapOf<String, Int>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                SectionHeader(
                    title = "Luyện tập theo 3 cấp độ",
                    subtitle = "Nhận biết → Thông hiểu → Vận dụng (${questions.size} câu)",
                    icon = Icons.Rounded.Quiz
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onGenerateMore,
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_generate_5_questions_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("AI tạo thêm 5 câu mới đúng chương này")
                }
            }
        }

        if (isGenerating) {
            item {
                AiLoadingCard("Gemini AI đang soạn 5 câu hỏi Toán 6 chuẩn xác cho ${chapter.romanNumeral}...")
            }
        }

        if (!errorMsg.isNullOrBlank()) {
            item {
                FriendlyErrorCard(message = errorMsg, onRetry = onGenerateMore)
            }
        }

        itemsIndexed(questions, key = { _, q -> q.id }) { idx, q ->
            val picked = selectedAnswers[q.id]
            PracticeQuestionCard(
                index = idx + 1,
                question = q,
                selectedIndex = picked,
                onSelect = { optIdx ->
                    if (picked == null) {
                        selectedAnswers[q.id] = optIdx
                        onAnswerRecorded(q, optIdx == q.correctIndex)
                    }
                }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun PracticeQuestionCard(
    index: Int,
    question: PracticeQuestion,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit
) {
    val (lvlColor, lvlBg) = when (question.level) {
        QuestionLevel.NHAN_BIET -> EmeraldPrimary to EmeraldContainer
        QuestionLevel.THONG_HIEU -> SkyTertiary to SkyContainer
        QuestionLevel.VAN_DUNG -> StatusReviewAmber to StatusReviewBg
    }
    val labels = listOf("A", "B", "C", "D")

    EditorialCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Câu $index",
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            StatusPill(label = question.level.label, textColor = lvlColor, backgroundColor = lvlBg)
        }
        Spacer(Modifier.height(8.dp))
        MathText(
            text = question.prompt,
            style = MaterialTheme.typography.bodyLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(10.dp))
        question.options.forEachIndexed { idx, opt ->
            val isPicked = selectedIndex == idx
            val isCorrect = idx == question.correctIndex
            val (bg, border, txtColor) = when {
                selectedIndex == null -> Triple(SurfaceVariantLight, BorderHairline, InkPrimary)
                isCorrect -> Triple(StatusMasteryBg, StatusMasteryGreen, StatusMasteryGreen)
                isPicked && !isCorrect -> Triple(StatusGapBg, StatusGapRed, StatusGapRed)
                else -> Triple(SurfaceWhite, BorderHairline, InkSecondary)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = selectedIndex == null) { onSelect(idx) },
                shape = RoundedCornerShape(12.dp),
                color = bg,
                border = BorderStroke(if (isPicked || (selectedIndex != null && isCorrect)) 1.5.dp else 1.dp, border)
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
                        color = txtColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    MathText(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = txtColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (selectedIndex != null) {
            Spacer(Modifier.height(8.dp))
            val ok = selectedIndex == question.correctIndex
            Surface(
                color = if (ok) StatusMasteryBg else StatusReviewBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (ok) "Chính xác! (+10 EXP)" else "Chưa đúng — Xem giải thích để nhớ lâu nhé:",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (ok) StatusMasteryGreen else StatusReviewAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    MathText(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeedWarmupGameBlock(
    chapter: MathChapter,
    onGameCompleted: (score: Int, expEarned: Int) -> Unit
) {
    val questions = chapter.speedQuestions
    var started by remember(chapter.id) { mutableStateOf(false) }
    var currentIdx by remember(chapter.id) { mutableIntStateOf(0) }
    var timeLeft by remember(chapter.id) { mutableIntStateOf(15) }
    var hearts by remember(chapter.id) { mutableIntStateOf(3) }
    var score by remember(chapter.id) { mutableIntStateOf(0) }
    var combo by remember(chapter.id) { mutableIntStateOf(0) }
    var finished by remember(chapter.id) { mutableStateOf(false) }
    var awaitingHeartRecovery by remember(chapter.id) { mutableStateOf(false) }
    var lastExplanation by remember(chapter.id) { mutableStateOf("") }

    LaunchedEffect(started, currentIdx, awaitingHeartRecovery, finished) {
        if (started && !awaitingHeartRecovery && !finished) {
            timeLeft = 15
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1
            }
            // Time out counts as wrong -> show explanation & allow heart recovery
            combo = 0
            hearts = (hearts - 1).coerceAtLeast(0)
            lastExplanation = "Hết 15 giây! ${questions[currentIdx].explanation}"
            awaitingHeartRecovery = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            if (!started) {
                EditorialCard {
                    SectionHeader(
                        title = "Mini-game: Khởi động 15 giây",
                        subtitle = "10 câu tốc độ · Combo x2 điểm · 3 trái tim hồi phục khi xem giải thích",
                        icon = Icons.Rounded.Bolt
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Mỗi câu có 15 giây trả lời nhanh để lấy đà trước khi làm bài khó. Trả lời đúng liên tiếp từ 2 câu sẽ bật Combo x2! Nếu lỡ sai, chỉ cần đọc kỹ giải thích là được hồi lại trái tim ngay.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            started = true
                            currentIdx = 0
                            hearts = 3
                            score = 0
                            combo = 0
                            finished = false
                            awaitingHeartRecovery = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_speed_game_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Bắt đầu Khởi động 15 giây")
                    }
                }
            } else if (finished) {
                val exp = (score / 2).coerceAtLeast(20)
                EditorialCard(
                    containerColor = StatusMasteryBg,
                    borderColor = EmeraldPrimary
                ) {
                    Text(
                        text = "Hoàn thành 10 câu Khởi động!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Điểm tốc độ: $score điểm  ·  Phần thưởng: +$exp EXP",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            started = true
                            currentIdx = 0
                            hearts = 3
                            score = 0
                            combo = 0
                            finished = false
                            awaitingHeartRecovery = false
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Chơi lại phá kỷ lục")
                    }
                }
            } else {
                val q = questions[currentIdx]
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Câu ${currentIdx + 1}/${questions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(3) { i ->
                                Icon(
                                    imageVector = if (i < hearts) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Trái tim",
                                    tint = StatusGapRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Surface(
                            color = if (timeLeft <= 5) StatusGapBg else EmeraldContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (timeLeft <= 5) StatusGapRed else EmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${timeLeft}s",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (timeLeft <= 5) StatusGapRed else EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(label = "Điểm: $score", textColor = EmeraldPrimary, backgroundColor = EmeraldContainer)
                        if (combo >= 2) {
                            StatusPill(label = "COMBO x2 (Chuỗi $combo)", textColor = ExpGold, backgroundColor = ExpGoldBg)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    MathText(
                        text = q.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))

                    if (awaitingHeartRecovery) {
                        Surface(
                            color = StatusReviewBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusReviewAmber)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Đọc nhanh giải thích để hồi 1 trái tim ❤️",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StatusReviewAmber,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                MathText(
                                    text = lastExplanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        hearts = (hearts + 1).coerceAtMost(3)
                                        awaitingHeartRecovery = false
                                        if (currentIdx + 1 >= questions.size) {
                                            finished = true
                                            onGameCompleted(score, (score / 2).coerceAtLeast(20))
                                        } else {
                                            currentIdx += 1
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Text("Đã hiểu! Hồi tim & Sang câu tiếp theo")
                                }
                            }
                        }
                    } else {
                        val labels = listOf("A", "B", "C", "D")
                        q.options.forEachIndexed { idx, opt ->
                            OutlinedButton(
                                onClick = {
                                    if (idx == q.correctIndex) {
                                        combo += 1
                                        val multiplier = if (combo >= 2) 2 else 1
                                        score += 10 * multiplier
                                        if (currentIdx + 1 >= questions.size) {
                                            finished = true
                                            onGameCompleted(score, (score / 2).coerceAtLeast(20))
                                        } else {
                                            currentIdx += 1
                                        }
                                    } else {
                                        combo = 0
                                        hearts = (hearts - 1).coerceAtLeast(0)
                                        lastExplanation = "Đáp án đúng là ${labels[q.correctIndex]}: ${q.options[q.correctIndex]}. ${q.explanation}"
                                        awaitingHeartRecovery = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderHairline)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${labels[idx]}. ",
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                    MathText(
                                        text = opt,
                                        color = InkPrimary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterVideoShortcutBlock(
    chapter: MathChapter,
    videoMastered: Boolean,
    onOpenLibrary: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EditorialCard {
            SectionHeader(
                title = "Video bài giảng thầy cô YouTube",
                subtitle = "Tìm bằng Google Search Grounding thật — không bịa link",
                icon = Icons.Rounded.PlayCircle
            )
            Spacer(Modifier.height(10.dp))
            if (videoMastered) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Em đã hoàn thành 3/3 câu kiểm tra nhanh cho chương này!", color = EmeraldPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
            }
            Text(
                text = "Mở Thư viện Video đã lọc sẵn đúng ${chapter.romanNumeral} để tìm video thầy cô uy tín (Thầy Liêm, VietJack, Thầy Lê Ngọc Diên...), chép 3 ý chính vào vở và làm 3 câu kiểm tra nhanh.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onOpenLibrary,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Mở Thư viện Video ${chapter.romanNumeral}")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val url = "https://www.youtube.com/results?search_query=" + Uri.encode(chapter.videoSearchQuery)
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Mở danh sách bài giảng trên YouTube")
            }
        }
    }
}
