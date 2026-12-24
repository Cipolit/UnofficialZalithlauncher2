package com.movtery.zalithlauncher.game.recording

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.GameUiSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Game recordings live in `files/recordings`; frames are captured by [GameRecorder] (game process). */
object ScreenRecorder {
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    fun dir(): File = File(PathManager.DIR_FILES_EXTERNAL, "recordings").apply { mkdirs() }

    private fun newFile(): File {
        val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(dir(), "rec_$name.mp4")
    }

    fun list(): List<File> =
        dir().listFiles { f -> f.isFile && f.extension == "mp4" }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

    /** the system consent dialog, needed only to capture the game's sound */
    fun permissionIntent(context: Context): Intent =
        (context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager).createScreenCaptureIntent()

    fun onPermissionResult(context: Context, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK || data == null) return
        RecordingService.start(context, resultCode, data)
    }

    /** @param projection when null the video has no sound */
    fun start(context: Context, projection: MediaProjection? = null): Boolean {
        val appContext = context.applicationContext
        val started = GameRecorder.start(
            newFile(),
            RecorderConfig(
                resolution = GameUiSettings.recorderResolution.getValue(),
                frameRate = GameUiSettings.recorderFrameRate.getValue(),
                showControls = GameUiSettings.recorderShowControls.getValue()
            ),
            projection
        ) {
            _isRecording.value = false
            _isPaused.value = false
            RecordingService.stop(appContext)
        }
        if (started) _isRecording.value = true
        return started
    }

    fun togglePause() {
        if (!_isRecording.value) return
        if (_isPaused.value) GameRecorder.resume() else GameRecorder.pause()
        _isPaused.value = !_isPaused.value
    }

    fun stop() {
        GameRecorder.stop()
    }

    /** for process exit: the MP4 is unplayable unless the muxer finishes first */
    fun stopAndWait() {
        GameRecorder.stop()?.join(5_000L)
    }
}
