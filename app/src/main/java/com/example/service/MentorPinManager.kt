package com.example.service

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

/**
 * Manages salted SHA-256 Mentor PIN hashing, local offline hash caching,
 * and persistent brute-force rate limiting (5 consecutive failures -> 60s lockout).
 *
 * SECURITY INVARIANT: Never logs or persists plaintext PIN digits anywhere.
 */
class MentorPinManager(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun hashPin(uid: String, pin: String): String {
        require(pin.length == PIN_LENGTH && pin.all { it.isDigit() }) {
            "PIN must be exactly 4 digits"
        }
        val saltedInput = "toan6_mentor_pin_v1:$uid:$pin"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(saltedInput.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    fun verifyPin(uid: String, candidatePin: String, storedHash: String): Boolean {
        if (candidatePin.length != PIN_LENGTH || !candidatePin.all { it.isDigit() }) return false
        if (!isValidSha256Hex(storedHash)) return false
        val candidateHash = hashPin(uid, candidatePin)
        return MessageDigest.isEqual(
            candidateHash.toByteArray(Charsets.UTF_8),
            storedHash.lowercase().toByteArray(Charsets.UTF_8)
        )
    }

    fun isValidSha256Hex(hash: String?): Boolean {
        if (hash.isNullOrBlank() || hash.length != 64) return false
        return hash.all { ch -> ch in '0'..'9' || ch in 'a'..'f' }
    }

    fun getCachedHash(uid: String): String? {
        val raw = prefs.getString(keyHash(uid), null)
        return raw?.takeIf { isValidSha256Hex(it) }
    }

    fun saveCachedHash(uid: String, sha256Hex: String) {
        if (!isValidSha256Hex(sha256Hex)) return
        prefs.edit().putString(keyHash(uid), sha256Hex).apply()
    }

    fun getFailedAttempts(uid: String): Int {
        return prefs.getInt(keyFails(uid), 0).coerceAtLeast(0)
    }

    fun getLockoutUntilMs(uid: String): Long {
        return prefs.getLong(keyLockUntil(uid), 0L)
    }

    fun getRemainingLockoutSeconds(uid: String, nowMs: Long = System.currentTimeMillis()): Int {
        val until = getLockoutUntilMs(uid)
        val remainingMs = until - nowMs
        return if (remainingMs > 0L) {
            ((remainingMs + 999L) / 1000L).toInt()
        } else {
            0
        }
    }

    /**
     * Records a failed PIN attempt and triggers a persistent 60-second lockout on the 5th strike.
     * Returns pair of (remainingAttemptsBeforeLockout, lockoutSecondsTriggered).
     */
    fun recordFailedAttempt(uid: String, nowMs: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val nextFails = getFailedAttempts(uid) + 1
        return if (nextFails >= MAX_ATTEMPTS) {
            val lockUntil = nowMs + LOCKOUT_DURATION_MS
            prefs.edit()
                .putInt(keyFails(uid), 0)
                .putLong(keyLockUntil(uid), lockUntil)
                .apply()
            0 to (LOCKOUT_DURATION_MS / 1000L).toInt()
        } else {
            prefs.edit()
                .putInt(keyFails(uid), nextFails)
                .apply()
            (MAX_ATTEMPTS - nextFails) to 0
        }
    }

    fun resetRateLimit(uid: String) {
        prefs.edit()
            .putInt(keyFails(uid), 0)
            .putLong(keyLockUntil(uid), 0L)
            .apply()
    }

    private fun keyHash(uid: String) = "pin_hash_$uid"
    private fun keyFails(uid: String) = "pin_fails_$uid"
    private fun keyLockUntil(uid: String) = "pin_lock_until_$uid"

    companion object {
        private const val PREFS_NAME = "toan6_mentor_pin_prefs"
        const val PIN_LENGTH = 4
        const val MAX_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 60_000L
    }
}
