package com.movtery.zalithlauncher.game.recording

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.notification.NOTIFICATION_ID_RECORDING
import com.movtery.zalithlauncher.notification.NotificationChannelData
import com.movtery.zalithlauncher.utils.logging.Logger

private const val TAG = "RecordingService"
private const val ACTION_START = "com.movtery.zalithlauncher.recording.START"
private const val EXTRA_CODE = "code"
private const val EXTRA_DATA = "data"

/**
 * Holds the MediaProjection while recording. Android only lets an app capture its own sound
 * through one, and it must be created under a mediaProjection foreground service.
 */
class RecordingService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action != ACTION_START) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundNotification()
        val data = intent.getParcelableExtra<Intent>(EXTRA_DATA)
        if (data == null || !begin(intent.getIntExtra(EXTRA_CODE, 0), data)) stopSelf()
        return START_NOT_STICKY
    }

    private fun startForegroundNotification() {
        val notification: Notification = NotificationCompat.Builder(this, NotificationChannelData.RECORDING_CHANNEL.channelId)
            .setContentTitle(getString(R.string.recording_notification))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID_RECORDING, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIFICATION_ID_RECORDING, notification)
        }
    }

    private fun begin(code: Int, data: Intent): Boolean = try {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val projection = manager.getMediaProjection(code, data) ?: error("MediaProjection unavailable")
        projection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() = ScreenRecorder.stop()
        }, Handler(Looper.getMainLooper()))
        //GameRecorder stops the projection when the video is saved
        ScreenRecorder.start(this, projection).also { if (!it) projection.stop() }
    } catch (e: Exception) {
        Logger.error(TAG, "Failed to start recording", e)
        false
    }

    companion object {
        fun start(context: Context, resultCode: Int, data: Intent) {
            context.startForegroundService(
                Intent(context, RecordingService::class.java)
                    .setAction(ACTION_START)
                    .putExtra(EXTRA_CODE, resultCode)
                    .putExtra(EXTRA_DATA, data)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, RecordingService::class.java))
        }
    }
}
