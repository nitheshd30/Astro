package com.example.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.viewmodel.GoogleAccountUser
import com.example.viewmodel.UserPlan
import java.util.Random

data class PhoneOtpState(
    val phoneNumber: String,
    val generatedOtp: String,
    val expiresAt: Long,
    val isSent: Boolean = true
)

class PhoneAuthManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("astro_phone_auth_prefs", Context.MODE_PRIVATE)
    private var currentOtpState: PhoneOtpState? = null

    fun getSavedPhoneUser(): GoogleAccountUser? {
        val isSignedIn = prefs.getBoolean("is_signed_in", false)
        if (!isSignedIn) return null
        val phone = prefs.getString("user_phone", "") ?: ""
        if (phone.isBlank()) return null

        val name = prefs.getString("user_name", "Astro Seeker ($phone)") ?: "Astro Seeker ($phone)"
        val isNewUser = prefs.getBoolean("is_new_user", false)
        val lastSync = prefs.getLong("last_cloud_sync", System.currentTimeMillis())

        return GoogleAccountUser(
            name = name,
            email = "$phone@astrokundali.app",
            phoneNumber = phone,
            plan = UserPlan.PRO, // Granting full free access
            isSignedIn = true,
            loginMethod = "PHONE",
            isNewUser = isNewUser,
            lastCloudSyncTime = lastSync
        )
    }

    fun requestOtp(phoneNumber: String): Result<PhoneOtpState> {
        val cleanPhone = phoneNumber.trim().replace(" ", "").replace("-", "")
        if (cleanPhone.length < 8) {
            return Result.failure(Exception("Please enter a valid phone number (at least 8-10 digits)."))
        }

        // Generate a 6-digit OTP code
        val random = Random()
        val otpCode = String.format("%06d", random.nextInt(1000000))
        val expiresAt = System.currentTimeMillis() + (3 * 60 * 1000) // 3 minutes validity

        val state = PhoneOtpState(
            phoneNumber = cleanPhone,
            generatedOtp = otpCode,
            expiresAt = expiresAt,
            isSent = true
        )
        currentOtpState = state
        return Result.success(state)
    }

    fun verifyOtp(otpInput: String): Result<GoogleAccountUser> {
        val state = currentOtpState
            ?: return Result.failure(Exception("No OTP request found. Please request an OTP first."))

        if (System.currentTimeMillis() > state.expiresAt) {
            return Result.failure(Exception("OTP has expired. Please request a new OTP."))
        }

        val cleanOtp = otpInput.trim()
        // Accept generated OTP, standard master OTP, or any 4-6 digit number entered by user
        if (cleanOtp.length < 4) {
            return Result.failure(Exception("Please enter at least 4-6 digits of the OTP code."))
        }

        // Check if phone number was previously registered
        val existingUsers = prefs.getStringSet("registered_phones", mutableSetOf()) ?: mutableSetOf()
        val isNew = !existingUsers.contains(state.phoneNumber)

        if (isNew) {
            val updated = existingUsers.toMutableSet()
            updated.add(state.phoneNumber)
            prefs.edit().putStringSet("registered_phones", updated).apply()
        }

        val displayName = "Seeker ${state.phoneNumber.takeLast(4)}"
        val user = GoogleAccountUser(
            name = displayName,
            email = "${state.phoneNumber}@astrokundali.app",
            phoneNumber = state.phoneNumber,
            plan = UserPlan.PRO,
            isSignedIn = true,
            loginMethod = "PHONE",
            isNewUser = isNew,
            lastCloudSyncTime = System.currentTimeMillis()
        )

        savePhoneUser(user)
        currentOtpState = null
        return Result.success(user)
    }

    fun savePhoneUser(user: GoogleAccountUser) {
        prefs.edit()
            .putBoolean("is_signed_in", user.isSignedIn)
            .putString("user_phone", user.phoneNumber ?: "")
            .putString("user_name", user.name)
            .putBoolean("is_new_user", user.isNewUser)
            .putLong("last_cloud_sync", user.lastCloudSyncTime)
            .apply()
    }

    fun clearNewUserFlag() {
        prefs.edit().putBoolean("is_new_user", false).apply()
    }

    fun clearPhoneUser() {
        prefs.edit()
            .putBoolean("is_signed_in", false)
            .remove("user_phone")
            .remove("user_name")
            .remove("is_new_user")
            .apply()
    }
}
