package com.notedpad.app.data.security

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

interface PasscodeStore {
    fun getSalt(): ByteArray?
    fun getHash(): ByteArray?
    fun isBiometricEnabled(): Boolean
    fun saveCredentials(salt: ByteArray, hash: ByteArray, biometricEnabled: Boolean)
    fun setBiometricEnabled(enabled: Boolean)
    fun clear()
}

class InMemoryPasscodeStore : PasscodeStore {
    private var salt: ByteArray? = null
    private var hash: ByteArray? = null
    private var biometric: Boolean = false

    override fun getSalt(): ByteArray? = salt?.copyOf()
    override fun getHash(): ByteArray? = hash?.copyOf()
    override fun isBiometricEnabled(): Boolean = biometric

    override fun saveCredentials(salt: ByteArray, hash: ByteArray, biometricEnabled: Boolean) {
        this.salt = salt.copyOf()
        this.hash = hash.copyOf()
        this.biometric = biometricEnabled
    }

    override fun setBiometricEnabled(enabled: Boolean) {
        this.biometric = enabled
    }

    override fun clear() {
        salt = null
        hash = null
        biometric = false
    }
}

class SharedPreferencesPasscodeStore(context: Context) : PasscodeStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSalt(): ByteArray? =
        prefs.getString(KEY_SALT, null)?.let { Base64.decode(it, Base64.NO_WRAP) }

    override fun getHash(): ByteArray? =
        prefs.getString(KEY_HASH, null)?.let { Base64.decode(it, Base64.NO_WRAP) }

    override fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC, false)

    override fun saveCredentials(salt: ByteArray, hash: ByteArray, biometricEnabled: Boolean) {
        prefs.edit()
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putBoolean(KEY_BIOMETRIC, biometricEnabled)
            .apply()
    }

    override fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "notedpad_lock_prefs"
        private const val KEY_SALT = "pin_salt"
        private const val KEY_HASH = "pin_hash"
        private const val KEY_BIOMETRIC = "biometric_enabled"
    }
}

object PinHasher {
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private val rng = SecureRandom()

    fun generateSalt(): ByteArray = ByteArray(16).also { rng.nextBytes(it) }

    fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    fun verify(pin: String, salt: ByteArray, expectedHash: ByteArray): Boolean {
        val actual = hash(pin, salt)
        return MessageDigest.isEqual(actual, expectedHash)
    }
}

class NoteLockManager(
    private val store: PasscodeStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    private val _hasPasscode = MutableStateFlow(store.getSalt() != null && store.getHash() != null)
    val hasPasscode: StateFlow<Boolean> = _hasPasscode.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(store.isBiometricEnabled())
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _unlockedNoteIds = MutableStateFlow<Set<String>>(emptySet())
    val unlockedNoteIds: StateFlow<Set<String>> = _unlockedNoteIds.asStateFlow()

    private var failedAttempts: Int = 0
    private var lockedOutUntilMs: Long = 0L

    fun lockoutRemainingSeconds(): Int {
        val remainingMs = lockedOutUntilMs - clock()
        if (remainingMs <= 0L) return 0
        return ((remainingMs + 999L) / 1000L).toInt()
    }

    fun setPasscode(pin: String, enableBiometric: Boolean) {
        require(pin.length >= 4) { "Passcode must be at least 4 digits" }
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hash(pin, salt)
        store.saveCredentials(salt, hash, enableBiometric)
        _hasPasscode.value = true
        _biometricEnabled.value = enableBiometric
        failedAttempts = 0
        lockedOutUntilMs = 0L
    }

    fun verifyPasscode(pin: String): Boolean {
        val now = clock()
        if (now < lockedOutUntilMs) return false
        val salt = store.getSalt() ?: return false
        val expected = store.getHash() ?: return false
        val ok = PinHasher.verify(pin, salt, expected)
        if (ok) {
            failedAttempts = 0
            lockedOutUntilMs = 0L
        } else {
            failedAttempts += 1
            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockedOutUntilMs = now + LOCKOUT_DURATION_MS
                failedAttempts = 0
            }
        }
        return ok
    }

    fun setBiometricEnabled(enabled: Boolean) {
        store.setBiometricEnabled(enabled)
        _biometricEnabled.value = enabled
    }

    fun isNoteUnlocked(noteId: String): Boolean = noteId in _unlockedNoteIds.value

    fun markUnlocked(noteId: String) {
        _unlockedNoteIds.value = _unlockedNoteIds.value + noteId
    }

    fun lockNoteSession(noteId: String) {
        _unlockedNoteIds.value = _unlockedNoteIds.value - noteId
    }

    fun lockAllSessions() {
        _unlockedNoteIds.value = emptySet()
    }

    fun clearPasscode() {
        store.clear()
        _hasPasscode.value = false
        _biometricEnabled.value = false
        _unlockedNoteIds.value = emptySet()
        failedAttempts = 0
        lockedOutUntilMs = 0L
    }

    companion object {
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L
    }
}
