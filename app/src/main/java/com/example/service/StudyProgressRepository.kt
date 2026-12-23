package com.example.service

import android.content.Context
import com.example.R
import com.example.model.AppRole
import com.example.model.ChapterProgressDoc
import com.example.model.ExamAttemptDoc
import com.example.model.UserProfileDoc
import com.example.model.WeaknessDoc
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudyProgressRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Người dùng cần đăng nhập Google trước khi đồng bộ dữ liệu.")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    fun observeProfile(): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDocRef(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeChapters(): Flow<List<ChapterProgressDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/chapters"
        emitAll(
            userDocRef(uid).collection("chapters")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChapterProgressDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeExamAttempts(): Flow<List<ExamAttemptDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/examAttempts"
        emitAll(
            userDocRef(uid).collection("examAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ExamAttemptDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWeaknesses(): Flow<List<WeaknessDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/weaknesses"
        emitAll(
            userDocRef(uid).collection("weaknesses")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        WeaknessDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().take(100).ifBlank { "Học sinh lớp 6" }
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "role" to AppRole.STUDENT.name,
                        "totalExp" to 0L,
                        "streakDays" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRole(role: AppRole): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                ensureUserProfile(auth.currentUser?.displayName.orEmpty())
            }
            ref.update(
                mapOf(
                    "role" to role.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMentorPinHash(sha256Hex: String): Result<Unit> {
        require(sha256Hex.length == 64 && sha256Hex.all { it in '0'..'9' || it in 'a'..'f' }) {
            "Invalid SHA-256 PIN digest format"
        }
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                ensureUserProfile(auth.currentUser?.displayName.orEmpty())
            }
            ref.update(
                mapOf(
                    "mentorPinHash" to sha256Hex,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addExp(delta: Long): Result<Unit> {
        if (delta <= 0L) return Result.success(Unit)
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                ensureUserProfile(auth.currentUser?.displayName.orEmpty())
            }
            ref.update(
                mapOf(
                    "totalExp" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordChapterActivity(
        chapterId: Int,
        addCorrect: Long = 0L,
        addAttempted: Long = 0L,
        markVideoMastered: Boolean = false,
        speedScore: Long = 0L,
        overrideMasteryPercent: Long? = null
    ): Result<Unit> {
        val safeChapter = chapterId.coerceIn(1, 9)
        var path = "users/unauthenticated/chapters/chapter_$safeChapter"
        return try {
            val uid = requireUserId()
            val docId = "chapter_$safeChapter"
            val ref = userDocRef(uid).collection("chapters").document(docId)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val initCorrect = addCorrect.coerceAtLeast(0L)
                val initAttempted = addAttempted.coerceAtLeast(initCorrect)
                val computedMastery = overrideMasteryPercent ?: computeMastery(
                    correct = initCorrect,
                    attempted = initAttempted,
                    videoMastered = markVideoMastered,
                    bestSpeed = speedScore
                )
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "chapterId" to safeChapter.toLong(),
                        "masteryPercent" to computedMastery.coerceIn(0L, 100L),
                        "practiceCorrect" to initCorrect,
                        "practiceAttempted" to initAttempted,
                        "videoMastered" to markVideoMastered,
                        "bestSpeedScore" to speedScore.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevCorrect = (snap.get("practiceCorrect") as? Number)?.toLong() ?: 0L
                val prevAttempted = (snap.get("practiceAttempted") as? Number)?.toLong() ?: 0L
                val prevVideo = (snap.get("videoMastered") as? Boolean) ?: false
                val prevBestSpeed = (snap.get("bestSpeedScore") as? Number)?.toLong() ?: 0L
                val prevMastery = (snap.get("masteryPercent") as? Number)?.toLong() ?: 0L

                val nextCorrect = (prevCorrect + addCorrect).coerceIn(0L, 10000L)
                val nextAttempted = (prevAttempted + addAttempted).coerceIn(nextCorrect, 10000L)
                val nextVideo = prevVideo || markVideoMastered
                val nextBestSpeed = maxOf(prevBestSpeed, speedScore).coerceIn(0L, 100000L)
                val nextMastery = overrideMasteryPercent?.coerceIn(0L, 100L)
                    ?: maxOf(prevMastery, computeMastery(nextCorrect, nextAttempted, nextVideo, nextBestSpeed))

                ref.update(
                    mapOf(
                        "masteryPercent" to nextMastery,
                        "practiceCorrect" to nextCorrect,
                        "practiceAttempted" to nextAttempted,
                        "videoMastered" to nextVideo,
                        "bestSpeedScore" to nextBestSpeed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveExamAttempt(
        examId: String,
        examTitle: String,
        mcqScore: Double,
        essayScore: Double,
        totalScore: Double,
        maxScore: Double,
        feedbackSummary: String
    ): Result<String> {
        var path = "users/unauthenticated/examAttempts"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("examAttempts").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "examId" to examId.take(128).ifBlank { "exam_custom" },
                    "examTitle" to examTitle.take(200).ifBlank { "Đề thi Toán 6" },
                    "mcqScore" to mcqScore.coerceIn(0.0, 20.0),
                    "essayScore" to essayScore.coerceIn(0.0, 20.0),
                    "totalScore" to totalScore.coerceIn(0.0, 20.0),
                    "maxScore" to maxScore.coerceIn(1.0, 20.0),
                    "feedbackSummary" to feedbackSummary.take(2000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateExamAttemptScore(
        attemptId: String,
        essayScore: Double,
        totalScore: Double,
        feedbackSummary: String
    ): Result<Unit> {
        var path = "users/unauthenticated/examAttempts/$attemptId"
        return try {
            val uid = requireUserId()
            require(attemptId.isNotBlank()) { "attemptId must not be blank" }
            val ref = userDocRef(uid).collection("examAttempts").document(attemptId)
            path = ref.path
            ref.update(
                mapOf(
                    "essayScore" to essayScore.coerceIn(0.0, 20.0),
                    "totalScore" to totalScore.coerceIn(0.0, 20.0),
                    "feedbackSummary" to feedbackSummary.take(2000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addWeakness(
        chapterId: Int,
        topicLabel: String,
        errorDetail: String,
        priorityLevel: String = "HIGH"
    ): Result<Unit> {
        var path = "users/unauthenticated/weaknesses"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("weaknesses").document()
            path = ref.path
            val safePriority = if (priorityLevel in listOf("HIGH", "MEDIUM", "RESOLVED")) priorityLevel else "HIGH"
            ref.set(
                mapOf(
                    "userId" to uid,
                    "chapterId" to chapterId.coerceIn(1, 9).toLong(),
                    "topicLabel" to topicLabel.trim().take(150).ifBlank { "Lỗi kiến thức Chương $chapterId" },
                    "errorDetail" to errorDetail.trim().take(600).ifBlank { "Cần ôn tập lại dạng bài này." },
                    "priorityLevel" to safePriority,
                    "resolved" to (safePriority == "RESOLVED"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWeaknessResolved(weaknessId: String, resolved: Boolean): Result<Unit> {
        var path = "users/unauthenticated/weaknesses/$weaknessId"
        return try {
            val uid = requireUserId()
            require(weaknessId.isNotBlank()) { "weaknessId must not be blank" }
            val ref = userDocRef(uid).collection("weaknesses").document(weaknessId)
            path = ref.path
            ref.update(
                mapOf(
                    "resolved" to resolved,
                    "priorityLevel" to if (resolved) "RESOLVED" else "HIGH",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun computeMastery(
        correct: Long,
        attempted: Long,
        videoMastered: Boolean,
        bestSpeed: Long
    ): Long {
        val practiceRatio = if (attempted > 0) (correct.toDouble() / attempted.toDouble()).coerceIn(0.0, 1.0) else 0.0
        val practiceScore = (practiceRatio * 60.0).toLong()
        val videoBonus = if (videoMastered) 20L else 0L
        val speedBonus = (bestSpeed.coerceAtMost(200L) * 20L) / 200L
        return (practiceScore + videoBonus + speedBonus).coerceIn(0L, 100L)
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
