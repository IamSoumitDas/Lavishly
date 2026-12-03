package com.soumit.lavishly.data

import android.content.Context
import com.soumit.lavishly.data.auth.AuthRepository
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.auth.SimulatedTelegramAuthRepository
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.ChatMessagesRepository
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.ReplyPreview
import com.soumit.lavishly.data.chat.SimulatedChatMessagesRepository
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatsRepository
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.chats.SimulatedChatsRepository
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.telegram.TdlibAuthRepository
import com.soumit.lavishly.data.telegram.TdlibChatMessagesRepository
import com.soumit.lavishly.data.telegram.TdlibChatsRepository
import com.soumit.lavishly.data.telegram.TdlibClientManager
import com.soumit.lavishly.data.telegram.TelegramConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class LavishlyAppContainer(context: Context) {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val telegramConfig = TelegramConfig(context.applicationContext)
    val tdlibManager = TdlibClientManager(context.applicationContext, telegramConfig)

    private val simulatedAuthRepository = SimulatedTelegramAuthRepository()
    private val tdlibAuthRepository = TdlibAuthRepository(tdlibManager)

    private val simulatedChatsRepository = SimulatedChatsRepository()
    private val tdlibChatsRepository = TdlibChatsRepository(tdlibManager)

    private val simulatedChatMessagesRepository = SimulatedChatMessagesRepository()
    private val tdlibChatMessagesRepository = TdlibChatMessagesRepository(tdlibManager)

    private val _isDemoMode = MutableStateFlow(false)

    val hasTelegramCredentials: StateFlow<Boolean> = telegramConfig.credentials
        .combine(_isDemoMode) { creds, _ -> creds != null }
        .stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = telegramConfig.hasCredentials
        )

    private val useLiveTdlib: StateFlow<Boolean> = combine(
        telegramConfig.credentials,
        _isDemoMode
    ) { creds, demo -> creds != null && !demo }
        .stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = telegramConfig.hasCredentials
        )

    fun setDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
    }

    fun saveRuntimeTelegramCredentials(apiId: Int, apiHash: String) {
        telegramConfig.saveRuntimeCredentials(apiId, apiHash)
        _isDemoMode.value = false
        tdlibManager.restartClient()
    }

    private fun currentAuthRepo(): AuthRepository =
        if (telegramConfig.hasCredentials) tdlibAuthRepository else simulatedAuthRepository

    private fun currentChatsRepo(): ChatsRepository =
        if (useLiveTdlib.value) tdlibChatsRepository else simulatedChatsRepository

    private fun currentMessagesRepo(): ChatMessagesRepository =
        if (useLiveTdlib.value) tdlibChatMessagesRepository else simulatedChatMessagesRepository

    val authRepository: AuthRepository = object : AuthRepository {
        override val authStep: StateFlow<AuthStep> = telegramConfig.credentials
            .flatMapLatest { creds ->
                if (creds != null) tdlibAuthRepository.authStep else simulatedAuthRepository.authStep
            }
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = currentAuthRepo().authStep.value
            )

        override suspend fun requestPhoneCode(fullPhoneNumber: String) =
            currentAuthRepo().requestPhoneCode(fullPhoneNumber)

        override suspend fun requestQrCode() = currentAuthRepo().requestQrCode()
        override suspend fun refreshQrCode() = currentAuthRepo().refreshQrCode()
        override suspend fun confirmQrSignIn() = currentAuthRepo().confirmQrSignIn()
        override suspend fun switchToPhoneLogin() = currentAuthRepo().switchToPhoneLogin()
        override suspend fun submitOtpCode(code: String) = currentAuthRepo().submitOtpCode(code)
        override suspend fun resendOtpCode() = currentAuthRepo().resendOtpCode()
        override suspend fun submitPassword(password: String) = currentAuthRepo().submitPassword(password)
        override suspend fun completeRegistration(
            firstName: String,
            lastName: String,
            avatarColorHex: Long
        ) = currentAuthRepo().completeRegistration(firstName, lastName, avatarColorHex)

        override suspend fun signOut() = currentAuthRepo().signOut()
    }

    val chatsRepository: ChatsRepository = object : ChatsRepository {
        override val chats: StateFlow<List<ChatItem>> = useLiveTdlib
            .flatMapLatest { live ->
                if (live) tdlibChatsRepository.chats else simulatedChatsRepository.chats
            }
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = currentChatsRepo().chats.value
            )

        override val stories: StateFlow<List<StoryItem>> = useLiveTdlib
            .flatMapLatest { live ->
                if (live) tdlibChatsRepository.stories else simulatedChatsRepository.stories
            }
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = currentChatsRepo().stories.value
            )

        override val contacts: StateFlow<List<ContactItem>> = useLiveTdlib
            .flatMapLatest { live ->
                if (live) tdlibChatsRepository.contacts else simulatedChatsRepository.contacts
            }
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = currentChatsRepo().contacts.value
            )

        override fun togglePin(chatId: String) = currentChatsRepo().togglePin(chatId)
        override fun toggleMute(chatId: String) = currentChatsRepo().toggleMute(chatId)
        override fun toggleRead(chatId: String) = currentChatsRepo().toggleRead(chatId)
        override fun toggleArchive(chatId: String) = currentChatsRepo().toggleArchive(chatId)
        override fun deleteChat(chatId: String) = currentChatsRepo().deleteChat(chatId)
        override fun markChatRead(chatId: String) = currentChatsRepo().markChatRead(chatId)
        override fun updateChatLastMessage(
            chatId: String,
            lastMessage: String,
            timestamp: String,
            lastMessageFromMe: Boolean,
            deliveryStatus: MessageDeliveryStatus
        ) = currentChatsRepo().updateChatLastMessage(
            chatId,
            lastMessage,
            timestamp,
            lastMessageFromMe,
            deliveryStatus
        )

        override fun markStorySeen(storyId: String) = currentChatsRepo().markStorySeen(storyId)
        override fun startChatWithContact(contact: ContactItem) =
            currentChatsRepo().startChatWithContact(contact)

        override fun startSecretChatWithContact(contact: ContactItem) =
            currentChatsRepo().startSecretChatWithContact(contact)

        override fun updateSelfDestructTimer(chatId: String, seconds: Int) =
            currentChatsRepo().updateSelfDestructTimer(chatId, seconds)
    }

    val chatMessagesRepository: ChatMessagesRepository = object : ChatMessagesRepository {
        override val supportsSimulatedReplies: Boolean
            get() = !useLiveTdlib.value

        override fun observeMessages(chat: ChatItem): Flow<List<ChatMessage>> =
            useLiveTdlib.flatMapLatest { live ->
                if (live) {
                    tdlibChatMessagesRepository.observeMessages(chat)
                } else {
                    simulatedChatMessagesRepository.observeMessages(chat)
                }
            }

        override fun sendTextMessage(
            chatId: String,
            text: String,
            replyTo: ReplyPreview?,
            isSilent: Boolean,
            selfDestructSeconds: Int
        ) = currentMessagesRepo().sendTextMessage(chatId, text, replyTo, isSilent, selfDestructSeconds)

        override fun sendContentMessage(
            chatId: String,
            content: MessageContent,
            replyTo: ReplyPreview?,
            forwardedFrom: String?,
            selfDestructSeconds: Int
        ) = currentMessagesRepo().sendContentMessage(
            chatId,
            content,
            replyTo,
            forwardedFrom,
            selfDestructSeconds
        )

        override fun receiveSimulatedReply(
            chatId: String,
            senderName: String,
            senderColorHex: Long,
            text: String,
            selfDestructSeconds: Int
        ) = currentMessagesRepo().receiveSimulatedReply(
            chatId,
            senderName,
            senderColorHex,
            text,
            selfDestructSeconds
        )

        override fun editMessage(chatId: String, messageId: String, newText: String) =
            currentMessagesRepo().editMessage(chatId, messageId, newText)

        override fun deleteMessages(chatId: String, messageIds: Set<String>) =
            currentMessagesRepo().deleteMessages(chatId, messageIds)

        override fun toggleReaction(chatId: String, messageId: String, emoji: String) =
            currentMessagesRepo().toggleReaction(chatId, messageId, emoji)

        override fun togglePinMessage(chatId: String, messageId: String) =
            currentMessagesRepo().togglePinMessage(chatId, messageId)

        override fun votePoll(chatId: String, messageId: String, optionId: String) =
            currentMessagesRepo().votePoll(chatId, messageId, optionId)

        override fun markAllIncomingRead(chatId: String) =
            currentMessagesRepo().markAllIncomingRead(chatId)

        override fun clearHistory(chatId: String) =
            currentMessagesRepo().clearHistory(chatId)
    }
}
