package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BuiltInExamsData
import com.example.data.CurriculumData
import com.example.model.AppRole
import com.example.model.ChapterProgressDoc
import com.example.model.ExamAttemptDoc
import com.example.model.ExamGradeReport
import com.example.model.MainTab
import com.example.model.MathChapter
import com.example.model.MathExam
import com.example.model.PracticeQuestion
import com.example.model.ProvincialExamAnalysis
import com.example.model.RemedialLessonPlan
import com.example.model.TutorChatMessage
import com.example.model.UserProfileDoc
import com.example.model.VerifiedYoutubeVideo
import com.example.model.VideoLessonTopic
import com.example.model.WeaknessDoc
import com.example.service.GeminiAiService
import com.example.service.ImageUtils
import com.example.service.MentorPinManager
import com.example.service.StudyProgressRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val VM_TAG = "Toan6ViewModel"

enum class ExamPhase {
    LOBBY,
    IN_PROGRESS,
    GRADING,
    GRADED
}

enum class PinModalMode {
    HIDDEN,
    SETUP_NEW,
    VERIFY_UNLOCK,
    CHANGE_PIN,
    FORGOT_PIN_REAUTH
}

data class PinModalState(
    val mode: PinModalMode = PinModalMode.HIDDEN,
    val errorMessage: String? = null,
    val shakeNonce: Int = 0,
    val lockoutSecondsRemaining: Int = 0,
    val isSaving: Boolean = false
)

data class ExamSessionState(
    val activeExam: MathExam? = null,
    val phase: ExamPhase = ExamPhase.LOBBY,
    val remainingSeconds: Int = 90 * 60,
    val mcqSelections: Map<Int, Int> = emptyMap(),
    val essayTypedAnswers: Map<Int, String> = emptyMap(),
    val uploadedPhotoUris: List<Uri> = emptyList(),
    val gradeReport: ExamGradeReport? = null,
    val savedAttemptId: String? = null,
    val gradingError: String? = null
)

class Toan6ViewModel(
    private val userId: String,
    private val displayName: String,
    val userEmail: String,
    private val repository: StudyProgressRepository,
    private val aiService: GeminiAiService,
    private val pinManager: MentorPinManager
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(MainTab.ROADMAP)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _videoFilterChapterId = MutableStateFlow<Int?>(null)
    val videoFilterChapterId: StateFlow<Int?> = _videoFilterChapterId.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // ---- Session-Only Role & PIN Security State (SAFE DEFAULT: ALWAYS STUDENT) ----
    private val _activeRole = MutableStateFlow(AppRole.STUDENT)
    val activeRole: StateFlow<AppRole> = _activeRole.asStateFlow()

    private val _isPinSessionVerified = MutableStateFlow(false)
    val isPinSessionVerified: StateFlow<Boolean> = _isPinSessionVerified.asStateFlow()

    val isMentorAuthorized: StateFlow<Boolean> = combine(_activeRole, _isPinSessionVerified) { role, verified ->
        role == AppRole.MENTOR && verified
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )

    private val _pinModalState = MutableStateFlow(
        PinModalState(lockoutSecondsRemaining = pinManager.getRemainingLockoutSeconds(userId))
    )
    val pinModalState: StateFlow<PinModalState> = _pinModalState.asStateFlow()

    private var lockoutTimerJob: Job? = null

    // ---- Synced Firestore Streams (Two-Tier Cancellation Unwrapping) ----
    val profile: StateFlow<UserProfileDoc> = repository.observeProfile()
        .map { doc ->
            val resolved = doc ?: UserProfileDoc(userId = userId, displayName = displayName)
            if (pinManager.isValidSha256Hex(resolved.mentorPinHash)) {
                pinManager.saveCachedHash(userId, resolved.mentorPinHash)
            }
            resolved
        }
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            _syncError.value = fsErr?.localizedMessage ?: "Không thể đồng bộ hồ sơ học tập."
            emit(UserProfileDoc(userId = userId, displayName = displayName))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserProfileDoc(userId = userId, displayName = displayName)
        )

    val chaptersProgress: StateFlow<Map<Int, ChapterProgressDoc>> = repository.observeChapters()
        .map { list -> list.associateBy { it.chapterId.toInt() } }
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            _syncError.value = fsErr?.localizedMessage ?: "Không thể tải tiến độ 9 chương."
            emit(emptyMap())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyMap()
        )

    val examAttempts: StateFlow<List<ExamAttemptDoc>> = repository.observeExamAttempts()
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            _syncError.value = fsErr?.localizedMessage ?: "Không thể tải lịch sử làm đề."
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val weaknesses: StateFlow<List<WeaknessDoc>> = repository.observeWeaknesses()
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            _syncError.value = fsErr?.localizedMessage ?: "Không thể tải danh sách lỗ hổng."
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    // ---- Module 1: Extra AI Practice Questions ----
    private val _extraQuestionsByChapter = MutableStateFlow<Map<Int, List<PracticeQuestion>>>(emptyMap())
    val extraQuestionsByChapter: StateFlow<Map<Int, List<PracticeQuestion>>> = _extraQuestionsByChapter.asStateFlow()

    private val _aiQuestionLoadingChapter = MutableStateFlow<Int?>(null)
    val aiQuestionLoadingChapter: StateFlow<Int?> = _aiQuestionLoadingChapter.asStateFlow()

    private val _aiQuestionError = MutableStateFlow<String?>(null)
    val aiQuestionError: StateFlow<String?> = _aiQuestionError.asStateFlow()

    // ---- Module 2: Verified YouTube Teacher Videos ----
    private val _verifiedVideosByTopic = MutableStateFlow<Map<String, List<VerifiedYoutubeVideo>>>(emptyMap())
    val verifiedVideosByTopic: StateFlow<Map<String, List<VerifiedYoutubeVideo>>> = _verifiedVideosByTopic.asStateFlow()

    private val _videoSearchNotes = MutableStateFlow<Map<String, String>>(emptyMap())
    val videoSearchNotes: StateFlow<Map<String, String>> = _videoSearchNotes.asStateFlow()

    private val _videoLoadingTopicId = MutableStateFlow<String?>(null)
    val videoLoadingTopicId: StateFlow<String?> = _videoLoadingTopicId.asStateFlow()

    private val _videoError = MutableStateFlow<String?>(null)
    val videoError: StateFlow<String?> = _videoError.asStateFlow()

    // ---- Module 3: Provincial Exam AI Analysis ----
    private val _provincialAnalysis = MutableStateFlow<ProvincialExamAnalysis?>(null)
    val provincialAnalysis: StateFlow<ProvincialExamAnalysis?> = _provincialAnalysis.asStateFlow()

    private val _analysisLoading = MutableStateFlow(false)
    val analysisLoading: StateFlow<Boolean> = _analysisLoading.asStateFlow()

    private val _analysisError = MutableStateFlow<String?>(null)
    val analysisError: StateFlow<String?> = _analysisError.asStateFlow()

    // ---- Module 4: Exam Room (2-Phase) ----
    private val _availableExams = MutableStateFlow(BuiltInExamsData.allExams)
    val availableExams: StateFlow<List<MathExam>> = _availableExams.asStateFlow()

    private val _examGenLoading = MutableStateFlow(false)
    val examGenLoading: StateFlow<Boolean> = _examGenLoading.asStateFlow()

    private val _examGenError = MutableStateFlow<String?>(null)
    val examGenError: StateFlow<String?> = _examGenError.asStateFlow()

    private val _examSession = MutableStateFlow(ExamSessionState())
    val examSession: StateFlow<ExamSessionState> = _examSession.asStateFlow()

    private var timerJob: Job? = null

    // ---- Module 5: AI Remedial Lesson Plan & Tutor Chat ----
    private val _remedialPlan = MutableStateFlow<RemedialLessonPlan?>(null)
    val remedialPlan: StateFlow<RemedialLessonPlan?> = _remedialPlan.asStateFlow()

    private val _remedialLoading = MutableStateFlow(false)
    val remedialLoading: StateFlow<Boolean> = _remedialLoading.asStateFlow()

    private val _remedialError = MutableStateFlow<String?>(null)
    val remedialError: StateFlow<String?> = _remedialError.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome_1",
                fromUser = false,
                text = "Chào bạn! Mình là Trợ lý Gia sư Toán 6 (bám sát SGK Kết nối tri thức). " +
                    "Bạn có thể hỏi nhanh cách giảng cho em hiểu, ví dụ: \"Em cứ lấy 35 − 5 · (x − 2) thành 30 · (x − 2) thì giải thích thế nào cho nhớ?\""
            )
        )
    )
    val chatMessages: StateFlow<List<TutorChatMessage>> = _chatMessages.asStateFlow()

    private val _streamingChatText = MutableStateFlow<String?>(null)
    val streamingChatText: StateFlow<String?> = _streamingChatText.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(displayName)
        }
    }

    // ---- Navigation & One-Way PIN-Gated Role Control ----
    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun jumpToVideoForChapter(chapterId: Int) {
        _videoFilterChapterId.value = chapterId
        _selectedTab.value = MainTab.VIDEOS
    }

    fun clearVideoFilterChapter() {
        _videoFilterChapterId.value = null
    }

    private fun resolveEffectivePinHash(): String? {
        val cloudHash = profile.value.mentorPinHash
        if (pinManager.isValidSha256Hex(cloudHash)) {
            pinManager.saveCachedHash(userId, cloudHash)
            return cloudHash
        }
        return pinManager.getCachedHash(userId)
    }

    fun onRoleButtonClicked() {
        if (isMentorAuthorized.value) {
            // Instant 1-way lock back to Student mode — ZERO PIN required!
            lockToStudentMode(showToast = true)
        } else {
            requestMentorUnlockModal()
        }
    }

    fun requestMentorUnlockModal() {
        val existingHash = resolveEffectivePinHash()
        val remainingLock = pinManager.getRemainingLockoutSeconds(userId)
        val targetMode = if (existingHash == null) PinModalMode.SETUP_NEW else PinModalMode.VERIFY_UNLOCK
        _pinModalState.value = PinModalState(
            mode = targetMode,
            errorMessage = null,
            shakeNonce = 0,
            lockoutSecondsRemaining = remainingLock,
            isSaving = false
        )
        if (remainingLock > 0) {
            startLockoutCountdown()
        }
    }

    fun openChangePinModal() {
        if (!isMentorAuthorized.value) return
        val remainingLock = pinManager.getRemainingLockoutSeconds(userId)
        _pinModalState.value = PinModalState(
            mode = PinModalMode.CHANGE_PIN,
            errorMessage = null,
            shakeNonce = 0,
            lockoutSecondsRemaining = remainingLock,
            isSaving = false
        )
        if (remainingLock > 0) {
            startLockoutCountdown()
        }
    }

    fun openForgotPinModal() {
        _pinModalState.update {
            it.copy(
                mode = PinModalMode.FORGOT_PIN_REAUTH,
                errorMessage = null,
                isSaving = false
            )
        }
    }

    fun closePinModal() {
        _pinModalState.update {
            it.copy(mode = PinModalMode.HIDDEN, errorMessage = null, isSaving = false)
        }
    }

    fun lockToStudentMode(showToast: Boolean) {
        _activeRole.value = AppRole.STUDENT
        _isPinSessionVerified.value = false
        _pinModalState.update { it.copy(mode = PinModalMode.HIDDEN, errorMessage = null) }
        if (showToast) {
            _toastMessage.value = "Đã khóa về chế độ Học sinh"
        }
    }

    fun submitNewPin(newPin: String, fromChangeFlow: Boolean = false) {
        if (newPin.length != MentorPinManager.PIN_LENGTH || !newPin.all { it.isDigit() }) return
        viewModelScope.launch {
            _pinModalState.update { it.copy(isSaving = true, errorMessage = null) }
            val hashed = pinManager.hashPin(userId, newPin)
            pinManager.saveCachedHash(userId, hashed)
            pinManager.resetRateLimit(userId)
            val result = repository.saveMentorPinHash(hashed)
            if (result.isFailure) {
                _syncError.value = "Đã lưu mã PIN trên máy, sẽ đồng bộ đám mây khi mạng ổn định."
            }
            _activeRole.value = AppRole.MENTOR
            _isPinSessionVerified.value = true
            _pinModalState.value = PinModalState(mode = PinModalMode.HIDDEN)
            _toastMessage.value = if (fromChangeFlow) {
                "Đã đổi mã PIN Người kèm thành công!"
            } else {
                "Đã tạo mã PIN & mở khóa chế độ Người kèm"
            }
        }
    }

    fun submitPinForUnlock(candidatePin: String) {
        val remainingLock = pinManager.getRemainingLockoutSeconds(userId)
        if (remainingLock > 0) {
            _pinModalState.update {
                it.copy(
                    lockoutSecondsRemaining = remainingLock,
                    errorMessage = "Đã khóa tạm do nhập sai 5 lần. Vui lòng chờ ${remainingLock}s."
                )
            }
            startLockoutCountdown()
            return
        }
        val storedHash = resolveEffectivePinHash()
        if (storedHash == null) {
            _pinModalState.update { it.copy(mode = PinModalMode.SETUP_NEW, errorMessage = null) }
            return
        }
        if (pinManager.verifyPin(userId, candidatePin, storedHash)) {
            pinManager.resetRateLimit(userId)
            lockoutTimerJob?.cancel()
            _activeRole.value = AppRole.MENTOR
            _isPinSessionVerified.value = true
            _pinModalState.value = PinModalState(mode = PinModalMode.HIDDEN)
            _toastMessage.value = "Đã mở khóa chế độ Người kèm"
        } else {
            handleFailedPinEntry()
        }
    }

    fun verifyCurrentPinForChange(candidateOldPin: String): Boolean {
        if (!isMentorAuthorized.value) return false
        val remainingLock = pinManager.getRemainingLockoutSeconds(userId)
        if (remainingLock > 0) {
            _pinModalState.update {
                it.copy(
                    lockoutSecondsRemaining = remainingLock,
                    errorMessage = "Đã khóa tạm do nhập sai 5 lần. Vui lòng chờ ${remainingLock}s."
                )
            }
            startLockoutCountdown()
            return false
        }
        val storedHash = resolveEffectivePinHash() ?: return true
        return if (pinManager.verifyPin(userId, candidateOldPin, storedHash)) {
            pinManager.resetRateLimit(userId)
            _pinModalState.update { it.copy(errorMessage = null) }
            true
        } else {
            handleFailedPinEntry()
            false
        }
    }

    fun verifyEmailForPinReset(enteredEmail: String): Boolean {
        val expected = userEmail.trim()
        if (expected.isBlank()) {
            _pinModalState.update {
                it.copy(errorMessage = "Tài khoản chưa có email hiển thị, hãy dùng nút Xác thực lại với Google.")
            }
            return false
        }
        return if (enteredEmail.trim().equals(expected, ignoreCase = true)) {
            onOwnerVerifiedForPinReset()
            true
        } else {
            _pinModalState.update {
                it.copy(
                    shakeNonce = it.shakeNonce + 1,
                    errorMessage = "Email không khớp với tài khoản Google đang đăng nhập."
                )
            }
            false
        }
    }

    fun onOwnerVerifiedForPinReset() {
        pinManager.resetRateLimit(userId)
        lockoutTimerJob?.cancel()
        _pinModalState.value = PinModalState(
            mode = PinModalMode.SETUP_NEW,
            errorMessage = null,
            lockoutSecondsRemaining = 0
        )
        _toastMessage.value = "Xác thực chủ tài khoản thành công! Hãy tạo mã PIN 4 số mới."
    }

    fun clearPinError() {
        _pinModalState.update { it.copy(errorMessage = null) }
    }

    private fun handleFailedPinEntry() {
        val (remainingAttempts, lockoutSeconds) = pinManager.recordFailedAttempt(userId)
        if (lockoutSeconds > 0) {
            _pinModalState.update {
                it.copy(
                    shakeNonce = it.shakeNonce + 1,
                    lockoutSecondsRemaining = lockoutSeconds,
                    errorMessage = "Nhập sai quá 5 lần! Tạm khóa nhập PIN trong ${lockoutSeconds} giây."
                )
            }
            startLockoutCountdown()
        } else {
            _pinModalState.update {
                it.copy(
                    shakeNonce = it.shakeNonce + 1,
                    errorMessage = "Mã PIN không đúng (còn $remainingAttempts lượt thử)"
                )
            }
        }
    }

    private fun startLockoutCountdown() {
        lockoutTimerJob?.cancel()
        lockoutTimerJob = viewModelScope.launch {
            while (true) {
                val left = pinManager.getRemainingLockoutSeconds(userId)
                _pinModalState.update { state ->
                    if (left > 0) {
                        state.copy(lockoutSecondsRemaining = left)
                    } else {
                        state.copy(lockoutSecondsRemaining = 0, errorMessage = null)
                    }
                }
                if (left <= 0) break
                delay(1000L)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearSyncError() {
        _syncError.value = null
    }

    // ---- Module 1 Actions ----
    fun generateExtraQuestions(chapter: MathChapter) {
        viewModelScope.launch {
            _aiQuestionLoadingChapter.value = chapter.id
            _aiQuestionError.value = null
            try {
                val generated = aiService.generateExtraChapterQuestions(chapter)
                if (generated.isEmpty()) {
                    _aiQuestionError.value = "AI chưa tạo được câu hỏi hợp lệ. Vui lòng thử lại."
                } else {
                    _extraQuestionsByChapter.update { current ->
                        current + (chapter.id to (current[chapter.id].orEmpty() + generated))
                    }
                    _toastMessage.value = "AI đã tạo thêm ${generated.size} câu hỏi mới cho ${chapter.romanNumeral}!"
                }
            } catch (e: TimeoutCancellationException) {
                _aiQuestionError.value = "Hết thời gian chờ AI tạo câu hỏi. Vui lòng bấm Thử lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "generateExtraQuestions failed", e)
                _aiQuestionError.value = friendlyAiError(e)
            } finally {
                _aiQuestionLoadingChapter.value = null
            }
        }
    }

    fun recordPracticeAnswer(question: PracticeQuestion, correct: Boolean) {
        viewModelScope.launch {
            repository.recordChapterActivity(
                chapterId = question.chapterId,
                addCorrect = if (correct) 1L else 0L,
                addAttempted = 1L
            )
            if (correct) {
                repository.addExp(10L)
            } else {
                val tag = question.skillTag.ifBlank { CurriculumData.byId(question.chapterId).title }
                repository.addWeakness(
                    chapterId = question.chapterId,
                    topicLabel = tag,
                    errorDetail = "Làm sai câu luyện tập: ${question.prompt.take(120)}",
                    priorityLevel = "MEDIUM"
                )
            }
        }
    }

    fun recordSpeedGameFinished(chapterId: Int, score: Int, expEarned: Int) {
        viewModelScope.launch {
            repository.recordChapterActivity(
                chapterId = chapterId,
                speedScore = score.toLong()
            )
            if (expEarned > 0) {
                repository.addExp(expEarned.toLong())
            }
            _toastMessage.value = "Hoàn thành Khởi động 15 giây! +$expEarned EXP"
        }
    }

    // ---- Module 2 Actions ----
    fun searchYoutubeVideos(topic: VideoLessonTopic) {
        viewModelScope.launch {
            _videoLoadingTopicId.value = topic.id
            _videoError.value = null
            try {
                val chapter = CurriculumData.byId(topic.chapterId)
                val (videos, note) = aiService.searchVerifiedYoutubeVideos(
                    topicTitle = topic.title,
                    chapterTitle = "${chapter.romanNumeral}: ${chapter.title}",
                    searchQuery = topic.searchQuery
                )
                _verifiedVideosByTopic.update { it + (topic.id to videos) }
                _videoSearchNotes.update { it + (topic.id to note) }
                if (videos.isEmpty()) {
                    _toastMessage.value = "Chưa trích xuất được link trực tiếp; hãy bấm nút Mở danh sách bài giảng trên YouTube bên dưới."
                }
            } catch (e: TimeoutCancellationException) {
                _videoError.value = "Tìm kiếm video bị quá thời gian. Vui lòng thử lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "searchYoutubeVideos failed", e)
                _videoError.value = friendlyAiError(e)
            } finally {
                _videoLoadingTopicId.value = null
            }
        }
    }

    fun markVideoTopicUnderstood(topic: VideoLessonTopic) {
        viewModelScope.launch {
            repository.recordChapterActivity(
                chapterId = topic.chapterId,
                markVideoMastered = true
            )
            repository.addExp(30L)
            _toastMessage.value = "Xuất sắc! Đúng 3/3 câu — Đã hiểu bài (+30 EXP)"
        }
    }

    // ---- Module 3 Actions (Mentor-Guarded) ----
    fun analyzeProvincialExam(
        context: Context,
        provinceOrSchool: String,
        pastedText: String,
        photoUris: List<Uri>
    ) {
        if (!isMentorAuthorized.value) {
            requestMentorUnlockModal()
            return
        }
        if (provinceOrSchool.isBlank() && pastedText.isBlank() && photoUris.isEmpty()) {
            _analysisError.value = "Hãy nhập tên tỉnh/trường, dán nội dung đề hoặc chọn ảnh chụp đề thi."
            return
        }
        viewModelScope.launch {
            _analysisLoading.value = true
            _analysisError.value = null
            try {
                val bitmaps = ImageUtils.decodeScaledBitmaps(context, photoUris)
                val result = aiService.analyzeProvincialExam(provinceOrSchool, pastedText, bitmaps)
                _provincialAnalysis.value = result
            } catch (e: TimeoutCancellationException) {
                _analysisError.value = "Phân tích đề bị quá thời gian. Vui lòng bấm Thử lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "analyzeProvincialExam failed", e)
                _analysisError.value = friendlyAiError(e)
            } finally {
                _analysisLoading.value = false
            }
        }
    }

    // ---- Module 4 Actions (Strict 2-Phase Real Exam) ----
    fun generateProvincialExam(
        period: String,
        province: String,
        structureStyle: String,
        difficulty: String
    ) {
        viewModelScope.launch {
            _examGenLoading.value = true
            _examGenError.value = null
            try {
                val newExam = aiService.generateProvincialExam(period, province, structureStyle, difficulty)
                _availableExams.update { listOf(newExam) + it }
                _toastMessage.value = "AI đã biên soạn xong đề thi mới theo phong cách $province!"
            } catch (e: TimeoutCancellationException) {
                _examGenError.value = "Hết thời gian sinh đề mới. Vui lòng thử lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "generateProvincialExam failed", e)
                _examGenError.value = friendlyAiError(e)
            } finally {
                _examGenLoading.value = false
            }
        }
    }

    fun startExam(exam: MathExam) {
        // SAFE DEFAULT: Entering real exam ALWAYS locks back to Student mode & clears PIN session
        lockToStudentMode(showToast = false)
        timerJob?.cancel()
        _examSession.value = ExamSessionState(
            activeExam = exam,
            phase = ExamPhase.IN_PROGRESS,
            remainingSeconds = exam.durationMinutes * 60
        )
        timerJob = viewModelScope.launch {
            while (_examSession.value.phase == ExamPhase.IN_PROGRESS && _examSession.value.remainingSeconds > 0) {
                delay(1000L)
                _examSession.update { s ->
                    if (s.phase == ExamPhase.IN_PROGRESS && s.remainingSeconds > 0) {
                        s.copy(remainingSeconds = s.remainingSeconds - 1)
                    } else s
                }
            }
        }
    }

    fun selectExamMcq(questionNumber: Int, optionIndex: Int) {
        if (_examSession.value.phase != ExamPhase.IN_PROGRESS) return
        _examSession.update { s ->
            s.copy(mcqSelections = s.mcqSelections + (questionNumber to optionIndex))
        }
    }

    fun updateExamEssayText(problemNumber: Int, answerText: String) {
        if (_examSession.value.phase != ExamPhase.IN_PROGRESS) return
        _examSession.update { s ->
            s.copy(essayTypedAnswers = s.essayTypedAnswers + (problemNumber to answerText))
        }
    }

    fun addExamPhotos(uris: List<Uri>) {
        if (_examSession.value.phase != ExamPhase.IN_PROGRESS) return
        _examSession.update { s ->
            s.copy(uploadedPhotoUris = (s.uploadedPhotoUris + uris).distinct().take(6))
        }
    }

    fun removeExamPhoto(uri: Uri) {
        if (_examSession.value.phase != ExamPhase.IN_PROGRESS) return
        _examSession.update { s ->
            s.copy(uploadedPhotoUris = s.uploadedPhotoUris.filterNot { it == uri })
        }
    }

    fun submitExamAndGrade(context: Context) {
        val current = _examSession.value
        val exam = current.activeExam ?: return
        timerJob?.cancel()

        viewModelScope.launch {
            _examSession.update { it.copy(phase = ExamPhase.GRADING, gradingError = null) }
            try {
                // 1. Instant objective MCQ grading
                var mcqScore = 0.0
                val mcqMax = exam.mcqQuestions.sumOf { it.points }
                val chapterMcqCorrect = mutableMapOf<Int, Int>()
                val chapterMcqTotal = mutableMapOf<Int, Int>()

                exam.mcqQuestions.forEach { q ->
                    chapterMcqTotal[q.chapterId] = (chapterMcqTotal[q.chapterId] ?: 0) + 1
                    val picked = current.mcqSelections[q.number]
                    if (picked == q.correctIndex) {
                        mcqScore += q.points
                        chapterMcqCorrect[q.chapterId] = (chapterMcqCorrect[q.chapterId] ?: 0) + 1
                    }
                }
                mcqScore = Math.round(mcqScore * 100.0) / 100.0

                // 2. Multimodal Vision + Text AI grading for Essays
                val bitmaps = ImageUtils.decodeScaledBitmaps(context, current.uploadedPhotoUris)
                val (gradedEssays, aiWeaknesses, overallFeedback) = aiService.gradeExamEssaysMultimodal(
                    exam = exam,
                    typedAnswers = current.essayTypedAnswers,
                    handwrittenBitmaps = bitmaps
                )

                val report = ExamGradeReport(
                    examId = exam.id,
                    examTitle = exam.title,
                    mcqScore = mcqScore,
                    mcqMax = mcqMax,
                    essayItems = gradedEssays,
                    detectedWeaknesses = aiWeaknesses.map { it.first to "${it.second}: ${it.third}" },
                    overallFeedback = overallFeedback
                )

                // 3. Persist exam attempt, EXP, chapter mastery updates, and detected weaknesses to Firestore
                val saveRes = repository.saveExamAttempt(
                    examId = exam.id,
                    examTitle = exam.title,
                    mcqScore = report.mcqScore,
                    essayScore = report.essayScore,
                    totalScore = report.totalScore,
                    maxScore = report.totalMax,
                    feedbackSummary = report.overallFeedback
                )

                val earnedExp = ((report.totalScore / report.totalMax.coerceAtLeast(1.0)) * 80.0).toLong().coerceAtLeast(15L)
                repository.addExp(earnedExp)

                // Update chapter mastery from MCQ + Essay performance
                val touchedChapters = (exam.mcqQuestions.map { it.chapterId } + exam.essayProblems.map { it.chapterId }).distinct()
                touchedChapters.forEach { ch ->
                    val mc = chapterMcqCorrect[ch] ?: 0
                    val mt = chapterMcqTotal[ch] ?: 0
                    val essaysForCh = exam.essayProblems.filter { it.chapterId == ch }
                    val eEarned = essaysForCh.sumOf { p ->
                        gradedEssays.firstOrNull { it.problemNumber == p.number }?.finalScore ?: 0.0
                    }
                    val eMax = essaysForCh.sumOf { it.maxPoints }
                    val earnedTotal = mc * 0.25 + eEarned
                    val possibleTotal = mt * 0.25 + eMax
                    if (possibleTotal > 0.0) {
                        val pct = ((earnedTotal / possibleTotal) * 100.0).toLong().coerceIn(10L, 100L)
                        repository.recordChapterActivity(
                            chapterId = ch,
                            addCorrect = mc.toLong(),
                            addAttempted = mt.toLong(),
                            overrideMasteryPercent = pct
                        )
                    }
                }

                aiWeaknesses.take(5).forEach { (chId, topic, detail) ->
                    repository.addWeakness(
                        chapterId = chId,
                        topicLabel = topic,
                        errorDetail = detail,
                        priorityLevel = "HIGH"
                    )
                }

                _examSession.update {
                    it.copy(
                        phase = ExamPhase.GRADED,
                        gradeReport = report,
                        savedAttemptId = saveRes.getOrNull(),
                        gradingError = null
                    )
                }
                _toastMessage.value = "Đã chấm xong đề! Tổng điểm: ${formatScore(report.totalScore)}/${formatScore(report.totalMax)} (+$earnedExp EXP)"
            } catch (e: TimeoutCancellationException) {
                _examSession.update {
                    it.copy(
                        phase = ExamPhase.IN_PROGRESS,
                        gradingError = "AI chấm bài quá thời gian chờ. Bài làm của em vẫn được giữ nguyên, hãy bấm Nộp bài & Chấm lại."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "submitExamAndGrade failed", e)
                _examSession.update {
                    it.copy(
                        phase = ExamPhase.IN_PROGRESS,
                        gradingError = friendlyAiError(e)
                    )
                }
            }
        }
    }

    fun adjustEssayManualScore(problemNumber: Int, delta: Double) {
        if (!isMentorAuthorized.value) return
        val current = _examSession.value
        val report = current.gradeReport ?: return
        val updatedItems = report.essayItems.map { item ->
            if (item.problemNumber == problemNumber) {
                val nextDelta = (item.manualDelta + delta)
                    .coerceIn(-item.aiScore, item.maxPoints - item.aiScore)
                item.copy(manualDelta = Math.round(nextDelta * 4.0) / 4.0)
            } else item
        }
        val nextReport = report.copy(essayItems = updatedItems)
        _examSession.update { it.copy(gradeReport = nextReport) }

        val attemptId = current.savedAttemptId
        if (!attemptId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.updateExamAttemptScore(
                    attemptId = attemptId,
                    essayScore = nextReport.essayScore,
                    totalScore = nextReport.totalScore,
                    feedbackSummary = nextReport.overallFeedback
                )
            }
        }
    }

    fun exitExamToLobby() {
        timerJob?.cancel()
        _examSession.value = ExamSessionState()
    }

    // ---- Module 5 Actions ----
    fun generateRemedialPlan() {
        if (!isMentorAuthorized.value) return
        viewModelScope.launch {
            _remedialLoading.value = true
            _remedialError.value = null
            try {
                val masteryMap = (1..9).associateWith { ch ->
                    chaptersProgress.value[ch]?.masteryPercent?.toInt() ?: 0
                }
                val openGaps = weaknesses.value
                    .filter { !it.resolved }
                    .take(6)
                    .map { "Chương ${it.chapterId} — ${it.topicLabel}: ${it.errorDetail}" }
                val plan = aiService.generateRemedialLessonPlan(masteryMap, openGaps)
                _remedialPlan.value = plan
            } catch (e: TimeoutCancellationException) {
                _remedialError.value = "Quá thời gian soạn giáo án dạy bù. Vui lòng thử lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "generateRemedialPlan failed", e)
                _remedialError.value = friendlyAiError(e)
            } finally {
                _remedialLoading.value = false
            }
        }
    }

    fun toggleWeaknessResolved(weaknessId: String, resolved: Boolean) {
        viewModelScope.launch {
            repository.toggleWeaknessResolved(weaknessId, resolved)
            if (resolved) {
                repository.addExp(20L)
                _toastMessage.value = "Đã vá xong 1 lỗ hổng kiến thức! (+20 EXP)"
            }
        }
    }

    fun sendTutorChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _chatLoading.value) return
        val currentRole = if (isMentorAuthorized.value) AppRole.MENTOR else AppRole.STUDENT
        val priorHistory = _chatMessages.value
        val userMsg = TutorChatMessage(id = "u_${System.currentTimeMillis()}", fromUser = true, text = text)
        _chatMessages.update { it + userMsg }
        _chatLoading.value = true
        _chatError.value = null
        _streamingChatText.value = ""

        viewModelScope.launch {
            try {
                val reply = aiService.streamTutorReply(
                    history = priorHistory,
                    userMessage = text,
                    role = currentRole,
                    onDelta = { partial -> _streamingChatText.value = partial }
                )
                if (reply.isNotBlank()) {
                    _chatMessages.update {
                        it + TutorChatMessage(id = "a_${System.currentTimeMillis()}", fromUser = false, text = reply)
                    }
                } else {
                    _chatError.value = "AI không trả về câu trả lời. Vui lòng thử lại."
                }
            } catch (e: TimeoutCancellationException) {
                _chatError.value = "Gia sư AI phản hồi quá thời gian. Vui lòng bấm gửi lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "sendTutorChatMessage failed", e)
                _chatError.value = friendlyAiError(e)
            } finally {
                _streamingChatText.value = null
                _chatLoading.value = false
            }
        }
    }

    private fun friendlyAiError(e: Exception): String {
        val msg = e.localizedMessage.orEmpty()
        return when {
            "403" in msg || "app check" in msg.lowercase() ->
                "Kết nối bảo mật AI (App Check) chưa sẵn sàng. Vui lòng kiểm tra cấu hình hoặc thử lại sau."
            "429" in msg || "quota" in msg.lowercase() ->
                "Hệ thống AI đang quá tải tạm thời. Vui lòng đợi vài giây rồi bấm Thử lại."
            else ->
                "Không thể kết nối Gemini AI (${msg.take(120).ifBlank { "lỗi mạng" }}). Vui lòng thử lại."
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        lockoutTimerJob?.cancel()
    }
}

fun formatScore(value: Double): String {
    val rounded = Math.round(value * 100.0) / 100.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(java.util.Locale("vi", "VN"), "%.2f", rounded).trimEnd('0').trimEnd(',')
    }
}
