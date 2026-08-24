package com.example.domain.repository

import com.example.domain.models.ChatMessage
import com.example.domain.models.Conversation
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getMessages(conversationId: Long): Flow<List<ChatMessage>>
    suspend fun saveMessage(message: ChatMessage): Long
    suspend fun clearMessages(conversationId: Long)
    fun getConversations(): Flow<List<Conversation>>
    suspend fun createOrUpdateConversation(conversation: Conversation): Long
    suspend fun deleteConversation(id: Long)
}
