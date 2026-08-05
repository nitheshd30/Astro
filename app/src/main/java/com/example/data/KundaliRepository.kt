package com.example.data

import kotlinx.coroutines.flow.Flow

class KundaliRepository(
    private val dao: KundaliDao,
    private val chatDao: ChatMessageDao? = null
) {
    val allProfiles: Flow<List<KundaliProfile>> = dao.getAllProfiles()
    val primaryProfile: Flow<KundaliProfile?> = dao.getPrimaryProfile()

    fun getProfile(id: Long): Flow<KundaliProfile?> = dao.getProfileById(id)

    suspend fun getProfileDirect(id: Long): KundaliProfile? = dao.getProfileByIdDirect(id)

    // Chat History Persistence Methods
    fun getChatMessages(profileId: Long): Flow<List<ChatMessageEntity>>? {
        return chatDao?.getMessagesForProfile(profileId)
    }

    suspend fun getChatMessagesDirect(profileId: Long): List<ChatMessageEntity> {
        return chatDao?.getMessagesForProfileDirect(profileId) ?: emptyList()
    }

    suspend fun insertChatMessage(profileId: Long, sender: String, text: String): Long {
        val entity = ChatMessageEntity(
            profileId = profileId,
            sender = sender,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        return chatDao?.insertMessage(entity) ?: 0L
    }

    suspend fun clearChatMessages(profileId: Long) {
        chatDao?.clearMessagesForProfile(profileId)
    }

    suspend fun insertProfile(profile: KundaliProfile): Long {
        val newId = dao.insertProfile(profile)
        // If it's marked primary or it's the first profile, set it primary
        if (profile.isPrimary) {
            dao.setPrimaryProfile(newId)
        }
        return newId
    }

    suspend fun updateProfile(profile: KundaliProfile) {
        dao.updateProfile(profile)
        if (profile.isPrimary) {
            dao.setPrimaryProfile(profile.id)
        }
    }

    suspend fun setPrimary(profileId: Long) {
        dao.setPrimaryProfile(profileId)
    }

    suspend fun deleteProfile(profile: KundaliProfile) {
        dao.deleteProfile(profile)
    }
}
