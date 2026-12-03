package com.soumit.lavishly.data.chat

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import java.io.File

data class RecordedVoiceNote(
    val filePath: String,
    val durationSeconds: Int
)

interface VoiceAudioManager {
    fun startRecording(): Boolean
    fun currentNormalizedAmplitude(): Float
    fun stopRecording(): RecordedVoiceNote?
    fun cancelRecording()
    fun startPlayback(filePath: String, onCompletion: () -> Unit): Boolean
    fun playbackProgress(): Float
    fun stopPlayback()
}

class AndroidVoiceAudioManager(context: Context) : VoiceAudioManager {

    private val appContext = context.applicationContext
    private var recorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var recordingStartElapsedMs: Long = 0L

    private var player: MediaPlayer? = null

    override fun startRecording(): Boolean {
        cancelRecording()
        return runCatching {
            val dir = File(appContext.cacheDir, "voice_notes").apply { mkdirs() }
            val useOgg = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            val ext = if (useOgg) "ogg" else "m4a"
            val file = File(dir, "voice_${System.currentTimeMillis()}.$ext")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            if (useOgg) {
                mr.setOutputFormat(MediaRecorder.OutputFormat.OGG)
                mr.setAudioEncoder(MediaRecorder.AudioEncoder.OPUS)
            } else {
                mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            }
            mr.setAudioEncodingBitRate(32_000)
            mr.setAudioSamplingRate(16_000)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()

            recorder = mr
            recordingFile = file
            recordingStartElapsedMs = SystemClock.elapsedRealtime()
            true
        }.getOrElse {
            releaseRecorder()
            recordingFile?.delete()
            recordingFile = null
            false
        }
    }

    override fun currentNormalizedAmplitude(): Float {
        val mr = recorder ?: return 0.25f
        val amp = runCatching { mr.maxAmplitude }.getOrDefault(0)
        return (amp / 16_000f).coerceIn(0.15f, 1.0f)
    }

    override fun stopRecording(): RecordedVoiceNote? {
        val file = recordingFile
        val elapsedSec = if (recordingStartElapsedMs > 0L) {
            ((SystemClock.elapsedRealtime() - recordingStartElapsedMs) / 1000L).toInt().coerceAtLeast(1)
        } else {
            1
        }
        val stoppedCleanly = runCatching {
            recorder?.stop()
            true
        }.getOrDefault(false)
        releaseRecorder()
        recordingFile = null
        recordingStartElapsedMs = 0L

        if (!stoppedCleanly || file == null || !file.exists() || file.length() <= 0L) {
            file?.delete()
            return null
        }
        return RecordedVoiceNote(
            filePath = file.absolutePath,
            durationSeconds = elapsedSec
        )
    }

    override fun cancelRecording() {
        runCatching { recorder?.stop() }
        releaseRecorder()
        recordingFile?.delete()
        recordingFile = null
        recordingStartElapsedMs = 0L
    }

    override fun startPlayback(filePath: String, onCompletion: () -> Unit): Boolean {
        stopPlayback()
        val file = File(filePath)
        if (!file.exists() || file.length() <= 0L) return false
        return runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                    onCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    onCompletion()
                    true
                }
                prepare()
                start()
            }
            player = mp
            true
        }.getOrElse {
            stopPlayback()
            false
        }
    }

    override fun playbackProgress(): Float {
        val mp = player ?: return 0f
        return runCatching {
            val dur = mp.duration
            if (dur <= 0) 0f else (mp.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
        }.getOrDefault(0f)
    }

    override fun stopPlayback() {
        runCatching {
            player?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        player = null
    }

    private fun releaseRecorder() {
        runCatching { recorder?.reset() }
        runCatching { recorder?.release() }
        recorder = null
    }
}
