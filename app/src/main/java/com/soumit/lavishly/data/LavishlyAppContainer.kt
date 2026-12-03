package com.soumit.lavishly.data

import android.content.Context
import com.soumit.lavishly.data.auth.AuthRepository
import com.soumit.lavishly.data.chat.ChatMessagesRepository
import com.soumit.lavishly.data.chats.ChatsRepository
import com.soumit.lavishly.data.telegram.TdlibAuthRepository
import com.soumit.lavishly.data.telegram.TdlibChatMessagesRepository
import com.soumit.lavishly.data.telegram.TdlibChatsRepository
import com.soumit.lavishly.data.telegram.TdlibClientManager
import com.soumit.lavishly.data.telegram.TelegramConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class LavishlyAppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val telegramConfig = TelegramConfig(appContext)
    val tdlibManager = TdlibClientManager(appContext, telegramConfig)

    val authRepository: AuthRepository = TdlibAuthRepository(tdlibManager)
    val chatsRepository: ChatsRepository = TdlibChatsRepository(tdlibManager)
    val chatMessagesRepository: ChatMessagesRepository = TdlibChatMessagesRepository(tdlibManager)

    val hasTelegramCredentials: StateFlow<Boolean> = telegramConfig.credentials
        .map { it != null }
        .stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = telegramConfig.hasCredentials
        )

    fun saveRuntimeTelegramCredentials(apiId: Int, apiHash: String) {
        telegramConfig.saveRuntimeCredentials(apiId, apiHash)
        tdlibManager.restartClient()
    }
}
