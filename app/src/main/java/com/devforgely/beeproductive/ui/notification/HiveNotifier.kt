package com.devforgely.beeproductive.ui.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.devforgely.beeproductive.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HiveNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun morning(beeName: String, goals: List<String> = emptyList()) {
        val extra = goals.takeIf { it.isNotEmpty() }?.joinToString(", ")
        show(
            id = 1,
            title = "$beeName is hovering by the hive",
            body = extra ?: "A small action is enough today.",
        )
    }

    fun evening(beeName: String, goals: List<String> = emptyList()) {
        val extra = goals.takeIf { it.isNotEmpty() }?.joinToString(", ")
        show(
            id = 2,
            title = "Want to tuck the day in?",
            body = extra ?: "$beeName saved a quiet cell for a light review.",
        )
    }

    fun goal(habitId: Long, title: String, beeName: String) {
        show(
            id = reminderId(habitId),
            title = title,
            body = "$beeName thinks this is a good moment.",
        )
    }

    private fun show(id: Int, title: String, body: String) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL,
            "Hive whispers",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Gentle invitations from your hive."
        }
        manager.createNotificationChannel(channel)
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP }
        val tap = launch?.let {
            PendingIntent.getActivity(
                context,
                id,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(tap)
            .setAutoCancel(true)
            .build()
        manager.notify(id, notification)
    }

    private fun reminderId(habitId: Long): Int = (GOAL_BASE + (habitId % GOAL_RANGE)).toInt()

    companion object {
        const val CHANNEL = "hive_whispers"
        private const val GOAL_BASE = 1000L
        private const val GOAL_RANGE = 100_000L
    }
}
