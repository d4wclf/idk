package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppRole(val label: String) {
    STUDENT("Học sinh"),
    MENTOR("Người kèm");

    companion object {
        fun fromRaw(raw: String?): AppRole =
            entries.firstOrNull { it.name == raw } ?: STUDENT
    }
}

enum class MainTab(val route: String, val label: String) {
    ROADMAP("roadmap", "Lộ trình"),
    VIDEOS("videos", "Video"),
    ANALYTICS("analytics", "Đề tỉnh"),
    EXAM_ROOM("exam_room", "Phòng thi"),
    AI_TUTOR("ai_tutor", "Gia sư AI")
}

enum class QuestionLevel(val label: String) {
    NHAN_BIET("Nhận biết"),
    THONG_HIEU("Thông hiểu"),
    VAN_DUNG("Vận dụng");

    companion object {
        fun fromRaw(raw: String?): QuestionLevel =
            entries.firstOrNull { it.name == raw || it.label.equals(raw, ignoreCase = true) } ?: THONG_HIEU
    }
}

enum class VisualizerKind {
    NONE,
    NUMBER_LINE,
    SYMMETRY_BOARD,
    FRACTION_BAR,
    ANGLE_PROTRACTOR
}

enum class GeometryDiagramType {
    NONE,
    RECTANGLE_WALKWAY,
    TILED_COURTYARD,
    SEGMENT_MIDPOINT,
    TRAPEZOID_GARDEN
}

data class PracticeQuestion(
    val id: String,
    val chapterId: Int,
    val level: QuestionLevel,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val skillTag: String = ""
)

data class SpeedQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class VideoLessonTopic(
    val id: String,
    val semester: Int,
    val chapterId: Int,
    val title: String,
    val riskTag: String,
    val searchQuery: String,
    val keyNotes: List<String>,
    val quickQuiz: List<PracticeQuestion>
)

data class VerifiedYoutubeVideo(
    val title: String,
    val channelName: String,
    val watchUrl: String,
    val summary: String,
    val verifiedFromGrounding: Boolean
)

data class MathChapter(
    val id: Int,
    val romanNumeral: String,
    val semester: Int, // 1 = HKI, 2 = HKII
    val title: String,
    val subtitle: String,
    val keyTopics: List<String>,
    val coreTheory: List<String>,
    val memoryTricks: List<String>,
    val visualizerKind: VisualizerKind,
    val videoSearchQuery: String,
    val practiceQuestions: List<PracticeQuestion>,
    val speedQuestions: List<SpeedQuestion>
)

data class ExamMcqQuestion(
    val number: Int,
    val chapterId: Int,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val points: Double = 0.25,
    val explanation: String
)

data class ExamEssayProblem(
    val number: Int,
    val chapterId: Int,
    val title: String,
    val prompt: String,
    val maxPoints: Double,
    val modelSolution: String,
    val rubricSteps: List<String>,
    val diagramType: GeometryDiagramType = GeometryDiagramType.NONE,
    val diagramCaption: String = ""
)

data class MathExam(
    val id: String,
    val title: String,
    val period: String,
    val provinceStyle: String,
    val durationMinutes: Int,
    val levelLabel: String,
    val mcqQuestions: List<ExamMcqQuestion>,
    val essayProblems: List<ExamEssayProblem>
)

data class EssayGradeItem(
    val problemNumber: Int,
    val aiScore: Double,
    val manualDelta: Double = 0.0,
    val maxPoints: Double,
    val correctSteps: List<String>,
    val mistakeHighlights: List<String>,
    val studentSummary: String,
    val advice: String
) {
    val finalScore: Double
        get() = (aiScore + manualDelta).coerceIn(0.0, maxPoints)
}

data class ExamGradeReport(
    val examId: String,
    val examTitle: String,
    val mcqScore: Double,
    val mcqMax: Double,
    val essayItems: List<EssayGradeItem>,
    val detectedWeaknesses: List<Pair<Int, String>>, // chapterId to weakness description
    val overallFeedback: String
) {
    val essayScore: Double get() = essayItems.sumOf { it.finalScore }
    val essayMax: Double get() = essayItems.sumOf { it.maxPoints }
    val totalScore: Double get() = mcqScore + essayScore
    val totalMax: Double get() = mcqMax + essayMax
}

data class ProvincialExamAnalysis(
    val sourceLabel: String,
    val matrixSummary: List<String>,
    val levelBreakdown: List<Pair<String, Int>>, // NB, TH, VD, VDC percentages
    val priorityTopics: List<String>,
    val trapsToAvoid: List<String>,
    val studyRecommendation: String
)

data class RemedialStage(
    val stageTitle: String,
    val durationMinutes: Int,
    val activityScript: String,
    val mentorTip: String
)

data class RemedialLessonPlan(
    val title: String,
    val totalMinutes: Int,
    val topGaps: List<String>,
    val recommendedChapterIds: List<Int>,
    val stages: List<RemedialStage>,
    val drillQuestions: List<PracticeQuestion>
)

data class TutorChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String
)

// ==================== FIRESTORE MODELS ====================
// No `is`-prefixed Booleans; all properties have default values; @Keep + @IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val displayName: String = "",
    val role: String = AppRole.STUDENT.name,
    val totalExp: Long = 0L,
    val streakDays: Long = 1L,
    val mentorPinHash: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChapterProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: Long = 1L,
    val masteryPercent: Long = 0L,
    val practiceCorrect: Long = 0L,
    val practiceAttempted: Long = 0L,
    val videoMastered: Boolean = false,
    val bestSpeedScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttemptDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val mcqScore: Double = 0.0,
    val essayScore: Double = 0.0,
    val totalScore: Double = 0.0,
    val maxScore: Double = 10.0,
    val feedbackSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WeaknessDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: Long = 1L,
    val topicLabel: String = "",
    val errorDetail: String = "",
    val priorityLevel: String = "HIGH", // HIGH, MEDIUM, RESOLVED
    val resolved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
