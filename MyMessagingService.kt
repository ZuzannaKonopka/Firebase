package pl.zpsm.firebaselab

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        // W prawdziwej aplikacji: zapis tokenu na backendzie / w Firestore
        Log.d("FCM", "Nowy token: $token")
    }

    override fun onMessageReceived(msg: RemoteMessage) {
        Log.d("FCM", "Wiadomość: data=${msg.data}, notification=${msg.notification?.title}")

        if (msg.data["action"] == "refresh") {
            LabEvents.refresh.tryEmit(Unit)
        }

        val n = msg.notification ?: return
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(n.title)
            .setContentText(n.body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val granted = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            NotificationManagerCompat.from(this)
                .notify(System.currentTimeMillis().toInt(), notification)
        }
    }
}
