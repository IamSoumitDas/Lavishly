package com.soumit.lavishly.data.telegram

import dev.g000sha256.tdl.TdlClient
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.AuthorizationStateClosed
import dev.g000sha256.tdl.dto.AuthorizationStateReady
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPhoneNumber
import dev.g000sha256.tdl.dto.Background
import dev.g000sha256.tdl.dto.BackgroundFill
import dev.g000sha256.tdl.dto.BackgroundFillFreeformGradient
import dev.g000sha256.tdl.dto.BackgroundFillGradient
import dev.g000sha256.tdl.dto.BackgroundFillSolid
import dev.g000sha256.tdl.dto.BackgroundTypeChatTheme
import dev.g000sha256.tdl.dto.BackgroundTypeFill
import dev.g000sha256.tdl.dto.BackgroundTypePattern
import dev.g000sha256.tdl.dto.BackgroundTypeWallpaper
import dev.g000sha256.tdl.dto.ChatBackground
import dev.g000sha256.tdl.dto.UpdateChatBackground
import dev.g000sha256.tdl.dto.UpdateDefaultBackground
import dev.g000sha256.tdl.dto.UpdateFile
import dev.g000sha256.tdl.dto.UpdateNewChat
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

sealed interface TelegramBackgroundKind {
    data class Wallpaper(
        val localPath: String?,
        val isBlurred: Boolean
    ) : TelegramBackgroundKind

    data class Fill(
        val colorsRgb: List<Int>,
        val rotationAngle: Int
    ) : TelegramBackgroundKind

    data class Pattern(
        val patternPath: String?,
        val colorsRgb: List<Int>,
        val rotationAngle: Int,
        val intensity: Int,
        val isInverted: Boolean
    ) : TelegramBackgroundKind

    data class ChatTheme(
        val themeName: String
    ) : TelegramBackgroundKind
}

data class TelegramBackgroundItem(
    val id: Long,
    val name: String,
    val isDark: Boolean,
    val isDefault: Boolean,
    val kind: TelegramBackgroundKind,
    val darkThemeDimming: Int = 0
)

class TdlibBackgroundsRepository(
    private val tdlibManager: TdlibClientManager
) {
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> }
    )

    private val rawInstalledLight = ConcurrentHashMap<Long, Background>()
    private val rawInstalledDark = ConcurrentHashMap<Long, Background>()
    private val rawChatBackgrounds = ConcurrentHashMap<Long, ChatBackground>()
    private val trackedFileIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var rawDefaultLight: Background? = null
    @Volatile
    private var rawDefaultDark: Background? = null

    private val _lightBackgrounds = MutableStateFlow<List<TelegramBackgroundItem>>(emptyList())
    val lightBackgrounds: StateFlow<List<TelegramBackgroundItem>> = _lightBackgrounds.asStateFlow()

    private val _darkBackgrounds = MutableStateFlow<List<TelegramBackgroundItem>>(emptyList())
    val darkBackgrounds: StateFlow<List<TelegramBackgroundItem>> = _darkBackgrounds.asStateFlow()

    private val _chatBackgrounds = MutableStateFlow<Map<Long, TelegramBackgroundItem>>(emptyMap())
    val chatBackgrounds: StateFlow<Map<Long, TelegramBackgroundItem>> = _chatBackgrounds.asStateFlow()

    init {
        observeAuth()
        observeUpdates()
    }

    private fun observeAuth() {
        scope.launch {
            tdlibManager.authorizationState.collect { state ->
                when (state) {
                    is AuthorizationStateReady -> refreshInstalledBackgrounds()
                    is AuthorizationStateClosed,
                    is AuthorizationStateWaitPhoneNumber -> {
                        rawInstalledLight.clear()
                        rawInstalledDark.clear()
                        rawChatBackgrounds.clear()
                        trackedFileIds.clear()
                        rawDefaultLight = null
                        rawDefaultDark = null
                        _lightBackgrounds.value = emptyList()
                        _darkBackgrounds.value = emptyList()
                        _chatBackgrounds.value = emptyMap()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun observeUpdates() {
        scope.launch {
            tdlibManager.allUpdates.collect { update ->
                when (update) {
                    is UpdateDefaultBackground -> {
                        if (update.forDarkTheme) {
                            rawDefaultDark = update.background
                        } else {
                            rawDefaultLight = update.background
                        }
                        update.background?.let(::prefetchBackgroundFile)
                        publishLists()
                    }
                    is UpdateChatBackground -> {
                        val bg = update.background
                        if (bg == null) {
                            rawChatBackgrounds.remove(update.chatId)
                        } else {
                            rawChatBackgrounds[update.chatId] = bg
                            prefetchBackgroundFile(bg.background)
                        }
                        publishChatBackgrounds()
                    }
                    is UpdateNewChat -> {
                        update.chat.background?.let { bg ->
                            rawChatBackgrounds[update.chat.id] = bg
                            prefetchBackgroundFile(bg.background)
                            publishChatBackgrounds()
                        }
                    }
                    is UpdateFile -> {
                        if (update.file.local.isDownloadingCompleted &&
                            trackedFileIds.contains(update.file.id)
                        ) {
                            publishLists()
                            publishChatBackgrounds()
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun refreshInstalledBackgrounds() {
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            fetchForTheme(client, forDarkTheme = false, target = rawInstalledLight)
            fetchForTheme(client, forDarkTheme = true, target = rawInstalledDark)
            publishLists()
        }
    }

    fun refreshChatBackground(chatId: Long) {
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            val res = client.getChat(chatId)
            if (res is TdlResult.Success) {
                val bg = res.result.background
                if (bg == null) {
                    rawChatBackgrounds.remove(chatId)
                } else {
                    rawChatBackgrounds[chatId] = bg
                    prefetchBackgroundFile(bg.background)
                }
                publishChatBackgrounds()
            }
        }
    }

    private suspend fun fetchForTheme(
        client: TdlClient,
        forDarkTheme: Boolean,
        target: ConcurrentHashMap<Long, Background>
    ) {
        val res = client.getInstalledBackgrounds(forDarkTheme = forDarkTheme)
        if (res is TdlResult.Success) {
            target.clear()
            res.result.backgrounds.forEach { bg ->
                target[bg.id] = bg
                prefetchBackgroundFile(bg)
            }
        }
    }

    private fun prefetchBackgroundFile(bg: Background) {
        val docFile = bg.document?.document ?: return
        trackedFileIds.add(docFile.id)
        tdlibManager.requestFileDownload(docFile, priority = 12)
    }

    private fun publishLists() {
        val light = buildList {
            rawDefaultLight?.let { add(mapBackground(it, dimming = 0)) }
            rawInstalledLight.values
                .filter { it.id != rawDefaultLight?.id }
                .forEach { add(mapBackground(it, dimming = 0)) }
        }
        val dark = buildList {
            rawDefaultDark?.let { add(mapBackground(it, dimming = 25)) }
            rawInstalledDark.values
                .filter { it.id != rawDefaultDark?.id }
                .forEach { add(mapBackground(it, dimming = 25)) }
        }
        _lightBackgrounds.value = light
        _darkBackgrounds.value = dark
    }

    private fun publishChatBackgrounds() {
        _chatBackgrounds.update {
            rawChatBackgrounds.mapValues { (_, chatBg) ->
                mapBackground(chatBg.background, dimming = chatBg.darkThemeDimming)
            }
        }
    }

    private fun mapBackground(bg: Background, dimming: Int): TelegramBackgroundItem {
        val localPath = bg.document?.document?.let { file ->
            if (file.local.isDownloadingCompleted && file.local.path.isNotBlank()) {
                file.local.path
            } else {
                tdlibManager.getCachedLocalFilePath(file.id)
            }
        }
        val kind = when (val t = bg.type) {
            is BackgroundTypeWallpaper -> TelegramBackgroundKind.Wallpaper(
                localPath = localPath,
                isBlurred = t.isBlurred
            )
            is BackgroundTypeFill -> {
                val (colors, angle) = extractFillColors(t.fill)
                TelegramBackgroundKind.Fill(colorsRgb = colors, rotationAngle = angle)
            }
            is BackgroundTypePattern -> {
                val (colors, angle) = extractFillColors(t.fill)
                TelegramBackgroundKind.Pattern(
                    patternPath = localPath,
                    colorsRgb = colors,
                    rotationAngle = angle,
                    intensity = t.intensity,
                    isInverted = t.isInverted
                )
            }
            is BackgroundTypeChatTheme -> TelegramBackgroundKind.ChatTheme(t.themeName)
            else -> TelegramBackgroundKind.Fill(listOf(0xFF1F3A52.toInt(), 0xFF0E1D2A.toInt()), 45)
        }
        return TelegramBackgroundItem(
            id = bg.id,
            name = bg.name.ifBlank { "Telegram Wallpaper" },
            isDark = bg.isDark,
            isDefault = bg.isDefault,
            kind = kind,
            darkThemeDimming = dimming
        )
    }

    private fun extractFillColors(fill: BackgroundFill): Pair<List<Int>, Int> = when (fill) {
        is BackgroundFillSolid -> listOf(fill.color or (0xFF shl 24)) to 0
        is BackgroundFillGradient -> listOf(
            fill.topColor or (0xFF shl 24),
            fill.bottomColor or (0xFF shl 24)
        ) to fill.rotationAngle
        is BackgroundFillFreeformGradient -> {
            val cols = fill.colors.map { it or (0xFF shl 24) }
                .ifEmpty { listOf(0xFF1E3A5F.toInt(), 0xFF2B5876.toInt()) }
            cols to 45
        }
        else -> listOf(0xFF1E3A5F.toInt(), 0xFF2B5876.toInt()) to 45
    }
}
