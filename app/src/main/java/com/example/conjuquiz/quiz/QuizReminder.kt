package com.example.conjuquiz.quiz

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.conjuquiz.R

class QuizReminder(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)

        // make the "Quiz" folder for notifications
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel("quiz", "Quiz", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        // make the notification
        val notification = NotificationCompat.Builder(applicationContext, "quiz")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Unfinished quiz")
            .setContentText("Come back and finish your quiz!")
            .build()

        // show it
        manager.notify(1, notification)
        return Result.success()
    }
}