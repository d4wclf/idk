package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CurriculumData
import com.example.model.AppRole
import com.example.model.ChapterProgressDoc
import com.example.model.RemedialLessonPlan
import com.example.model.TutorChatMessage
import com.example.model.WeaknessDoc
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AiTutorScreen(
    viewModel: Toan6ViewModel,
    role: AppRole,
    isMentorAuthorized: Boolean,
    modifier: Modifier = Modifier
) {
    val progressMap by viewModel.chaptersProgress.collectAsStateWithLifecycle()
    val weaknesses by viewModel.weaknesses.collectAsStateWithLifecycle()
    val remedialPlan by viewModel.remedialPlan.collectAsStateWithLifecycle()
    val remedialLoading by viewModel.remedialLoading.collectAsStateWithLifecycle()
    val remedialError by viewModel.remedialError.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val streamingChatText by viewModel.streamingChatText.collectAsStateWithLifecycle()
    val chatLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()

    var chatInput by remember { mutableStateOf("") }
    val drillSelections = remember(remedialPlan?.title) { mutableStateMapOf<String, Int>() }

    val openWeaknesses = remember(weaknesses) { weaknesses.filter { !it.resolved } }
    val resolvedWeaknesses = remember(weaknesses) { weaknesses.filter { it.resolved } }

    val quickPrompts = remember(role) {
        if (role == AppRole.MENTOR) {
            listOf(
                "Em cứ lấy 35 − 5 · (x − 2) thành 30 · (x − 2) thì giảng sao cho nhớ?",
                "Cách dạy em phân biệt ƯCLN và BCNN qua ví dụ đời sống",
                "Mẹo giúp em không sai dấu khi bỏ ngoặc có dấu trừ đằng trước"
            )
        } else {
            listOf(
                "Làm sao phân biệt khi nào dùng ƯCLN, khi nào dùng BCNN?",
                "Giảng giúp em cách chứng minh M là trung điểm đoạn thẳng AB",
                "Mẹo tính nhanh bài toán hai phân số dễ nhớ nhất"
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. 9-Chapter Competency Radar + Traffic-Light Bars
        item {
            EditorialCard {
                SectionHeader(
                    title = "Bản đồ Năng lực 9 Chương (HKI & HKII)",
                    subtitle = "Xanh ≥ 80% (Vững) · Vàng 50–79% (Cần ôn) · Đỏ < 50% (Hổng)",
                    icon = Icons.Rounded.TrackChanges
                )
                Spacer(Modifier.height(14.dp))
                NineChapterRadarChart(progressMap = progressMap)
                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurriculumData.allChapters.forEach { ch ->
                        val pct = progressMap[ch.id]?.masteryPercent?.toInt() ?: 0
                        val (barColor, statusText) = when {
                            pct >= 80 -> StatusMasteryGreen to "Vững"
                            pct >= 50 -> StatusReviewAmber to "Cần ôn"
                            else -> StatusGapRed to "Hổng"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ch.romanNumeral}. ${ch.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                                maxLines = 1,
                                modifier = Modifier.weight(1.3f)
                            )
                            Spacer(Modifier.width(8.dp))
                            LinearProgressIndicator(
                                progress = { (pct / 100f).coerceIn(0.03f, 1f) },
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
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = barColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp)
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = barColor,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(46.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Active Weaknesses List
        item {
            EditorialCard {
                SectionHeader(
                    title = "Lỗ hổng kiến thức cần vá (${openWeaknesses.size} đang mở)",
                    subtitle = "Tự động thu thập từ bài luyện tập và bài thi AI chấm · Đã vá: ${resolvedWeaknesses.size}",
                    icon = Icons.Rounded.Psychology
                )
                Spacer(Modifier.height(12.dp))
                if (weaknesses.isEmpty()) {
                    Surface(
                        color = StatusMasteryBg,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Tuyệt vời! Chưa ghi nhận lỗ hổng nào. Hãy làm luyện tập hoặc 1 đề thi thử để AI chẩn đoán chính xác nhé.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusMasteryGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        weaknesses.take(10).forEach { w ->
                            WeaknessItemRow(
                                weakness = w,
                                onToggleResolved = { viewModel.toggleWeaknessResolved(w.id, !w.resolved) }
                            )
                        }
                    }
                }
            }
        }

        // 3. AI 30-45 Min "Vừa học vừa chơi" Remedial Lesson Plan (HARD GUARD: Mentor ONLY!)
        if (isMentorAuthorized) {
            item {
                EditorialCard(borderColor = EmeraldPrimary.copy(alpha = 0.45f)) {
                    SectionHeader(
                        title = "Giáo án Dạy bù \"Vừa học vừa chơi\" (30–45 phút)",
                        subtitle = "AI tổng hợp Top 3 lỗ hổng nặng nhất, tạo kịch bản kèm 4 chặng + 4 bài tập vá lỗ hổng",
                        icon = Icons.Rounded.School
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.generateRemedialPlan() },
                        enabled = !remedialLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_remedial_plan_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AI Soạn Giáo Án Dạy Bù Ngay", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (remedialLoading) {
                item {
                    AiLoadingCard(message = "Gemini AI đang thiết kế giáo án kèm 30–45 phút và 4 bài tập khắc phục lỗ hổng...")
                }
            }

            if (!remedialError.isNullOrBlank()) {
                item {
                    FriendlyErrorCard(
                        message = remedialError!!,
                        onRetry = { viewModel.generateRemedialPlan() }
                    )
                }
            }

            if (remedialPlan != null) {
                item {
                    RemedialPlanCard(
                        plan = remedialPlan!!,
                        onJumpToVideo = { chId -> viewModel.jumpToVideoForChapter(chId) }
                    )
                }
                if (remedialPlan!!.drillQuestions.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Bài tập vá lỗ hổng ngay (${remedialPlan!!.drillQuestions.size} câu)",
                            subtitle = "Làm đúng sẽ tự động cập nhật tiến độ chương và cộng +10 EXP",
                            icon = Icons.Rounded.CheckCircle
                        )
                    }
                    items(remedialPlan!!.drillQuestions, key = { it.id }) { q ->
                        val idx = remedialPlan!!.drillQuestions.indexOf(q) + 1
                        PracticeQuestionCard(
                            index = idx,
                            question = q,
                            selectedIndex = drillSelections[q.id],
                            onSelect = { picked ->
                                drillSelections[q.id] = picked
                                viewModel.recordPracticeAnswer(q, picked == q.correctIndex)
                            }
                        )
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
                            contentDescription = "Giáo án dạy bù dành cho Người kèm",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Giáo án Dạy bù 30–45 phút (Chế độ Người kèm)",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Kịch bản kèm em \"vừa học vừa chơi\" & bộ đề vá lỗ hổng chỉ mở sau khi xác thực mã PIN 4 số.",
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
                            .testTag("unlock_mentor_from_remedial_card"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
                    ) {
                        Text("Nhập mã PIN để mở Giáo án Dạy bù", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 4. Streaming AI Tutor Chat Box
        item {
            EditorialCard {
                SectionHeader(
                    title = "Trợ lý Gia sư AI (${role.label})",
                    subtitle = "Hỏi cách giảng bài dễ hiểu hoặc giải đáp mọi thắc mắc Toán 6",
                    icon = Icons.Rounded.Forum
                )
                Spacer(Modifier.height(10.dp))

                // Quick suggestion chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickPrompts.forEach { prompt ->
                        AssistChip(
                            onClick = { viewModel.sendTutorChatMessage(prompt) },
                            label = { Text(prompt, maxLines = 1) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = SurfaceVariantLight,
                                labelColor = InkPrimary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    chatMessages.forEach { msg ->
                        TutorChatBubble(message = msg)
                    }
                    if (streamingChatText != null) {
                        Surface(
                            color = EmeraldContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = EmeraldPrimary
                                    )
                                    Text(
                                        text = "Gia sư AI đang soạn câu trả lời...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (streamingChatText!!.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    MathText(
                                        text = streamingChatText!!,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                if (!chatError.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    FriendlyErrorCard(
                        message = chatError!!,
                        onRetry = if (chatInput.isNotBlank()) {
                            { viewModel.sendTutorChatMessage(chatInput) }
                        } else null
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Nhập câu hỏi cho Gia sư AI...") },
                        maxLines = 3,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tutor_chat_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Surface(
                        color = if (chatInput.isNotBlank() && !chatLoading) EmeraldPrimary else SurfaceVariantLight,
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = {
                                val text = chatInput
                                chatInput = ""
                                viewModel.sendTutorChatMessage(text)
                            },
                            enabled = chatInput.isNotBlank() && !chatLoading,
                            modifier = Modifier.testTag("tutor_chat_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Gửi câu hỏi",
                                tint = if (chatInput.isNotBlank() && !chatLoading) Color.White else InkSecondary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun NineChapterRadarChart(progressMap: Map<Int, ChapterProgressDoc>) {
    val values = (1..9).map { id ->
        ((progressMap[id]?.masteryPercent?.toFloat() ?: 0f) / 100f).coerceIn(0.08f, 1f)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = min(size.width, size.height) * 0.42f
            val count = 9

            // Concentric guide rings (50%, 80%, 100%)
            listOf(0.5f, 0.8f, 1f).forEach { frac ->
                val ringPath = Path()
                for (i in 0 until count) {
                    val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                    val px = cx + (maxR * frac * cos(angle)).toFloat()
                    val py = cy + (maxR * frac * sin(angle)).toFloat()
                    if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
                }
                ringPath.close()
                drawPath(
                    path = ringPath,
                    color = if (frac == 0.8f) EmeraldPrimary.copy(alpha = 0.25f) else BorderHairline,
                    style = Stroke(width = 1.5f)
                )
            }

            // Spokes
            for (i in 0 until count) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val px = cx + (maxR * cos(angle)).toFloat()
                val py = cy + (maxR * sin(angle)).toFloat()
                drawLine(BorderHairline, Offset(cx, cy), Offset(px, py), strokeWidth = 1.2f)
            }

            // Student mastery polygon
            val dataPath = Path()
            values.forEachIndexed { i, v ->
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val px = cx + (maxR * v * cos(angle)).toFloat()
                val py = cy + (maxR * v * sin(angle)).toFloat()
                if (i == 0) dataPath.moveTo(px, py) else dataPath.lineTo(px, py)
            }
            dataPath.close()
            drawPath(path = dataPath, color = EmeraldPrimary.copy(alpha = 0.22f), style = Fill)
            drawPath(path = dataPath, color = EmeraldPrimary, style = Stroke(width = 3f))

            // Vertex dots colored by competency
            values.forEachIndexed { i, v ->
                val rawPct = progressMap[i + 1]?.masteryPercent?.toInt() ?: 0
                val dotColor = when {
                    rawPct >= 80 -> StatusMasteryGreen
                    rawPct >= 50 -> StatusReviewAmber
                    else -> StatusGapRed
                }
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val px = cx + (maxR * v * cos(angle)).toFloat()
                val py = cy + (maxR * v * sin(angle)).toFloat()
                drawCircle(color = SurfaceWhite, radius = 6.5f, center = Offset(px, py))
                drawCircle(color = dotColor, radius = 4.5f, center = Offset(px, py))
            }
        }
        Text(
            text = "Biểu đồ mạng nhện 9 Chương (I → IX theo chiều kim đồng hồ)",
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

@Composable
private fun WeaknessItemRow(
    weakness: WeaknessDoc,
    onToggleResolved: () -> Unit
) {
    val bg = if (weakness.resolved) StatusMasteryBg else StatusGapBg
    val border = if (weakness.resolved) EmeraldPrimary.copy(alpha = 0.3f) else StatusGapBorder
    val accent = if (weakness.resolved) StatusMasteryGreen else StatusGapRed

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        label = "Chương ${weakness.chapterId}",
                        textColor = accent,
                        backgroundColor = SurfaceWhite
                    )
                    Text(
                        text = weakness.topicLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                MathText(
                    text = weakness.errorDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onToggleResolved,
                modifier = Modifier.testTag("toggle_weakness_${weakness.id}")
            ) {
                Icon(
                    imageVector = if (weakness.resolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (weakness.resolved) "Đã vá lỗ hổng" else "Đánh dấu đã vá lỗ hổng",
                    tint = accent
                )
            }
        }
    }
}

@Composable
private fun RemedialPlanCard(
    plan: RemedialLessonPlan,
    onJumpToVideo: (Int) -> Unit
) {
    EditorialCard(borderColor = EmeraldPrimary.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                label = "GIÁO ÁN ${plan.totalMinutes} PHÚT",
                textColor = EmeraldPrimary,
                backgroundColor = EmeraldContainer
            )
            StatusPill(
                label = "Vừa học vừa chơi",
                textColor = SkyTertiary,
                backgroundColor = SkyContainer
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = plan.title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )

        if (plan.topGaps.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Top lỗ hổng ưu tiên xử lý:",
                style = MaterialTheme.typography.titleSmall,
                color = StatusGapRed,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            plan.topGaps.forEach { gap ->
                MathText(
                    text = "• $gap",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (plan.recommendedChapterIds.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                plan.recommendedChapterIds.distinct().forEach { chId ->
                    OutlinedButton(
                        onClick = { onJumpToVideo(chId) },
                        modifier = Modifier.height(48.dp),
                        border = BorderStroke(1.dp, SkyTertiary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyTertiary)
                    ) {
                        Icon(Icons.Rounded.OndemandVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mở Video Chương $chId")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        plan.stages.forEachIndexed { idx, stage ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceVariantLight,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Chặng ${idx + 1}: ${stage.stageTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            label = "${stage.durationMinutes} phút",
                            textColor = EmeraldPrimary,
                            backgroundColor = EmeraldContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    MathText(
                        text = stage.activityScript,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    if (stage.mentorTip.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        MathText(
                            text = "💡 Mẹo cho Người kèm: ${stage.mentorTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusReviewAmber,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorChatBubble(message: TutorChatMessage) {
    val bg = if (message.fromUser) EmeraldPrimary else SurfaceVariantLight
    val textColor = if (message.fromUser) Color.White else InkPrimary

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = bg,
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (message.fromUser) 14.dp else 4.dp,
                bottomEnd = if (message.fromUser) 4.dp else 14.dp
            ),
            border = if (message.fromUser) null else BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            MathText(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
