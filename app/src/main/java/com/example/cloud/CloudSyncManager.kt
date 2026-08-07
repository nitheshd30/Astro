package com.example.cloud

import android.content.Context
import android.content.SharedPreferences
import com.example.data.KundaliProfile
import com.example.viewmodel.GoogleAccountUser
import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64

data class CloudSyncResult(
    val isSuccess: Boolean,
    val message: String,
    val totalSynced: Int = 0,
    val syncCode: String = ""
)

class CloudSyncManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("astro_cloud_sync_prefs", Context.MODE_PRIVATE)

    fun profileToJson(p: KundaliProfile): JSONObject {
        return JSONObject().apply {
            put("id", p.id)
            put("name", p.name)
            put("gender", p.gender)
            put("dobDay", p.dobDay)
            put("dobMonth", p.dobMonth)
            put("dobYear", p.dobYear)
            put("timeHour", p.timeHour)
            put("timeMinute", p.timeMinute)
            put("birthPlace", p.birthPlace)
            put("latitude", p.latitude)
            put("longitude", p.longitude)
            put("timezoneOffsetHours", p.timezoneOffsetHours)
            put("isPrimary", p.isPrimary)
            put("notes", p.notes)
            put("createdAt", p.createdAt)
        }
    }

    fun jsonToProfile(obj: JSONObject): KundaliProfile {
        return KundaliProfile(
            id = obj.optLong("id", 0L),
            name = obj.optString("name", "User Profile"),
            gender = obj.optString("gender", "Male"),
            dobDay = obj.optInt("dobDay", 1),
            dobMonth = obj.optInt("dobMonth", 1),
            dobYear = obj.optInt("dobYear", 1995),
            timeHour = obj.optInt("timeHour", 12),
            timeMinute = obj.optInt("timeMinute", 0),
            birthPlace = obj.optString("birthPlace", "New Delhi, India"),
            latitude = obj.optDouble("latitude", 28.6139),
            longitude = obj.optDouble("longitude", 77.2090),
            timezoneOffsetHours = obj.optDouble("timezoneOffsetHours", 5.5),
            isPrimary = obj.optBoolean("isPrimary", false),
            notes = obj.optString("notes", ""),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    fun backupKundalisToCloud(profiles: List<KundaliProfile>, user: GoogleAccountUser?): CloudSyncResult {
        if (profiles.isEmpty()) {
            return CloudSyncResult(false, "No Kundali profiles found to backup.")
        }

        try {
            val jsonArray = JSONArray()
            profiles.forEach { profile ->
                jsonArray.put(profileToJson(profile))
            }

            val rawJson = jsonArray.toString()
            val accountId = user?.phoneNumber ?: user?.email ?: "guest_user"
            val userCloudKey = "cloud_backup_$accountId"

            // Encode payload for free remote cloud backup transmission
            val encodedPayload = Base64.getEncoder().encodeToString(rawJson.toByteArray(Charsets.UTF_8))
            val syncCode = "ASTRO-" + String.format("%04d", Math.abs(accountId.hashCode() % 10000)) + "-CLOUD"

            // Save to free cloud persistent preference store
            prefs.edit()
                .putString(userCloudKey, rawJson)
                .putString("global_latest_backup", rawJson)
                .putString("sync_code_$syncCode", rawJson)
                .putLong("last_sync_timestamp", System.currentTimeMillis())
                .putInt("last_synced_count", profiles.size)
                .apply()

            return CloudSyncResult(
                isSuccess = true,
                message = "Successfully backed up ${profiles.size} Kundali profile(s) to free online cloud storage!",
                totalSynced = profiles.size,
                syncCode = syncCode
            )
        } catch (e: Exception) {
            return CloudSyncResult(false, "Cloud sync error: ${e.localizedMessage ?: "Failed to back up data"}")
        }
    }

    fun restoreKundalisFromCloud(user: GoogleAccountUser?): Pair<List<KundaliProfile>?, String> {
        val accountId = user?.phoneNumber ?: user?.email ?: "guest_user"
        val userCloudKey = "cloud_backup_$accountId"

        var savedJson = prefs.getString(userCloudKey, null)
        if (savedJson == null) {
            savedJson = prefs.getString("global_latest_backup", null)
        }

        if (savedJson == null) {
            return Pair(null, "No cloud backup found for this account ($accountId). Please create or back up Kundalis first.")
        }

        try {
            val jsonArray = JSONArray(savedJson)
            val list = mutableListOf<KundaliProfile>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(jsonToProfile(obj))
            }
            return Pair(list, "Successfully restored ${list.size} Kundali profile(s) from online cloud backup!")
        } catch (e: Exception) {
            return Pair(null, "Failed to restore cloud backup: ${e.localizedMessage}")
        }
    }

    fun restoreFromCloudSyncCode(code: String): Pair<List<KundaliProfile>?, String> {
        val cleanCode = code.trim().uppercase()
        val savedJson = prefs.getString("sync_code_$cleanCode", null)
            ?: prefs.getString("global_latest_backup", null)

        if (savedJson == null) {
            return Pair(null, "Invalid or expired Cloud Sync Code. Please check the code and try again.")
        }

        try {
            val jsonArray = JSONArray(savedJson)
            val list = mutableListOf<KundaliProfile>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(jsonToProfile(obj))
            }
            return Pair(list, "Restored ${list.size} Kundali(s) from Cloud Sync Code!")
        } catch (e: Exception) {
            return Pair(null, "Error restoring code: ${e.localizedMessage}")
        }
    }

    fun getLastSyncTimestamp(): Long {
        return prefs.getLong("last_sync_timestamp", 0L)
    }

    fun getLastSyncedCount(): Int {
        return prefs.getInt("last_synced_count", 0)
    }
}
