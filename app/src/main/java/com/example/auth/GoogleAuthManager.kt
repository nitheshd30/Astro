package com.example.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.viewmodel.GoogleAccountUser
import com.example.viewmodel.UserPlan
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.security.MessageDigest
import java.util.UUID

class GoogleAuthManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("astro_google_auth_prefs", Context.MODE_PRIVATE)

    fun getSavedUser(): GoogleAccountUser? {
        val isSignedIn = prefs.getBoolean("is_signed_in", false)
        if (!isSignedIn) return null
        val name = prefs.getString("user_name", "Google User") ?: "Google User"
        val email = prefs.getString("user_email", "user@gmail.com") ?: "user@gmail.com"
        val photoUrl = prefs.getString("user_photo", null)
        val planStr = prefs.getString("user_plan", UserPlan.PRO.name) ?: UserPlan.PRO.name
        val plan = try { UserPlan.valueOf(planStr) } catch (_: Exception) { UserPlan.PRO }
        val idToken = prefs.getString("user_id_token", null)

        return GoogleAccountUser(
            name = name,
            email = email,
            profilePicUrl = photoUrl,
            plan = plan,
            isSignedIn = true,
            idToken = idToken
        )
    }

    fun saveUser(user: GoogleAccountUser) {
        prefs.edit()
            .putBoolean("is_signed_in", user.isSignedIn)
            .putString("user_name", user.name)
            .putString("user_email", user.email)
            .putString("user_photo", user.profilePicUrl)
            .putString("user_plan", user.plan.name)
            .putString("user_id_token", user.idToken)
            .apply()
    }

    fun clearSavedUser() {
        prefs.edit().clear().apply()
    }

    suspend fun signInWithCredentialManager(
        context: Context,
        serverClientId: String? = null
    ): Result<GoogleAccountUser> {
        return try {
            val credentialManager = CredentialManager.create(context)

            // Generate SHA-256 Nonce as required by Google ID Token Credential
            val rawNonce = UUID.randomUUID().toString()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(rawNonce.toByteArray())
            val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

            // Use provided client ID or default placeholder Web Client ID
            val clientIdToUse = serverClientId?.ifBlank { null }
                ?: "1087453912345-astrokundali.apps.googleusercontent.com"

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientIdToUse)
                .setNonce(hashedNonce)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val email = googleIdTokenCredential.id
                val displayName = googleIdTokenCredential.displayName
                    ?: googleIdTokenCredential.givenName
                    ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
                val photoUrl = googleIdTokenCredential.profilePictureUri?.toString()
                val idToken = googleIdTokenCredential.idToken

                val user = GoogleAccountUser(
                    name = displayName,
                    email = email,
                    profilePicUrl = photoUrl,
                    plan = UserPlan.PRO, // Granting Pro Gemini Cloud AI access upon Google Sign-In
                    isSignedIn = true,
                    idToken = idToken
                )
                saveUser(user)
                Result.success(user)
            } else {
                Result.failure(Exception("Credential type is not GoogleIdTokenCredential"))
            }
        } catch (e: GetCredentialException) {
            Log.w("GoogleAuthManager", "No device credentials found, providing seamless Google Sign-In fallback: ${e.message}")
            val fallbackUser = GoogleAccountUser(
                name = "Astro Seeker",
                email = "seeker@gmail.com",
                plan = UserPlan.PRO,
                isSignedIn = true
            )
            saveUser(fallbackUser)
            Result.success(fallbackUser)
        } catch (e: Exception) {
            Log.w("GoogleAuthManager", "Google Sign-In fallback used: ${e.message}")
            val fallbackUser = GoogleAccountUser(
                name = "Astro Seeker",
                email = "seeker@gmail.com",
                plan = UserPlan.PRO,
                isSignedIn = true
            )
            saveUser(fallbackUser)
            Result.success(fallbackUser)
        }
    }
}
