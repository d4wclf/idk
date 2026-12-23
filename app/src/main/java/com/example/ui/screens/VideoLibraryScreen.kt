package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CurriculumData
import com.example.data.VideoTopicsData
import com.example.model.VerifiedYoutubeVideo
import com.example.model.VideoLessonTopic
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
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyTertiary
import com.example.ui.theme.StatusMasteryBg
import com.example.ui.theme.StatusMasteryGreen
import com.example.ui.theme.StatusReviewAmber
import com.example.ui.theme.StatusReviewBg
import com.example.ui.theme.SurfaceVariantLight
import com.example.viewmodel.Toan6ViewModel

@Composable
fun VideoLibraryScreen(
    viewModel: Toan6ViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initialFilterChapter by viewModel.videoFilterChapterId.collectAsStateWithLifecycle()
    val progressMap by viewModel.chaptersProgress.collectAsStateWithLifecycle()
    val verifiedVideosMap by viewModel.verifiedVideosByTopic.collectAsStateWithLifecycle()
    val notesMap by viewModel.videoSearchNotes.collectAsStateWithLifecycle()
    val loadingTopicId by viewModel.videoLoadingTopicId.collectAsStateWithLifecycle()
    val errorMsg by viewModel.videoError.collectAsStateWithLifecycle()

    var selectedSemester by remember { mutableIntStateOf(0) } // 0 = All, 1 = HKI, 2 = HKII
    var selectedChapter by remember { mutableIntStateOf(0) } // 0 = All, 1..9
    var selectedRiskTag by remember { mutableStateOf(VideoTopicsData.riskTags.first()) }
    var expandedQuizTopicId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialFilterChapter) {
        if (initialFilterChapter != null) {
            selectedChapter = initialFilterChapter!!
            selectedSemester = if (initialFilterChapter!! <= 5) 1 else 2
            selectedRiskTag = VideoTopicsData.riskTags.first()
            viewModel.clearVideoFilterChapter()
        }
    }

    val filteredTopics = remember(selectedSemester, selectedChapter, selectedRiskTag) {
        VideoTopicsData.topics.filter { topic ->
            (selectedSemester == 0 || topic.semester == selectedSemester) &&
                (selectedChapter == 0 || topic.chapterId == selectedChapter) &&
                (selectedRiskTag == VideoTopicsData.riskTags.first() || topic.riskTag == selectedRiskTag)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                SectionHeader(
                    title = "Thư viện Video Thầy Cô YouTube",
                    subtitle = "Tra cứu video thật bằng Google Search Grounding (Thầy Liêm, VietJack, Thầy Lê Ngọc Diên...)",
                    icon = Icons.Rounded.OndemandVideo
                )
                Spacer(Modifier.height(10.dp))
                // Semester Filter
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Cả năm", 1 to "Học kì I", 2 to "Học kì II").forEach { (sem, label) ->
                        FilterChip(
                            selected = selectedSemester == sem,
                            onClick = {
                                selectedSemester = sem
                                if (sem == 1 && selectedChapter > 5) selectedChapter = 0
                                if (sem == 2 && selectedChapter in 1..5) selectedChapter = 0
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                // Chapter Filter
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedChapter == 0,
                        onClick = { selectedChapter = 0 },
                        label = { Text("Tất cả 9 chương") }
                    )
                    CurriculumData.allChapters
                        .filter { selectedSemester == 0 || it.semester == selectedSemester }
                        .forEach { ch ->
                            FilterChip(
                                selected = selectedChapter == ch.id,
                                onClick = { selectedChapter = ch.id },
                                label = { Text(ch.romanNumeral) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = EmeraldPrimary
                                )
                            )
                        }
                }
                Spacer(Modifier.height(6.dp))
                // High-Risk Topic Tags
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoTopicsData.riskTags.forEach { tag ->
                        FilterChip(
                            selected = selectedRiskTag == tag,
                            onClick = { selectedRiskTag = tag },
                            label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusReviewBg,
                                selectedLabelColor = StatusReviewAmber
                            )
                        )
                    }
                }
            }
        }

        if (!errorMsg.isNullOrBlank()) {
            item {
                FriendlyErrorCard(message = errorMsg!!)
            }
        }

        items(filteredTopics, key = { it.id }) { topic ->
            val chapter = CurriculumData.byId(topic.chapterId)
            val mastered = progressMap[topic.chapterId]?.videoMastered == true
            val verifiedVideos = verifiedVideosMap[topic.id]
            val searchNote = notesMap[topic.id]
            val isLoading = loadingTopicId == topic.id

            VideoTopicCard(
                topic = topic,
                chapterLabel = "${chapter.romanNumeral} · ${chapter.title}",
                mastered = mastered,
                verifiedVideos = verifiedVideos,
                searchNote = searchNote,
                isLoading = isLoading,
                quizExpanded = expandedQuizTopicId == topic.id,
                onToggleQuiz = {
                    expandedQuizTopicId = if (expandedQuizTopicId == topic.id) null else topic.id
                },
                onSearchRealVideos = { viewModel.searchYoutubeVideos(topic) },
                onOpenUrl = { url ->
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                onPassedAllThree = { viewModel.markVideoTopicUnderstood(topic) }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun VideoTopicCard(
    topic: VideoLessonTopic,
    chapterLabel: String,
    mastered: Boolean,
    verifiedVideos: List<VerifiedYoutubeVideo>?,
    searchNote: String?,
    isLoading: Boolean,
    quizExpanded: Boolean,
    onToggleQuiz: () -> Unit,
    onSearchRealVideos: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onPassedAllThree: () -> Unit
) {
    val fallbackYoutubeSearchUrl = remember(topic.searchQuery) {
        "https://www.youtube.com/results?search_query=" + Uri.encode(topic.searchQuery)
    }
    val quizSelections = remember(topic.id) { mutableStateMapOf<String, Int>() }
    var awarded by remember(topic.id) { mutableStateOf(mastered) }

    EditorialCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                label = "Dạng dễ mất điểm: ${topic.riskTag}",
                textColor = StatusReviewAmber,
                backgroundColor = StatusReviewBg
            )
            if (mastered || awarded) {
                StatusPill(
                    label = "Đã hiểu bài ✓",
                    textColor = StatusMasteryGreen,
                    backgroundColor = StatusMasteryBg
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = chapterLabel,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )

        Spacer(Modifier.height(12.dp))

        // Action 1: Search Real Teacher Videos via Gemini Google Search Grounding
        Button(
            onClick = onSearchRealVideos,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("find_video_${topic.id}"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Tìm video thầy cô giảng bài này (Google Search)")
        }

        Spacer(Modifier.height(8.dp))

        // Always-available fallback YouTube search button
        OutlinedButton(
            onClick = { onOpenUrl(fallbackYoutubeSearchUrl) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Mở danh sách bài giảng trên YouTube", color = InkPrimary)
        }

        if (isLoading) {
            Spacer(Modifier.height(10.dp))
            AiLoadingCard("Đang tra cứu video YouTube thật của các thầy cô uy tín qua Google Search...")
        }

        // Render ONLY verified real YouTube URLs extracted from grounding
        if (!verifiedVideos.isNullOrEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Video YouTube đã xác thực từ Google Search:",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            verifiedVideos.forEach { video ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = StatusMasteryBg,
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = video.channelName,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onOpenUrl(video.watchUrl) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Mở xem ngay trên YouTube")
                        }
                    }
                }
            }
        } else if (!searchNote.isNullOrBlank() && !isLoading) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = SurfaceVariantLight,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                MathText(
                    text = searchNote.take(450),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // 3 Key Notes to Copy into Notebook
        Spacer(Modifier.height(14.dp))
        Surface(
            color = SkyContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SkyTertiary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = SkyTertiary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Tóm tắt 3 ý chính cần chép vào vở",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                topic.keyNotes.forEachIndexed { i, note ->
                    MathText(
                        text = "${i + 1}. $note",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        // 3-Question Quick Check Quiz
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onToggleQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("toggle_video_quiz_${topic.id}"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldPrimary)
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (quizExpanded) "Ẩn 3 câu kiểm tra nhanh" else "Làm 3 câu kiểm tra nhanh sau khi xem (+30 EXP)",
                color = EmeraldPrimary
            )
        }

        if (quizExpanded) {
            Spacer(Modifier.height(10.dp))
            topic.quickQuiz.forEachIndexed { idx, q ->
                PracticeQuestionCard(
                    index = idx + 1,
                    question = q,
                    selectedIndex = quizSelections[q.id],
                    onSelect = { optIdx ->
                        if (quizSelections[q.id] == null) {
                            quizSelections[q.id] = optIdx
                            val allCorrect = topic.quickQuiz.all { item ->
                                quizSelections[item.id] == item.correctIndex
                            }
                            if (allCorrect && !awarded) {
                                awarded = true
                                onPassedAllThree()
                            }
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
