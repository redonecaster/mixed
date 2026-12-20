package com.redonecaster.screencroprecorder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File

class RecordingService : Service() {
    companion object {
        const val ACTION_START = "com.redonecaster.screencroprecorder.START"
        const val ACTION_STOP = "com.redonecaster.screencroprecorder.STOP"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "result_data"
        private const val CHANNEL_ID = "screen_recording"
        private const val NOTIFICATION_ID = 72
    }

    private var recorder: MediaRecorder? = null
    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopRecording()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_START) {
            startForegroundCompat()
            try {
                val code = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
                @Suppress("DEPRECATION")
                val data = intent.getParcelableExtra<Intent>(EXTRA_DATA) ?: run { stopSelf(); return START_NOT_STICKY }
                startRecording(code, data)
            } catch (_: Exception) {
                stopRecording()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundCompat() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "تسجيل الشاشة", NotificationManager.IMPORTANCE_LOW))
        }
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL_ID).setContentTitle("ScreenCrop Recorder")
                .setContentText("التسجيل جارٍ").setSmallIcon(android.R.drawable.presence_video_online).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setContentTitle("ScreenCrop Recorder")
                .setContentText("التسجيل جارٍ").setSmallIcon(android.R.drawable.presence_video_online).build()
        }
        if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        else startForeground(NOTIFICATION_ID, notification)
    }

    private fun startRecording(resultCode: Int, data: Intent) {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        val width = metrics.widthPixels / 2 * 2
        val height = metrics.heightPixels / 2 * 2
        val density = metrics.densityDpi

        val folder = File(getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES), "ScreenCrop").apply { mkdirs() }
        val output = File(folder, "recording_${System.currentTimeMillis()}.mp4")
        val video = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(this) else @Suppress("DEPRECATION") MediaRecorder()
        recorder = video
        video.setVideoSource(MediaRecorder.VideoSource.SURFACE)
        video.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        video.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
        video.setVideoSize(width, height)
        video.setVideoFrameRate(30)
        video.setVideoEncodingBitRate(6_000_000)
        video.setOutputFile(output.absolutePath)
        video.prepare()

        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = manager.getMediaProjection(resultCode, data)
        display = projection?.createVirtualDisplay(
            "ScreenCropRecorder", width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, video.surface, null, null
        )
        video.start()
    }

    private fun stopRecording() {
        try { recorder?.stop() } catch (_: Exception) { }
        try { display?.release() } catch (_: Exception) { }
        try { projection?.stop() } catch (_: Exception) { }
        try { recorder?.reset(); recorder?.release() } catch (_: Exception) { }
        recorder = null
        display = null
        projection = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        stopRecording()
        super.onDestroy()
    }
}
