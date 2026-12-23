package com.example.service

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AppRole
import com.example.model.EssayGradeItem
import com.example.model.ExamEssayProblem
import com.example.model.ExamMcqQuestion
import com.example.model.GeometryDiagramType
import com.example.model.MathChapter
import com.example.model.MathExam
import com.example.model.PracticeQuestion
import com.example.model.ProvincialExamAnalysis
import com.example.model.QuestionLevel
import com.example.model.RemedialLessonPlan
import com.example.model.RemedialStage
import com.example.model.TutorChatMessage
import com.example.model.VerifiedYoutubeVideo
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "Toan6GeminiAI"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

private val YOUTUBE_WATCH_REGEX = Regex("""https?://(?:www\.|m\.)?youtube\.com/watch\?v=([A-Za-z0-9_-]{11})""")
private val YOUTUBE_SHORT_REGEX = Regex("""https?://youtu\.be/([A-Za-z0-9_-]{11})""")

class GeminiAiService {
    private val mathSystemInstruction = content {
        text(
            "Bạn là chuyên gia Toán THCS Việt Nam am hiểu tuyệt đối bộ SGK Toán 6 Kết nối tri thức với cuộc sống. " +
                "QUY TẮC BẮT BUỘC: Luôn viết tiếng Việt tự nhiên, dễ hiểu với học sinh lớp 6; " +
                "dùng ký hiệu toán học Unicode chuẩn (·, :, ℕ, ℕ*, ℤ, ∈, ∉, ≤, ≥, ≠, °, ², ³, ƯCLN, BCNN, phân số dạng a/b). " +
                "TUYỆT ĐỐI KHÔNG xuất chuỗi LaTeX thô như \\frac, \\cdot, \\mathbb, ^2 hay dấu $$. " +
                "Kiểm tra lại mọi phép tính âm/dương, thứ tự phép tính, đơn vị đo để đảm bảo chính xác 100%."
        )
    }

    // ---- Schemas ----
    private val extraQuestionsSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "level" to Schema.enumeration(listOf("NHAN_BIET", "THONG_HIEU", "VAN_DUNG")),
                        "prompt" to Schema.string("Câu hỏi Toán 6 chuẩn Unicode"),
                        "options" to Schema.array(Schema.string("Đáp án"), "Đúng 4 lựa chọn A, B, C, D"),
                        "correctIndex" to Schema.integer("Chỉ số đáp án đúng từ 0 đến 3"),
                        "explanation" to Schema.string("Giải thích ngắn gọn từng bước"),
                        "skillTag" to Schema.string("Tên dạng bài ngắn")
                    )
                ),
                description = "Danh sách 5 câu hỏi luyện tập mới"
            )
        )
    )

    private val examAnalysisSchema = Schema.obj(
        properties = mapOf(
            "sourceLabel" to Schema.string("Tên tỉnh/đề được phân tích"),
            "matrixSummary" to Schema.array(Schema.string(), "Tóm tắt ma trận điểm theo từng chương"),
            "nbPercent" to Schema.integer("Phần trăm Nhận biết"),
            "thPercent" to Schema.integer("Phần trăm Thông hiểu"),
            "vdPercent" to Schema.integer("Phần trăm Vận dụng"),
            "vdcPercent" to Schema.integer("Phần trăm Vận dụng cao"),
            "priorityTopics" to Schema.array(Schema.string(), "Các dạng bài trọng tâm phải ôn kỹ nhất"),
            "trapsToAvoid" to Schema.array(Schema.string(), "Bẫy dễ mất điểm trong đề này"),
            "studyRecommendation" to Schema.string("Lời khuyên ôn tập cụ thể cho phụ huynh/người kèm")
        )
    )

    private val generatedExamSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Tiêu đề đề thi"),
            "durationMinutes" to Schema.integer("Thời gian làm bài (phút)"),
            "mcqQuestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "chapterId" to Schema.integer("Số chương 1..9"),
                        "prompt" to Schema.string(),
                        "options" to Schema.array(Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "explanation" to Schema.string()
                    )
                ),
                description = "8 câu trắc nghiệm (mỗi câu 0,25 hoặc 0,375 điểm)"
            ),
            "essayProblems" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "chapterId" to Schema.integer("Số chương 1..9"),
                        "title" to Schema.string(),
                        "prompt" to Schema.string(),
                        "maxPoints" to Schema.double(),
                        "modelSolution" to Schema.string("Lời giải chuẩn đầy đủ"),
                        "rubricSteps" to Schema.array(Schema.string(), "Biểu điểm chi tiết 0,25đ")
                    )
                ),
                description = "4 bài tự luận chuẩn đề thi"
            )
        )
    )

    private val essayGradingSchema = Schema.obj(
        properties = mapOf(
            "overallFeedback" to Schema.string("Nhận xét tổng quan ngắn gọn, khích lệ và đúng trọng tâm"),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "problemNumber" to Schema.integer("Số thứ tự bài tự luận"),
                        "aiScore" to Schema.double("Điểm chấm làm tròn bội số 0.25"),
                        "correctSteps" to Schema.array(Schema.string(), "Các bước học sinh làm đúng"),
                        "mistakeHighlights" to Schema.array(Schema.string(), "Lỗi sai cụ thể cần sửa"),
                        "studentSummary" to Schema.string("Tóm tắt những gì đọc được từ bài làm/ảnh viết tay"),
                        "advice" to Schema.string("Gợi ý cách sửa để đạt điểm tối đa")
                    )
                )
            ),
            "detectedWeaknesses" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "chapterId" to Schema.integer("Số chương 1..9"),
                        "topicLabel" to Schema.string("Tên dạng bài hổng ngắn"),
                        "errorDetail" to Schema.string("Mô tả lỗ hổng cụ thể")
                    )
                )
            )
        )
    )

    private val remedialPlanSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Tiêu đề buổi dạy bù"),
            "totalMinutes" to Schema.integer("Tổng thời lượng 30 đến 45 phút"),
            "topGaps" to Schema.array(Schema.string(), "Top 3 lỗ hổng cần vá ngay"),
            "recommendedChapterIds" to Schema.array(Schema.integer(), "Mã chương 1..9 tương ứng"),
            "stages" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "stageTitle" to Schema.string("Tên chặng"),
                        "durationMinutes" to Schema.integer("Số phút"),
                        "activityScript" to Schema.string("Kịch bản tương tác vừa học vừa chơi cho anh/chị/phụ huynh"),
                        "mentorTip" to Schema.string("Mẹo sư phạm nhỏ")
                    )
                )
            ),
            "drillQuestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "chapterId" to Schema.integer(),
                        "level" to Schema.enumeration(listOf("NHAN_BIET", "THONG_HIEU", "VAN_DUNG")),
                        "prompt" to Schema.string(),
                        "options" to Schema.array(Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "explanation" to Schema.string(),
                        "skillTag" to Schema.string()
                    )
                ),
                description = "4 bài tập vá lỗ hổng từ dễ đến chuẩn đề thi"
            )
        )
    )

    // ---- Lazy Model Builders ----
    private fun jsonModel(modelName: String, level: ThinkingLevel, schema: Schema, maxTokens: Int = 4096): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = mathSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = mathSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    private val fallbackChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = mathSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
    }

    private val primarySearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = mathSystemInstruction,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    private val fallbackSearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = mathSystemInstruction,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
    }

    private val primaryQuestionsModel by lazy { jsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, extraQuestionsSchema, 4096) }
    private val fallbackQuestionsModel by lazy { jsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, extraQuestionsSchema, 4096) }

    private val primaryAnalysisModel by lazy { jsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, examAnalysisSchema, 4096) }
    private val fallbackAnalysisModel by lazy { jsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, examAnalysisSchema, 4096) }

    private val primaryExamGenModel by lazy { jsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, generatedExamSchema, 8192) }
    private val fallbackExamGenModel by lazy { jsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, generatedExamSchema, 8192) }

    private val primaryGradingModel by lazy { jsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, essayGradingSchema, 6144) }
    private val fallbackGradingModel by lazy { jsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, essayGradingSchema, 6144) }

    private val primaryRemedialModel by lazy { jsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, remedialPlanSchema, 6144) }
    private val fallbackRemedialModel by lazy { jsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, remedialPlanSchema, 6144) }

    // ---- Failover Helper ----
    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out; failing over to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient error; failing over to $FALLBACK_MODEL_NAME", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        input: Content
    ): JSONObject {
        val raw = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(input).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        if (raw.isBlank()) throw IllegalStateException("AI không trả về dữ liệu JSON.")
        return JSONObject(raw)
    }

    // ---- 1. Generate 5 Extra Chapter Practice Questions ----
    suspend fun generateExtraChapterQuestions(chapter: MathChapter): List<PracticeQuestion> {
        val prompt = content {
            text(
                "Hãy tạo đúng 5 câu hỏi trắc nghiệm Toán 6 mới (không trùng các câu cơ bản quá đơn giản) " +
                    "thuộc ${chapter.romanNumeral}: ${chapter.title} (SGK Toán 6 Kết nối tri thức). " +
                    "Phân bổ: 1 câu NHAN_BIET, 2 câu THONG_HIEU, 2 câu VAN_DUNG. " +
                    "Mỗi câu có đúng 4 đáp án ngắn gọn, kiểm tra kỹ phép tính chính xác 100%, không dùng LaTeX thô."
            )
        }
        val json = streamJson(primaryQuestionsModel, fallbackQuestionsModel, prompt)
        val arr = json.getJSONArray("questions")
        val result = mutableListOf<PracticeQuestion>()
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            val optsArr = item.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
            if (opts.size >= 4) {
                result.add(
                    PracticeQuestion(
                        id = "ai_c${chapter.id}_${System.currentTimeMillis()}_$i",
                        chapterId = chapter.id,
                        level = QuestionLevel.fromRaw(item.optString("level")),
                        prompt = item.getString("prompt"),
                        options = opts.take(4),
                        correctIndex = item.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanation = item.optString("explanation", ""),
                        skillTag = item.optString("skillTag", chapter.title)
                    )
                )
            }
        }
        return result
    }

    // ---- 2. Google Search Grounding for Real YouTube Teacher Videos (ZERO Fabrication) ----
    suspend fun searchVerifiedYoutubeVideos(
        topicTitle: String,
        chapterTitle: String,
        searchQuery: String
    ): Pair<List<VerifiedYoutubeVideo>, String> {
        val queryPrompt = content {
            text(
                "Dùng Google Search tìm video bài giảng YouTube THẬT dạy Toán 6 Kết nối tri thức với cuộc sống " +
                    "về chủ đề: \"$topicTitle\" ($chapterTitle). " +
                    "Ưu tiên các kênh giáo viên uy tín tại Việt Nam: Thầy Liêm, VietJack (Cô Vương Thị Hạnh), " +
                    "Thầy Lê Ngọc Diên, Thầy Giang - Học Toán Không Khó, Tuyensinh247. " +
                    "Trả về tóm tắt ngắn gọn 2–3 video tìm thấy kèm đúng tên bài, tên kênh và URL youtube.com/watch?v=... thật từ kết quả tìm kiếm. " +
                    "TUYỆT ĐỐI KHÔNG tự bịa bất kỳ link hay Video ID nào nếu không thấy trong kết quả tìm kiếm."
            )
        }

        val response = runWithFallback(primarySearchModel, fallbackSearchModel) { model ->
            model.generateContent(queryPrompt)
        }

        val text = response.text.orEmpty()
        val verifiedMap = linkedMapOf<String, VerifiedYoutubeVideo>()

        // 1. Extract grounded YouTube URLs directly from Google Search grounding metadata
        val candidate = response.candidates.firstOrNull()
        val groundingChunks = candidate?.groundingMetadata?.groundingChunks.orEmpty()
        for (chunk in groundingChunks) {
            val web = chunk.web ?: continue
            val uri = web.uri ?: continue
            val title = web.title?.ifBlank { topicTitle } ?: topicTitle
            val videoId = extractYoutubeVideoId(uri)
            if (videoId != null) {
                val canonicalUrl = "https://www.youtube.com/watch?v=$videoId"
                verifiedMap.putIfAbsent(
                    videoId,
                    VerifiedYoutubeVideo(
                        title = title,
                        channelName = detectTeacherChannel(title),
                        watchUrl = canonicalUrl,
                        summary = "Link YouTube xác thực trực tiếp từ Google Search Grounding.",
                        verifiedFromGrounding = true
                    )
                )
            }
        }

        // 2. Only if grounding metadata carried a YouTube search/watch context, inspect grounded URLs in text
        if (verifiedMap.isEmpty() && groundingChunks.isNotEmpty()) {
            val allMatches = YOUTUBE_WATCH_REGEX.findAll(text).map { it.groupValues[1] } +
                YOUTUBE_SHORT_REGEX.findAll(text).map { it.groupValues[1] }
            for (videoId in allMatches.distinct().take(3)) {
                val url = "https://www.youtube.com/watch?v=$videoId"
                verifiedMap.putIfAbsent(
                    videoId,
                    VerifiedYoutubeVideo(
                        title = "Bài giảng: $topicTitle",
                        channelName = "Kênh giáo viên Toán 6 (Google Search)",
                        watchUrl = url,
                        summary = "Tìm thấy qua Google Search Grounding cho $searchQuery.",
                        verifiedFromGrounding = true
                    )
                )
            }
        }

        return verifiedMap.values.toList() to text
    }

    private fun extractYoutubeVideoId(url: String): String? {
        YOUTUBE_WATCH_REGEX.find(url)?.let { return it.groupValues[1] }
        YOUTUBE_SHORT_REGEX.find(url)?.let { return it.groupValues[1] }
        return null
    }

    private fun detectTeacherChannel(title: String): String {
        val lower = title.lowercase()
        return when {
            "vietjack" in lower || "hạnh" in lower -> "VietJack — Cô Vương Thị Hạnh"
            "liêm" in lower -> "Thầy Liêm — Toán 6"
            "diên" in lower -> "Thầy Lê Ngọc Diên"
            "giang" in lower -> "Thầy Giang — Học Toán Không Khó"
            "tuyensinh247" in lower -> "Tuyensinh247"
            else -> "Giáo viên Toán 6 (YouTube)"
        }
    }

    // ---- 3. Analyze Provincial Exam (Text + Optional Photos) ----
    suspend fun analyzeProvincialExam(
        provinceOrSchool: String,
        pastedExamText: String,
        examBitmaps: List<Bitmap>
    ): ProvincialExamAnalysis {
        val prompt = content {
            text(
                "Hãy phân tích kỹ cấu trúc đề thi Toán 6 Kết nối tri thức dựa trên thông tin sau:\n" +
                    "- Tỉnh/Huyện/Trường mục tiêu: ${provinceOrSchool.ifBlank { "Đề kiểm tra học kì Toán 6" }}\n" +
                    (if (pastedExamText.isNotBlank()) "- Nội dung đề thi dán vào:\n$pastedExamText\n" else "") +
                    (if (examBitmaps.isNotEmpty()) "- Kèm theo ${examBitmaps.size} ảnh chụp đề thi thật bên dưới.\n" else "") +
                    "Hãy mổ xẻ ma trận điểm theo từng chương (1–9), tỉ lệ 4 mức độ Nhận biết / Thông hiểu / Vận dụng / Vận dụng cao (tổng 100%), " +
                    "chỉ rõ các dạng bài học sinh dễ mất điểm và lời khuyên ôn tập sát thực tế cho Người kèm."
            )
            examBitmaps.take(3).forEach { bmp -> image(bmp) }
        }
        val json = streamJson(primaryAnalysisModel, fallbackAnalysisModel, prompt)
        val matrixArr = json.getJSONArray("matrixSummary")
        val priorityArr = json.getJSONArray("priorityTopics")
        val trapsArr = json.getJSONArray("trapsToAvoid")
        return ProvincialExamAnalysis(
            sourceLabel = json.optString("sourceLabel", provinceOrSchool.ifBlank { "Đề thi Toán 6" }),
            matrixSummary = (0 until matrixArr.length()).map { matrixArr.getString(it) },
            levelBreakdown = listOf(
                "Nhận biết" to json.optInt("nbPercent", 30),
                "Thông hiểu" to json.optInt("thPercent", 35),
                "Vận dụng" to json.optInt("vdPercent", 25),
                "Vận dụng cao" to json.optInt("vdcPercent", 10)
            ),
            priorityTopics = (0 until priorityArr.length()).map { priorityArr.getString(it) },
            trapsToAvoid = (0 until trapsArr.length()).map { trapsArr.getString(it) },
            studyRecommendation = json.optString("studyRecommendation", "")
        )
    }

    // ---- 4. Generate Provincial-Style Mock Exam ----
    suspend fun generateProvincialExam(
        period: String,
        province: String,
        structureStyle: String,
        difficulty: String
    ): MathExam {
        val prompt = content {
            text(
                "Hãy biên soạn 1 đề thi thử Toán 6 Kết nối tri thức hoàn chỉnh mới, KHÔNG trùng đề mẫu có sẵn:\n" +
                    "- Kỳ thi: $period\n" +
                    "- Phong cách tỉnh/thành: $province\n" +
                    "- Cấu trúc: $structureStyle\n" +
                    "- Mức độ mục tiêu: $difficulty\n" +
                    "Tạo đúng 8 câu Trắc nghiệm (mỗi câu 0,375đ → tổng 3,0đ) và 4 bài Tự luận (tổng 7,0đ: 1,5đ; 1,5đ; 2,0đ; 2,0đ hoặc phân bổ tổng đúng 7,0đ). " +
                    "Tự kiểm tra lại từng phép tính trước khi xuất để đảm bảo chính xác tuyệt đối 100%. Không dùng LaTeX thô."
            )
        }
        val json = streamJson(primaryExamGenModel, fallbackExamGenModel, prompt)
        val mcqArr = json.getJSONArray("mcqQuestions")
        val mcqCount = mcqArr.length().coerceAtLeast(1)
        val pointsPerMcq = 3.0 / mcqCount
        val mcqs = (0 until mcqArr.length()).map { idx ->
            val o = mcqArr.getJSONObject(idx)
            val optsArr = o.getJSONArray("options")
            ExamMcqQuestion(
                number = idx + 1,
                chapterId = o.optInt("chapterId", 1).coerceIn(1, 9),
                prompt = o.getString("prompt"),
                options = (0 until optsArr.length()).map { optsArr.getString(it) }.take(4),
                correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                points = pointsPerMcq,
                explanation = o.optString("explanation", "")
            )
        }
        val essayArr = json.getJSONArray("essayProblems")
        val essays = (0 until essayArr.length()).map { idx ->
            val o = essayArr.getJSONObject(idx)
            val rubricArr = o.getJSONArray("rubricSteps")
            ExamEssayProblem(
                number = idx + 1,
                chapterId = o.optInt("chapterId", 3).coerceIn(1, 9),
                title = o.optString("title", "Bài ${idx + 1}"),
                prompt = o.getString("prompt"),
                maxPoints = o.optDouble("maxPoints", 1.75).coerceIn(0.5, 4.0),
                modelSolution = o.optString("modelSolution", ""),
                rubricSteps = (0 until rubricArr.length()).map { rubricArr.getString(it) },
                diagramType = GeometryDiagramType.NONE
            )
        }
        return MathExam(
            id = "ai_exam_${System.currentTimeMillis()}",
            title = json.optString("title", "Đề AI $period — $province"),
            period = period,
            provinceStyle = province,
            durationMinutes = json.optInt("durationMinutes", 90).coerceIn(45, 120),
            levelLabel = difficulty,
            mcqQuestions = mcqs,
            essayProblems = essays
        )
    }

    // ---- 5. Multimodal Vision Grading of Typed + Handwritten Essay Papers ----
    suspend fun gradeExamEssaysMultimodal(
        exam: MathExam,
        typedAnswers: Map<Int, String>,
        handwrittenBitmaps: List<Bitmap>
    ): Triple<List<EssayGradeItem>, List<Triple<Int, String, String>>, String> {
        val problemsSpec = buildString {
            exam.essayProblems.forEach { p ->
                append("Bài ${p.number} (Chương ${p.chapterId}, tối đa ${p.maxPoints}đ):\n")
                append("Đề bài: ${p.prompt}\n")
                append("Đáp án chuẩn: ${p.modelSolution}\n")
                append("Biểu điểm: ${p.rubricSteps.joinToString(" | ")}\n")
                val typed = typedAnswers[p.number].orEmpty().trim()
                append("Bài làm gõ chữ của học sinh: ${typed.ifBlank { "(Học sinh không gõ, hãy đọc ảnh bài viết tay nếu có)" }}\n\n")
            }
        }

        val prompt = content {
            text(
                "Bạn là giáo viên chấm thi Toán 6 công tâm, chi tiết theo nấc 0,25 điểm.\n" +
                    "Hãy chấm từng bài Tự luận dưới đây dựa trên CẢ phần gõ chữ LẪN ${handwrittenBitmaps.size} ảnh chụp bài viết tay trên giấy đính kèm (nếu có).\n" +
                    "Nếu bài nào học sinh bỏ trống hoàn toàn cả chữ lẫn ảnh thì chấm 0 điểm và ghi rõ 'Chưa làm bài'.\n" +
                    "Chấm kỹ từng bước 0,25đ, chỉ rõ bước đã làm đúng, khoanh vùng lỗi sai cụ thể (ví dụ: sai dấu ngoặc, quên điều kiện x ∈ ℕ*, sót ước âm, sai đơn vị diện tích...), " +
                    "và trích xuất danh sách lỗ hổng (detectedWeaknesses) nếu bài làm chưa đạt điểm tối đa.\n\n" +
                    problemsSpec
            )
            handwrittenBitmaps.take(5).forEach { bmp -> image(bmp) }
        }

        val json = streamJson(primaryGradingModel, fallbackGradingModel, prompt)
        val overall = json.optString("overallFeedback", "Đã hoàn tất chấm bài tự luận.")
        val itemsArr = json.getJSONArray("items")
        val maxMap = exam.essayProblems.associate { it.number to it.maxPoints }

        val gradedItems = (0 until itemsArr.length()).map { i ->
            val o = itemsArr.getJSONObject(i)
            val num = o.optInt("problemNumber", i + 1)
            val maxPts = maxMap[num] ?: 1.5
            val rawScore = o.optDouble("aiScore", 0.0).coerceIn(0.0, maxPts)
            // Snap to nearest 0.25 step
            val snapped = (Math.round(rawScore * 4.0) / 4.0).coerceIn(0.0, maxPts)
            val cArr = o.getJSONArray("correctSteps")
            val mArr = o.getJSONArray("mistakeHighlights")
            EssayGradeItem(
                problemNumber = num,
                aiScore = snapped,
                manualDelta = 0.0,
                maxPoints = maxPts,
                correctSteps = (0 until cArr.length()).map { cArr.getString(it) },
                mistakeHighlights = (0 until mArr.length()).map { mArr.getString(it) },
                studentSummary = o.optString("studentSummary", ""),
                advice = o.optString("advice", "")
            )
        }

        val weakArr = json.optJSONArray("detectedWeaknesses")
        val weaknesses = mutableListOf<Triple<Int, String, String>>()
        if (weakArr != null) {
            for (i in 0 until weakArr.length()) {
                val w = weakArr.getJSONObject(i)
                weaknesses.add(
                    Triple(
                        w.optInt("chapterId", 3).coerceIn(1, 9),
                        w.optString("topicLabel", "Lỗ hổng tự luận"),
                        w.optString("errorDetail", "Cần rèn lại bước trình bày.")
                    )
                )
            }
        }
        return Triple(gradedItems, weaknesses, overall)
    }

    // ---- 6. Generate 30-45 Minute Remedial Lesson Plan ("Vừa học vừa chơi") ----
    suspend fun generateRemedialLessonPlan(
        chapterMastery: Map<Int, Int>,
        weaknessSummaries: List<String>
    ): RemedialLessonPlan {
        val masteryText = (1..9).joinToString(", ") { ch ->
            "Chương $ch: ${chapterMastery[ch] ?: 0}%"
        }
        val gapsText = if (weaknessSummaries.isEmpty()) {
            "Chưa có lỗi ghi nhận cụ thể — tập trung củng cố Quy tắc dấu ngoặc (Chương 3), Toán ƯCLN/BCNN (Chương 2) và Lát gạch/Lối đi (Chương 4)."
        } else {
            weaknessSummaries.joinToString("\n- ", prefix = "- ")
        }

        val prompt = content {
            text(
                "Hãy soạn một giáo án dạy bù 35–45 phút theo phong cách 'Vừa học vừa chơi' dành cho Người kèm (Anh/Chị/Phụ huynh) dạy kèm em lớp 6:\n" +
                    "- Năng lực hiện tại 9 chương: $masteryText\n" +
                    "- Danh sách lỗ hổng vừa phát hiện:\n$gapsText\n\n" +
                    "Yêu cầu:\n" +
                    "1. Chốt Top 3 lỗ hổng ưu tiên vá ngay.\n" +
                    "2. Chia 4 chặng ngắn hấp dẫn: Khởi động (5p) → Giảng mẹo bằng ví dụ đời thường (10p) → Chiêu 'Đổi vai bắt lỗi' để em chấm ngược lại anh/chị (10p) → Chốt thưởng EXP & tổng kết (10p).\n" +
                    "3. Tạo kèm đúng 4 bài tập trắc nghiệm vá lỗ hổng đi từ dễ đến chuẩn đề thi (chính xác toán học 100%, không dùng LaTeX thô)."
            )
        }
        val json = streamJson(primaryRemedialModel, fallbackRemedialModel, prompt)
        val topGapsArr = json.getJSONArray("topGaps")
        val chapIdsArr = json.getJSONArray("recommendedChapterIds")
        val stagesArr = json.getJSONArray("stages")
        val drillsArr = json.getJSONArray("drillQuestions")

        val stages = (0 until stagesArr.length()).map { i ->
            val s = stagesArr.getJSONObject(i)
            RemedialStage(
                stageTitle = s.getString("stageTitle"),
                durationMinutes = s.optInt("durationMinutes", 10),
                activityScript = s.getString("activityScript"),
                mentorTip = s.optString("mentorTip", "")
            )
        }
        val drills = (0 until drillsArr.length()).mapNotNull { i ->
            val d = drillsArr.getJSONObject(i)
            val optsArr = d.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
            if (opts.size >= 4) {
                PracticeQuestion(
                    id = "remedial_${System.currentTimeMillis()}_$i",
                    chapterId = d.optInt("chapterId", 3).coerceIn(1, 9),
                    level = QuestionLevel.fromRaw(d.optString("level")),
                    prompt = d.getString("prompt"),
                    options = opts.take(4),
                    correctIndex = d.optInt("correctIndex", 0).coerceIn(0, 3),
                    explanation = d.optString("explanation", ""),
                    skillTag = d.optString("skillTag", "Vá lỗ hổng")
                )
            } else null
        }

        return RemedialLessonPlan(
            title = json.optString("title", "Giáo án dạy bù Toán 6 (Vừa học vừa chơi)"),
            totalMinutes = json.optInt("totalMinutes", 35),
            topGaps = (0 until topGapsArr.length()).map { topGapsArr.getString(it) },
            recommendedChapterIds = (0 until chapIdsArr.length()).map { chapIdsArr.getInt(it).coerceIn(1, 9) }.distinct(),
            stages = stages,
            drillQuestions = drills
        )
    }

    // ---- 7. Streaming AI Tutor Chat ----
    suspend fun streamTutorReply(
        history: List<TutorChatMessage>,
        userMessage: String,
        role: AppRole,
        onDelta: (String) -> Unit
    ): String {
        val roleHint = if (role == AppRole.MENTOR) {
            "[Vai trò người hỏi: Phụ huynh / Anh chị kèm học — hãy hướng dẫn cách giảng dễ hiểu, dùng ví dụ đời thường vui nhộn đúng tâm lý học sinh lớp 6]"
        } else {
            "[Vai trò người hỏi: Học sinh lớp 6 — giải thích nhẹ nhàng, từng bước thật ngắn, khích lệ em tự làm được]"
        }
        val chatHistory = history.takeLast(8).map { msg ->
            content(if (msg.fromUser) "user" else "model") { text(msg.text) }
        }
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val sb = StringBuilder()
            chat.sendMessageStream("$roleHint\n$userMessage").collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onDelta(sb.toString())
                }
            }
            sb.toString()
        }
    }
}
