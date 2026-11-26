package pl.zpsm.firebaselab

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Log.d("FCM", "Nowy token: $token")
    }

    // TODO 2.2 – rozwiązanie
    override fun onMessageReceived(msg: RemoteMessage) {
        Log.d("FCM", "Wiadomość: data=${msg.data}, title=${msg.notification?.title}")

        if (msg.data["action"] == "refresh") LabEvents.refresh.tryEmit(Unit)   // bonus

        val n = msg.notification ?: return
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(n.title)
            .setContentText(n.body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        if (hasNotificationPermission()) {
            NotificationManagerCompat.from(this).notify(1, notif)
        }
    }

    private fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
}
