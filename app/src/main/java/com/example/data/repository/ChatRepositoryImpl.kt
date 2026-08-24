package com.example.data.repository

import com.example.data.local.dao.ChatDao
import com.example.data.local.entities.ChatMessageEntity
import com.example.data.local.entities.ConversationEntity
import com.example.domain.models.ChatMessage
import com.example.domain.models.Conversation
import com.example.domain.models.MessageRole
import com.example.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepositoryImpl(
    private val chatDao: ChatDao
) : ChatRepository {

    override fun getMessages(conversationId: Long): Flow<List<ChatMessage>> {
        return chatDao.getMessagesForConversation(conversationId).map { list ->
            list.map { entity ->
                ChatMessage(
                    id = entity.id,
                    conversationId = entity.conversationId,
                    role = when (entity.role.uppercase()) {
                        "USER" -> MessageRole.USER
                        "LUMEN" -> MessageRole.LUMEN
                        else -> MessageRole.SYSTEM
                    },
                    text = entity.text,
                    imageBase64 = entity.imageBase64,
                    timestamp = entity.timestamp
                )
            }
        }
    }

    override suspend fun saveMessage(message: ChatMessage): Long {
        return chatDao.insertMessage(
            ChatMessageEntity(
                id = message.id,
                conversationId = message.conversationId,
                role = message.role.name,
                text = message.text,
                imageBase64 = message.imageBase64,
                timestamp = message.timestamp
            )
        )
    }

    override suspend fun clearMessages(conversationId: Long) {
        chatDao.deleteMessagesForConversation(conversationId)
    }

    override fun getConversations(): Flow<List<Conversation>> {
        return chatDao.getAllConversations().map { list ->
            list.map { entity ->
                Conversation(
                    id = entity.id,
                    title = entity.title,
                    preview = entity.preview,
                    updatedAt = entity.updatedAt
                )
            }
        }
    }

    override suspend fun createOrUpdateConversation(conversation: Conversation): Long {
        return chatDao.insertConversation(
            ConversationEntity(
                id = conversation.id,
                title = conversation.title,
                preview = conversation.preview,
                updatedAt = conversation.updatedAt
            )
        )
    }

    override suspend fun deleteConversation(id: Long) {
        chatDao.deleteMessagesForConversation(id)
        chatDao.deleteConversation(id)
    }
}
