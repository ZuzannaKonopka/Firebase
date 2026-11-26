package pl.zpsm.firebaselab

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// Wartości domyślne są wymagane do deserializacji przez toObjects()
data class Item(
    @DocumentId val id: String = "",
    val name: String = "",
    val done: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
