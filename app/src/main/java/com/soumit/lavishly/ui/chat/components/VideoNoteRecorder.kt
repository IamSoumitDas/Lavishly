package com.soumit.lavishly.ui.chat.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.util.Size
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.soumit.lavishly.data.chat.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.time.Duration.Companion.seconds

private const val MAX_VIDEO_NOTE_SECONDS = 60

@Composable
fun VideoNoteRecorderOverlay(
    accentColor: Color,
    onCancel: () -> Unit,
    onVideoRecorded: (videoPath: String, thumbnailPath: String?, durationSeconds: Int) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var useFrontCamera by remember { mutableStateOf(true) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isFinalizing by remember { mutableStateOf(false) }

    val controller = remember {
        VideoNoteCameraController(
            context = context,
            onRecordingError = { msg ->
                onError(msg)
                onCancel()
            }
        )
    }

    val finishAndSend: () -> Unit = finish@{
        if (isFinalizing) return@finish
        isFinalizing = true
        val recordedFile = controller.stopAndKeepFile()
        val duration = elapsedSeconds.coerceIn(1, MAX_VIDEO_NOTE_SECONDS)
        if (recordedFile == null || !recordedFile.exists() || recordedFile.length() <= 0L) {
            recordedFile?.delete()
            onError("Video note recording was too short")
            onCancel()
            return@finish
        }
        scope.launch {
            val thumbPath = extractVideoThumbnail(context, recordedFile)
            onVideoRecorded(recordedFile.absolutePath, thumbPath, duration)
        }
    }

    LaunchedEffect(useFrontCamera) {
        controller.restartWithCamera(useFrontCamera)
    }

    LaunchedEffect(Unit) {
        while (elapsedSeconds < MAX_VIDEO_NOTE_SECONDS) {
            delay(1.seconds)
            elapsedSeconds += 1
        }
        finishAndSend()
    }

    DisposableEffect(Unit) {
        onDispose {
            controller.release(deleteFile = !isFinalizing)
        }
    }

    val progress by animateFloatAsState(
        targetValue = (elapsedSeconds.toFloat() / MAX_VIDEO_NOTE_SECONDS.toFloat()).coerceIn(0f, 1f),
        label = "videoNoteRing"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935))
                    )
                    Text(
                        text = ChatMessage.formatDuration(elapsedSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "/ 1:00",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
            }

            Box(
                modifier = Modifier.size(256.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    surface: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    controller.attachTextureView(this@apply, useFrontCamera)
                                }

                                override fun onSurfaceTextureSizeChanged(
                                    surface: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) = Unit

                                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                    controller.detachSurface()
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                            }
                        }
                    },
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1E24))
                )

                Canvas(modifier = Modifier.size(254.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.2f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx())
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .clickable {
                            controller.release(deleteFile = true)
                            onCancel()
                        },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cancel video note",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isFinalizing) { finishAndSend() },
                    shape = CircleShape,
                    color = accentColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send video note",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isFinalizing) {
                            useFrontCamera = !useFrontCamera
                        },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Cameraswitch,
                            contentDescription = "Switch camera",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

private class VideoNoteCameraController(
    context: Context,
    private val onRecordingError: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private var backgroundThread: HandlerThread? = null
    private var backgroundHandler: Handler? = null
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var mediaRecorder: MediaRecorder? = null
    private var textureView: TextureView? = null
    private var outputFile: File? = null
    private var isRecordingStarted = false
    private var pendingFrontFacing = true

    fun attachTextureView(view: TextureView, frontFacing: Boolean) {
        textureView = view
        pendingFrontFacing = frontFacing
        openAndStart(frontFacing)
    }

    fun detachSurface() {
        textureView = null
    }

    fun restartWithCamera(frontFacing: Boolean) {
        if (pendingFrontFacing == frontFacing && cameraDevice != null) return
        pendingFrontFacing = frontFacing
        if (textureView?.isAvailable == true) {
            closeCameraOnly(deleteOutput = true)
            openAndStart(frontFacing)
        }
    }

    @SuppressLint("MissingPermission")
    private fun openAndStart(frontFacing: Boolean) {
        val manager = cameraManager
        val tv = textureView
        if (manager == null || tv == null || !tv.isAvailable) return

        ensureBackgroundThread()
        val cameraId = selectCameraId(manager, frontFacing)
        if (cameraId == null) {
            onRecordingError("No camera available for video note")
            return
        }

        val characteristics = runCatching { manager.getCameraCharacteristics(cameraId) }.getOrNull()
        val map = characteristics?.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        val chosenSize = chooseVideoSize(map?.getOutputSizes(MediaRecorder::class.java))
        val sensorOrientation = characteristics?.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 90
        val orientationHint = if (frontFacing) {
            (sensorOrientation + 180) % 360
        } else {
            sensorOrientation
        }

        runCatching {
            manager.openCamera(
                cameraId,
                object : CameraDevice.StateCallback() {
                    override fun onOpened(camera: CameraDevice) {
                        cameraDevice = camera
                        startRecordingSession(camera, tv, chosenSize, orientationHint)
                    }

                    override fun onDisconnected(camera: CameraDevice) {
                        camera.close()
                        cameraDevice = null
                    }

                    override fun onError(camera: CameraDevice, error: Int) {
                        camera.close()
                        cameraDevice = null
                        onRecordingError("Camera error ($error)")
                    }
                },
                backgroundHandler
            )
        }.onFailure {
            onRecordingError("Unable to open camera")
        }
    }

    private fun startRecordingSession(
        camera: CameraDevice,
        tv: TextureView,
        videoSize: Size,
        orientationHint: Int
    ) {
        val surfaceTex = tv.surfaceTexture ?: return
        surfaceTex.setDefaultBufferSize(videoSize.width, videoSize.height)
        val previewSurface = Surface(surfaceTex)

        val dir = File(appContext.cacheDir, "video_notes").apply { mkdirs() }
        val file = File(dir, "vnote_${System.currentTimeMillis()}.mp4")
        outputFile = file

        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        val prepared = runCatching {
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setOutputFile(file.absolutePath)
            mr.setVideoEncodingBitRate(950_000)
            mr.setVideoFrameRate(30)
            mr.setVideoSize(videoSize.width, videoSize.height)
            mr.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(64_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOrientationHint(orientationHint)
            mr.prepare()
            true
        }.getOrElse { false }

        if (!prepared) {
            runCatching { mr.reset(); mr.release() }
            file.delete()
            onRecordingError("Unable to initialize video recorder")
            return
        }
        mediaRecorder = mr
        val recorderSurface = mr.surface

        runCatching {
            val requestBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_RECORD).apply {
                addTarget(previewSurface)
                addTarget(recorderSurface)
            }

            @Suppress("DEPRECATION")
            camera.createCaptureSession(
                listOf(previewSurface, recorderSurface),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        if (cameraDevice == null) return
                        captureSession = session
                        runCatching {
                            session.setRepeatingRequest(requestBuilder.build(), null, backgroundHandler)
                            mr.start()
                            isRecordingStarted = true
                        }.onFailure {
                            onRecordingError("Failed to start video note capture")
                        }
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        onRecordingError("Camera session configuration failed")
                    }
                },
                backgroundHandler
            )
        }.onFailure {
            onRecordingError("Failed to start camera capture")
        }
    }

    fun stopAndKeepFile(): File? {
        val file = outputFile
        val stopped = if (isRecordingStarted) {
            runCatching {
                mediaRecorder?.stop()
                true
            }.getOrDefault(false)
        } else {
            false
        }
        isRecordingStarted = false
        closeCameraOnly(deleteOutput = !stopped)
        stopBackgroundThread()
        return if (stopped) file else null
    }

    fun release(deleteFile: Boolean) {
        if (isRecordingStarted) {
            runCatching { mediaRecorder?.stop() }
        }
        isRecordingStarted = false
        closeCameraOnly(deleteOutput = deleteFile)
        stopBackgroundThread()
    }

    private fun closeCameraOnly(deleteOutput: Boolean) {
        runCatching { captureSession?.close() }
        captureSession = null
        runCatching { cameraDevice?.close() }
        cameraDevice = null
        runCatching { mediaRecorder?.reset() }
        runCatching { mediaRecorder?.release() }
        mediaRecorder = null
        if (deleteOutput) {
            outputFile?.delete()
            outputFile = null
        }
    }

    private fun selectCameraId(manager: CameraManager, frontFacing: Boolean): String? {
        val targetLens = if (frontFacing) {
            CameraCharacteristics.LENS_FACING_FRONT
        } else {
            CameraCharacteristics.LENS_FACING_BACK
        }
        val ids = runCatching { manager.cameraIdList }.getOrNull().orEmpty()
        val exact = ids.firstOrNull { id ->
            runCatching {
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == targetLens
            }.getOrDefault(false)
        }
        return exact ?: ids.firstOrNull()
    }

    private fun chooseVideoSize(sizes: Array<Size>?): Size {
        val list = sizes?.toList().orEmpty()
        val square = list.firstOrNull { it.width == it.height && it.width in 320..640 }
        if (square != null) return square
        return list
            .filter { it.width in 320..720 && it.height in 240..720 }
            .minByOrNull { abs(it.width - 480) + abs(it.height - 480) }
            ?: Size(640, 480)
    }

    private fun ensureBackgroundThread() {
        if (backgroundThread != null) return
        backgroundThread = HandlerThread("LavishlyVideoNoteCam").apply { start() }
        backgroundHandler = Handler(backgroundThread!!.looper)
    }

    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        runCatching { backgroundThread?.join(300) }
        backgroundThread = null
        backgroundHandler = null
    }
}

private suspend fun extractVideoThumbnail(context: Context, videoFile: File): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(videoFile.absolutePath)
            val bitmap = retriever.getFrameAtTime(0L)
            retriever.release()
            if (bitmap != null) {
                val thumbFile = File(
                    File(context.cacheDir, "video_notes").apply { mkdirs() },
                    "vthumb_${System.currentTimeMillis()}.jpg"
                )
                FileOutputStream(thumbFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }
                bitmap.recycle()
                thumbFile.absolutePath
            } else null
        }.getOrNull()
    }
