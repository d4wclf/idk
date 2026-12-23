package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CurriculumData
import com.example.model.AppRole
import com.example.model.ChapterProgressDoc
import com.example.model.MathChapter
import com.example.ui.components.EditorialCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpGold
import com.example.ui.theme.ExpGoldBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusGapBg
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.StatusMasteryBg
import com.example.ui.theme.StatusMasteryGreen
import com.example.ui.theme.StatusReviewAmber
import com.example.ui.theme.StatusReviewBg
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.SurfaceWhite
import com.example.viewmodel.Toan6ViewModel

@Composable
fun RoadmapScreen(
    viewModel: Toan6ViewModel,
    role: AppRole,
    modifier: Modifier = Modifier
) {
    val progressMap by viewModel.chaptersProgress.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()

    var selectedSemester by remember { mutableIntStateOf(1) }
    var activeChapterId by remember { mutableStateOf<Int?>(null) }

    if (activeChapterId != null) {
        val chapter = CurriculumData.byId(activeChapterId!!)
        ChapterDetailScreen(
            chapter = chapter,
            progress = progressMap[chapter.id],
            viewModel = viewModel,
            onBack = { activeChapterId = null },
            onOpenVideos = { viewModel.jumpToVideoForChapter(chapter.id) }
        )
        return
    }

    val totalMasteryPercent = remember(progressMap) {
        val sum = (1..9).sumOf { id -> progressMap[id]?.masteryPercent?.toInt() ?: 0 }
        sum / 9
    }
    val completedChapters = remember(progressMap) {
        (1..9).count { id -> (progressMap[id]?.masteryPercent ?: 0L) >= 80L }
    }
    val semesterChapters = remember(selectedSemester) {
        CurriculumData.bySemester(selectedSemester)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard(
                containerColor = SurfaceWhite,
                borderColor = EmeraldPrimary.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (role == AppRole.STUDENT) "Lộ trình chinh phục Toán 6" else "Theo dõi tiến độ cả năm (9 chương)",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "SGK Kết nối tri thức với cuộc sống · Đã vững $completedChapters/9 chương",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    StatusPill(
                        label = "$totalMasteryPercent%",
                        textColor = EmeraldPrimary,
                        backgroundColor = EmeraldContainer
                    )
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (totalMasteryPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = EmeraldPrimary,
                    trackColor = SurfaceVariantLight
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusPill(
                        label = "${profile.totalExp} EXP tích lũy",
                        textColor = ExpGold,
                        backgroundColor = ExpGoldBg
                    )
                    StatusPill(
                        label = if (role == AppRole.MENTOR) "Góc Người kèm: Bấm chương để xem mẹo dạy" else "Mỗi chương có Game 15s + AI tạo đề",
                        textColor = InkSecondary,
                        backgroundColor = SurfaceVariantLight
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedSemester == 1,
                    onClick = { selectedSemester = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("semester_hk1_chip"),
                    label = {
                        Text(
                            "Học kì I (Chương I–V)",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
                FilterChip(
                    selected = selectedSemester == 2,
                    onClick = { selectedSemester = 2 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("semester_hk2_chip"),
                    label = {
                        Text(
                            "Học kì II (Chương VI–IX)",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }

        items(semesterChapters, key = { it.id }) { chapter ->
            ChapterRoadmapCard(
                chapter = chapter,
                progress = progressMap[chapter.id],
                onClick = { activeChapterId = chapter.id }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChapterRoadmapCard(
    chapter: MathChapter,
    progress: ChapterProgressDoc?,
    onClick: () -> Unit
) {
    val mastery = (progress?.masteryPercent ?: 0L).toInt()
    val (statusText, statusColor, statusBg) = when {
        mastery >= 80 -> Triple("Vững ($mastery%)", StatusMasteryGreen, StatusMasteryBg)
        mastery >= 50 -> Triple("Củng cố ($mastery%)", StatusReviewAmber, StatusReviewBg)
        mastery > 0 -> Triple("Cần ôn ($mastery%)", StatusGapRed, StatusGapBg)
        else -> Triple("Chưa học", InkSecondary, SurfaceVariantLight)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderHairline),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = chapter.romanNumeral,
                    textColor = EmeraldPrimary,
                    backgroundColor = EmeraldContainer
                )
                StatusPill(
                    label = statusText,
                    textColor = statusColor,
                    backgroundColor = statusBg
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = chapter.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (mastery / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = statusColor,
                trackColor = SurfaceVariantLight
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (progress?.videoMastered == true) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            tint = if (progress?.videoMastered == true) EmeraldPrimary else InkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (progress?.videoMastered == true) "Đã hiểu video" else "Video bài giảng",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = ExpGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Kỷ lục 15s: ${progress?.bestSpeedScore ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Vào học",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Mở ${chapter.romanNumeral}",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
