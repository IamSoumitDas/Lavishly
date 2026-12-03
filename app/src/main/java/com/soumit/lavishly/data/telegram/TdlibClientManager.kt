package com.soumit.lavishly.data.telegram

import android.content.Context
import android.os.Build
import com.soumit.lavishly.BuildConfig
import dev.g000sha256.tdl.TdlClient
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.AuthorizationState
import dev.g000sha256.tdl.dto.AuthorizationStateClosed
import dev.g000sha256.tdl.dto.AuthorizationStateWaitTdlibParameters
import dev.g000sha256.tdl.dto.Update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale

class TdlibClientManager(
    private val context: Context,
    private val config: TelegramConfig
) {
    private val _authorizationState = MutableStateFlow<AuthorizationState?>(null)
    val authorizationState: StateFlow<AuthorizationState?> = _authorizationState.asStateFlow()

    private val _allUpdates = MutableSharedFlow<Update>(extraBufferCapacity = 256)
    val allUpdates: SharedFlow<Update> = _allUpdates.asSharedFlow()

    private val _lastInitError = MutableStateFlow<String?>(null)
    val lastInitError: StateFlow<String?> = _lastInitError.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        if (throwable !is CancellationException) {
            _lastInitError.value = throwable.message ?: throwable::class.java.simpleName
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    @Volatile
    private var activeClient: TdlClient? = null
    private var collectorJobs: List<Job> = emptyList()
    private val lock = Any()

    init {
        if (config.hasCredentials) {
            scope.launch {
                ensureClientCreated()
            }
        }
    }

    fun currentClientOrNull(): TdlClient? = activeClient

    fun ensureClientCreated(): TdlClient? {
        val creds = config.currentCredentials() ?: return null
        synchronized(lock) {
            activeClient?.let { return it }

            val client = try {
                TdlClient.create()
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                _lastInitError.value = "Failed to start TDLib: ${t.message ?: t::class.java.simpleName}"
                return null
            }
            activeClient = client

            val authJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
                client.authorizationStateUpdates.collect { update ->
                    handleAuthorizationState(client, creds, update.authorizationState)
                }
            }

            val allJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
                client.allUpdates.collect { update ->
                    _allUpdates.tryEmit(update)
                }
            }

            collectorJobs = listOf(authJob, allJob)

            scope.launch {
                try {
                    client.setLogVerbosityLevel(1)
                    when (val authRes = client.getAuthorizationState()) {
                        is TdlResult.Success -> {
                            handleAuthorizationState(client, creds, authRes.result)
                        }
                        is TdlResult.Failure -> {
                            _lastInitError.value = authRes.message
                        }
                    }
                } catch (t: Throwable) {
                    if (t is CancellationException) throw t
                    _lastInitError.value = "TDLib initialization error: ${t.message ?: t::class.java.simpleName}"
                }
            }
            return client
        }
    }

    fun restartClient() {
        synchronized(lock) {
            collectorJobs.forEach { it.cancel() }
            collectorJobs = emptyList()
            activeClient = null
            _authorizationState.value = null
            _lastInitError.value = null
        }
        scope.launch {
            ensureClientCreated()
        }
    }

    suspend fun awaitClientReadyForAuth(timeoutMs: Long = 10_000L): TdlClient? {
        val client = withContext(Dispatchers.IO) { ensureClientCreated() } ?: return null
        val current = _authorizationState.value
        if (current != null && current !is AuthorizationStateWaitTdlibParameters && current !is AuthorizationStateClosed) {
            return client
        }
        withTimeoutOrNull(timeoutMs) {
            _authorizationState.first { state ->
                state != null &&
                    state !is AuthorizationStateWaitTdlibParameters &&
                    state !is AuthorizationStateClosed
            }
        }
        return activeClient
    }

    private suspend fun handleAuthorizationState(
        client: TdlClient,
        creds: TelegramCredentials,
        state: AuthorizationState
    ) {
        _authorizationState.value = state
        when (state) {
            is AuthorizationStateWaitTdlibParameters -> {
                val dbDir = File(context.filesDir, "tdlib_db").apply { mkdirs() }
                val filesDir = File(context.filesDir, "tdlib_files").apply { mkdirs() }
                val result = client.setTdlibParameters(
                    useTestDc = false,
                    databaseDirectory = dbDir.absolutePath,
                    filesDirectory = filesDir.absolutePath,
                    databaseEncryptionKey = ByteArray(0),
                    useFileDatabase = true,
                    useChatInfoDatabase = true,
                    useMessageDatabase = true,
                    useSecretChats = true,
                    apiId = creds.apiId,
                    apiHash = creds.apiHash,
                    systemLanguageCode = Locale.getDefault().toLanguageTag().ifBlank { "en" },
                    deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Android" },
                    systemVersion = Build.VERSION.RELEASE ?: "Android",
                    applicationVersion = BuildConfig.VERSION_NAME
                )
                if (result is TdlResult.Failure) {
                    _lastInitError.value = "TDLib init failed (${result.code}): ${result.message}"
                } else {
                    _lastInitError.value = null
                }
            }

            is AuthorizationStateClosed -> {
                synchronized(lock) {
                    if (activeClient === client) {
                        collectorJobs.forEach { it.cancel() }
                        collectorJobs = emptyList()
                        activeClient = null
                    }
                }
                ensureClientCreated()
            }

            else -> Unit
        }
    }
}
