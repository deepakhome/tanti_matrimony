package com.example.tantimatrimony.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.example.tantimatrimony.MainActivity
import com.example.tantimatrimony.R

object MatrimonyNotificationHelper {

  private const val CHANNEL_CHAT_ID = "channel_chat"
  private const val CHANNEL_INTEREST_ID = "channel_interest"
  private const val CHANNEL_EVENT_ID = "channel_event"

  fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

      val chatChannel = NotificationChannel(
        CHANNEL_CHAT_ID,
        "Matrimony Chat Messages",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "Notifications for incoming person-to-person chat messages"
        enableVibration(true)
      }

      val interestChannel = NotificationChannel(
        CHANNEL_INTEREST_ID,
        "Interest & Connect Requests",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "Notifications for profile connect & interest requests"
        enableVibration(true)
      }

      val eventChannel = NotificationChannel(
        CHANNEL_EVENT_ID,
        "Community Events & Announcements",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "Notifications for community events posted by agents and pandits"
        enableVibration(true)
      }

      notificationManager.createNotificationChannels(
        listOf(chatChannel, interestChannel, eventChannel)
      )
    }
  }

  private fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun showChatMessageNotification(
    context: Context,
    senderName: String,
    messageText: String,
    profileId: String
  ) {
    if (!hasNotificationPermission(context)) return

    try {
      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("route", "chat_detail")
        putExtra("profileId", profileId)
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        (profileId.hashCode() + 101),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val builder = NotificationCompat.Builder(context, CHANNEL_CHAT_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("New Chat Message from $senderName")
        .setContentText(messageText)
        .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
    } catch (_: Exception) {}
  }

  fun showNewInterestNotification(
    context: Context,
    senderName: String,
    profileId: String
  ) {
    if (!hasNotificationPermission(context)) return

    try {
      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("route", "interests")
        putExtra("profileId", profileId)
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        (profileId.hashCode() + 202),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val builder = NotificationCompat.Builder(context, CHANNEL_INTEREST_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("New Interest Received!")
        .setContentText("$senderName expressed interest in your profile on Tanti Matrimony.")
        .setStyle(NotificationCompat.BigTextStyle().bigText("$senderName expressed interest in your profile on Tanti Matrimony. Tap to accept & chat."))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      notificationManager.notify((System.currentTimeMillis() % 10000 + 20000).toInt(), builder.build())
    } catch (_: Exception) {}
  }

  fun showCommunityEventNotification(
    context: Context,
    agentName: String,
    eventTitle: String,
    eventDetails: String
  ) {
    if (!hasNotificationPermission(context)) return

    try {
      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("route", "agents")
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        303,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val builder = NotificationCompat.Builder(context, CHANNEL_EVENT_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("Community Event: $eventTitle")
        .setContentText("Posted by $agentName: $eventDetails")
        .setStyle(NotificationCompat.BigTextStyle().bigText("Posted by $agentName: $eventDetails"))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      notificationManager.notify((System.currentTimeMillis() % 10000 + 30000).toInt(), builder.build())
    } catch (_: Exception) {}
  }
}
