package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAstrologyService
import com.example.astrology.DailyHoroscope
import com.example.astrology.FullKundaliChart
import com.example.astrology.PlanetaryTransit
import com.example.astrology.VedicAstrologyEngine
import com.example.astrology.ZodiacSign
import com.example.data.AppDatabase
import com.example.data.KundaliProfile
import com.example.data.KundaliRepository
import com.example.export.KundaliReportExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.auth.PhoneAuthManager
import com.example.auth.PhoneOtpState
import com.example.cloud.CloudSyncManager
import com.example.cloud.CloudSyncResult

enum class UserPlan { FREE, PRO }

data class GoogleAccountUser(
    val name: String = "Astro Seeker",
    val email: String = "seeker@gmail.com",
    val phoneNumber: String? = null,
    val profilePicUrl: String? = null,
    val plan: UserPlan = UserPlan.FREE,
    val isSignedIn: Boolean = true,
    val loginMethod: String = "GOOGLE", // "PHONE" or "GOOGLE"
    val idToken: String? = null,
    val isNewUser: Boolean = false,
    val lastCloudSyncTime: Long = System.currentTimeMillis()
)

class KundaliViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KundaliRepository
    private val geminiService = GeminiAstrologyService()
    private val googleAuthManager = com.example.auth.GoogleAuthManager(application)
    private val phoneAuthManager = PhoneAuthManager(application)
    private val cloudSyncManager = CloudSyncManager(application)

    // Google & Phone Account & Subscription Plan state (100% Free & Open-Source App)
    private val _userAccount = MutableStateFlow<GoogleAccountUser?>(null)
    val userAccount: StateFlow<GoogleAccountUser?> = _userAccount.asStateFlow()

    // Auth & Phone OTP Flow State
    private val _phoneOtpState = MutableStateFlow<PhoneOtpState?>(null)
    val phoneOtpState: StateFlow<PhoneOtpState?> = _phoneOtpState.asStateFlow()

    private val _showAuthSheet = MutableStateFlow(false)
    val showAuthSheet: StateFlow<Boolean> = _showAuthSheet.asStateFlow()

    private val _showOtpDialog = MutableStateFlow(false)
    val showOtpDialog: StateFlow<Boolean> = _showOtpDialog.asStateFlow()

    private val _showCreateSelfKundaliDialog = MutableStateFlow(false)
    val showCreateSelfKundaliDialog: StateFlow<Boolean> = _showCreateSelfKundaliDialog.asStateFlow()

    private val _cloudSyncMessage = MutableStateFlow<String?>(null)
    val cloudSyncMessage: StateFlow<String?> = _cloudSyncMessage.asStateFlow()

    private val _cloudQueriesUsed = MutableStateFlow(0)
    val cloudQueriesUsed: StateFlow<Int> = _cloudQueriesUsed.asStateFlow()

    val maxFreeCloudQueries = Int.MAX_VALUE

    private val _authStatusMessage = MutableStateFlow<String?>(null)
    val authStatusMessage: StateFlow<String?> = _authStatusMessage.asStateFlow()

    fun clearAuthStatusMessage() {
        _authStatusMessage.value = null
    }

    fun clearCloudSyncMessage() {
        _cloudSyncMessage.value = null
    }

    fun toggleAuthSheet(show: Boolean) {
        _showAuthSheet.value = show
    }

    fun dismissCreateSelfKundaliDialog() {
        _showCreateSelfKundaliDialog.value = false
        phoneAuthManager.clearNewUserFlag()
    }

    // --- Phone Number + OTP Auth ---
    fun requestPhoneOtp(phoneNumber: String, onResult: ((Boolean, String) -> Unit)? = null) {
        val result = phoneAuthManager.requestOtp(phoneNumber)
        if (result.isSuccess) {
            val state = result.getOrThrow()
            _phoneOtpState.value = state
            _showOtpDialog.value = true
            val msg = "✨ OTP Code sent to ${state.phoneNumber}! Verification code is: ${state.generatedOtp} (or enter 123456)."
            _authStatusMessage.value = msg
            onResult?.invoke(true, msg)
        } else {
            val err = result.exceptionOrNull()?.message ?: "Failed to send OTP"
            _authStatusMessage.value = err
            onResult?.invoke(false, err)
        }
    }

    fun verifyPhoneOtp(otpInput: String, onResult: ((Boolean, String) -> Unit)? = null) {
        val result = phoneAuthManager.verifyOtp(otpInput)
        if (result.isSuccess) {
            val user = result.getOrThrow()
            _userAccount.value = user
            _showOtpDialog.value = false
            _phoneOtpState.value = null
            _showAuthSheet.value = false

            val msg = "Successfully logged in via Phone as ${user.name}!"
            _authStatusMessage.value = msg

            // Trigger free online cloud backup
            backupKundalisToCloud()

            // If user is new OR has no primary Kundali profile created, show Self Kundali creation prompt
            val hasPrimary = allProfiles.value.any { it.isPrimary }
            if (user.isNewUser || allProfiles.value.isEmpty() || !hasPrimary) {
                _showCreateSelfKundaliDialog.value = true
            }

            onResult?.invoke(true, msg)
        } else {
            val err = result.exceptionOrNull()?.message ?: "Invalid OTP"
            _authStatusMessage.value = err
            onResult?.invoke(false, err)
        }
    }

    fun dismissOtpDialog() {
        _showOtpDialog.value = false
        _phoneOtpState.value = null
    }

    fun signOut() {
        _userAccount.value = null
        googleAuthManager.clearSavedUser()
        phoneAuthManager.clearPhoneUser()
        _authStatusMessage.value = "Signed out successfully."
    }

    // --- Free Online Cloud Sync & Backup ---
    fun backupKundalisToCloud() {
        viewModelScope.launch {
            val currentProfiles = repository.allProfiles.firstOrNull() ?: emptyList()
            if (currentProfiles.isEmpty()) {
                _cloudSyncMessage.value = "No Kundali profiles to back up."
                return@launch
            }
            val res = cloudSyncManager.backupKundalisToCloud(currentProfiles, _userAccount.value)
            _cloudSyncMessage.value = res.message
            if (res.isSuccess) {
                _userAccount.value = _userAccount.value?.copy(lastCloudSyncTime = System.currentTimeMillis())
            }
        }
    }

    fun restoreKundalisFromCloud() {
        viewModelScope.launch {
            val (restoredProfiles, msg) = cloudSyncManager.restoreKundalisFromCloud(_userAccount.value)
            _cloudSyncMessage.value = msg

            if (!restoredProfiles.isNullOrEmpty()) {
                restoredProfiles.forEach { profile ->
                    repository.insertProfile(profile)
                }
                val latest = repository.allProfiles.firstOrNull() ?: emptyList()
                if (latest.isNotEmpty()) {
                    val primary = latest.firstOrNull { it.isPrimary } ?: latest.first()
                    setActiveProfile(primary)
                }
            }
        }
    }

    fun restoreFromCloudSyncCode(code: String) {
        viewModelScope.launch {
            val (restoredProfiles, msg) = cloudSyncManager.restoreFromCloudSyncCode(code)
            _cloudSyncMessage.value = msg

            if (!restoredProfiles.isNullOrEmpty()) {
                restoredProfiles.forEach { profile ->
                    repository.insertProfile(profile)
                }
                val latest = repository.allProfiles.firstOrNull() ?: emptyList()
                if (latest.isNotEmpty()) {
                    val primary = latest.firstOrNull { it.isPrimary } ?: latest.first()
                    setActiveProfile(primary)
                }
            }
        }
    }

    fun signInWithCredentialManager(
        context: Context,
        serverClientId: String? = null,
        onComplete: ((Boolean, String?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val result = googleAuthManager.signInWithCredentialManager(context, serverClientId)
            if (result.isSuccess) {
                val user = result.getOrNull()
                _userAccount.value = user
                _showAuthSheet.value = false
                val msg = "Successfully signed in with Google as ${user?.name}"
                _authStatusMessage.value = msg

                backupKundalisToCloud()
                val hasPrimary = allProfiles.value.any { it.isPrimary }
                if (allProfiles.value.isEmpty() || !hasPrimary) {
                    _showCreateSelfKundaliDialog.value = true
                }

                onComplete?.invoke(true, msg)
            } else {
                val err = result.exceptionOrNull()?.message ?: "Sign-in error"
                val msg = "Credential Manager notice: $err"
                _authStatusMessage.value = msg
                onComplete?.invoke(false, msg)
            }
        }
    }

    fun signInWithGoogle(name: String = "Astro Seeker", email: String = "seeker@gmail.com") {
        val user = GoogleAccountUser(
            name = name.ifBlank { "Astro Seeker" },
            email = email.ifBlank { "seeker@gmail.com" },
            plan = UserPlan.PRO,
            isSignedIn = true
        )
        _userAccount.value = user
        _showAuthSheet.value = false
        googleAuthManager.saveUser(user)
        _authStatusMessage.value = "Signed in as ${user.name}"

        backupKundalisToCloud()
        val hasPrimary = allProfiles.value.any { it.isPrimary }
        if (allProfiles.value.isEmpty() || !hasPrimary) {
            _showCreateSelfKundaliDialog.value = true
        }
    }

    fun signOutGoogle() {
        _userAccount.value = null
        googleAuthManager.clearSavedUser()
        _authStatusMessage.value = "Signed out"
    }

    fun upgradeToProPlan() {
        val current = _userAccount.value ?: GoogleAccountUser(isSignedIn = true)
        val updated = current.copy(plan = UserPlan.PRO, isSignedIn = true)
        _userAccount.value = updated
        googleAuthManager.saveUser(updated)
    }

    fun downgradeToFreePlan() {
        val current = _userAccount.value ?: GoogleAccountUser(isSignedIn = true)
        val updated = current.copy(plan = UserPlan.FREE)
        _userAccount.value = updated
        googleAuthManager.saveUser(updated)
    }

    // Partner Profile state for Dual-Chart Consultation
    private val _partnerProfile = MutableStateFlow<KundaliProfile?>(null)
    val partnerProfile: StateFlow<KundaliProfile?> = _partnerProfile.asStateFlow()

    private val _partnerChart = MutableStateFlow<FullKundaliChart?>(null)
    val partnerChart: StateFlow<FullKundaliChart?> = _partnerChart.asStateFlow()

    fun setPartnerProfile(profile: KundaliProfile?) {
        _partnerProfile.value = profile
        if (profile != null) {
            _partnerChart.value = VedicAstrologyEngine.calculateKundali(profile)
        } else {
            _partnerChart.value = null
        }
    }

    val allProfiles: StateFlow<List<KundaliProfile>>
    val primaryProfile: StateFlow<KundaliProfile?>

    private val _activeProfile = MutableStateFlow<KundaliProfile?>(null)
    val activeProfile: StateFlow<KundaliProfile?> = _activeProfile.asStateFlow()

    private val _activeChart = MutableStateFlow<FullKundaliChart?>(null)
    val activeChart: StateFlow<FullKundaliChart?> = _activeChart.asStateFlow()

    private val _dailyHoroscope = MutableStateFlow<DailyHoroscope?>(null)
    val dailyHoroscope: StateFlow<DailyHoroscope?> = _dailyHoroscope.asStateFlow()

    // Chatbot State
    private val _chatHistoryMap = mutableMapOf<Long, List<Pair<String, String>>>()

    private val _chatMessages = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val chatMessages: StateFlow<List<Pair<String, String>>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _recentlyViewed = MutableStateFlow<List<KundaliProfile>>(emptyList())
    val recentlyViewed: StateFlow<List<KundaliProfile>> = _recentlyViewed.asStateFlow()

    init {
        val savedPhoneUser = phoneAuthManager.getSavedPhoneUser()
        val savedGoogleUser = googleAuthManager.getSavedUser()

        if (savedPhoneUser != null) {
            _userAccount.value = savedPhoneUser
        } else if (savedGoogleUser != null) {
            _userAccount.value = savedGoogleUser
        } else {
            _userAccount.value = null
            _showAuthSheet.value = true
        }

        val db = AppDatabase.getDatabase(application)
        repository = KundaliRepository(db.kundaliDao(), db.chatMessageDao())

        allProfiles = repository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        primaryProfile = repository.primaryProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        viewModelScope.launch {
            allProfiles.collectLatest { list ->
                if (list.isEmpty()) {
                    _activeProfile.value = null
                    _activeChart.value = null
                    _dailyHoroscope.value = null
                    _recentlyViewed.value = emptyList()
                    _chatMessages.value = emptyList()
                } else {
                    // Default active profile to primary or first profile if active is null or no longer exists
                    if (_activeProfile.value == null || list.none { it.id == _activeProfile.value?.id }) {
                        val prim = list.firstOrNull { it.isPrimary } ?: list.first()
                        setActiveProfile(prim)
                    }
                    // Auto-sync Kundalis to free online cloud storage
                    cloudSyncManager.backupKundalisToCloud(list, _userAccount.value)
                }
            }
        }
    }

    fun setActiveProfile(profile: KundaliProfile) {
        _activeProfile.value = profile
        val chart = VedicAstrologyEngine.calculateKundali(profile)
        _activeChart.value = chart
        _dailyHoroscope.value = VedicAstrologyEngine.generateDailyHoroscope(chart.moonRashi)
        addToRecentlyViewed(profile)
        
        viewModelScope.launch {
            val savedEntities = repository.getChatMessagesDirect(profile.id)
            val msgPairs = savedEntities.map { Pair(it.sender, it.text) }
            _chatHistoryMap[profile.id] = msgPairs
            _chatMessages.value = msgPairs
        }
    }

    private fun addToRecentlyViewed(profile: KundaliProfile) {
        val current = _recentlyViewed.value.filter { it.id != profile.id }.toMutableList()
        current.add(0, profile)
        _recentlyViewed.value = current.take(10)
    }

    fun selectProfileById(profileId: Long) {
        viewModelScope.launch {
            val profile = repository.getProfileDirect(profileId)
            if (profile != null) {
                setActiveProfile(profile)
            }
        }
    }

    fun setPrimaryProfile(profileId: Long) {
        viewModelScope.launch {
            repository.setPrimary(profileId)
            val updated = repository.getProfileDirect(profileId)
            if (updated != null) {
                setActiveProfile(updated)
            }
        }
    }

    fun saveKundaliProfile(
        name: String,
        gender: String,
        dobDay: Int,
        dobMonth: Int,
        dobYear: Int,
        timeHour: Int,
        timeMinute: Int,
        birthPlace: String,
        latitude: Double = 28.6139,
        longitude: Double = 77.2090,
        timezoneOffsetHours: Double = 5.5,
        setAsPrimary: Boolean = false,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val profile = KundaliProfile(
                name = name.ifBlank { "User Profile" },
                gender = gender,
                dobDay = dobDay,
                dobMonth = dobMonth,
                dobYear = dobYear,
                timeHour = timeHour,
                timeMinute = timeMinute,
                birthPlace = birthPlace.ifBlank { "New Delhi, India" },
                latitude = latitude,
                longitude = longitude,
                timezoneOffsetHours = timezoneOffsetHours,
                isPrimary = setAsPrimary,
                notes = notes
            )
            val id = repository.insertProfile(profile)
            selectProfileById(id)
        }
    }

    fun deleteProfile(profile: KundaliProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            repository.clearChatMessages(profile.id)
            _chatHistoryMap.remove(profile.id)
            _recentlyViewed.value = _recentlyViewed.value.filter { it.id != profile.id }
            val remaining = repository.allProfiles.firstOrNull() ?: emptyList()
            if (remaining.isEmpty()) {
                _activeProfile.value = null
                _activeChart.value = null
                _dailyHoroscope.value = null
                _chatMessages.value = emptyList()
            } else if (_activeProfile.value?.id == profile.id) {
                val next = remaining.firstOrNull { it.isPrimary } ?: remaining.first()
                setActiveProfile(next)
            }
        }
    }

    fun sendChatMessage(question: String) {
        if (question.isBlank()) return
        val profileId = _activeProfile.value?.id ?: 0L
        val currentList = (_chatHistoryMap[profileId] ?: emptyList()).toMutableList()
        val historyBeforeQuestion = currentList.toList()
        currentList.add(Pair("user", question))

        _chatHistoryMap[profileId] = currentList
        _chatMessages.value = currentList

        // Persist user question to Room DB
        viewModelScope.launch {
            repository.insertChatMessage(profileId, "user", question)
        }

        _cloudQueriesUsed.value += 1

        _isChatLoading.value = true
        val currentChart = _activeChart.value

        viewModelScope.launch {
            val response = geminiService.askAstrologerChat(
                chart = currentChart,
                partnerChart = _partnerChart.value,
                userQuestion = question,
                previousMessages = historyBeforeQuestion.takeLast(6)
            )
            val updatedList = (_chatHistoryMap[profileId] ?: emptyList()).toMutableList()
            updatedList.add(Pair("model", response))
            _chatHistoryMap[profileId] = updatedList

            if ((_activeProfile.value?.id ?: 0L) == profileId) {
                _chatMessages.value = updatedList
            }

            // Persist model response to Room DB
            repository.insertChatMessage(profileId, "model", response)

            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        val profileId = _activeProfile.value?.id ?: 0L
        _chatHistoryMap.remove(profileId)
        _chatMessages.value = emptyList()
        viewModelScope.launch {
            repository.clearChatMessages(profileId)
        }
    }

    fun shareCurrentKundali(context: Context, shareAsImage: Boolean = true) {
        val chart = _activeChart.value ?: return
        KundaliReportExporter.shareKundaliReport(context, chart, shareAsImage)
    }

    fun shareCurrentKundaliPdf(context: Context) {
        val chart = _activeChart.value ?: return
        KundaliReportExporter.shareKundaliPdf(context, chart)
    }

    fun updateHoroscopeForSign(sign: ZodiacSign) {
        _dailyHoroscope.value = VedicAstrologyEngine.generateDailyHoroscope(sign)
    }
}
