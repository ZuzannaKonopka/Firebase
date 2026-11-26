package pl.zpsm.firebaselab

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableSharedFlow

fun createLabChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= 26) {
        val channel = NotificationChannel(
            CHANNEL_ID, "Laboratorium", NotificationManager.IMPORTANCE_HIGH
        )
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}

// Prosty kanał zdarzeń serwis FCM -> UI (bonus w zadaniu 2)
object LabEvents {
    val refresh = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
}
