package pl.zpsm.firebaselab

import com.google.firebase.Firebase
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ItemsRepository(group: String) {

    private val ref = Firebase.firestore
        .collection("groups").document(group)
        .collection("items")

    // Nasłuch na żywo: każda zmiana w bazie (także z konsoli) emituje nową listę
    fun observe(): Flow<List<Item>> = ref
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot -> snapshot.toObjects<Item>() }

    suspend fun add(name: String) {
        ref.add(Item(name = name)).await()
    }

    suspend fun toggle(item: Item) {
        ref.document(item.id).update("done", !item.done).await()
    }

    suspend fun remove(item: Item) {
        ref.document(item.id).delete().await()
    }
}
