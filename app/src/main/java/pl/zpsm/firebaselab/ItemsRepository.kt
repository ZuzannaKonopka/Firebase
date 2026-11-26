package pl.zpsm.firebaselab

import com.google.firebase.Firebase
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ItemsRepository(group: String) {

    private val ref = Firebase.firestore
        .collection("groups").document(group)
        .collection("items")

    // TODO 1.2: zwróć Flow z listą elementów:
    //           ref.orderBy("createdAt", DESCENDING) -> snapshots() -> map { it.toObjects<Item>() }
    fun observe(): Flow<List<Item>> = emptyFlow()

    // TODO 1.1: zapisz Item(name = name) do kolekcji ref (add(...).await())
    suspend fun add(name: String) {
    }

    // BONUS: zaktualizuj pole "done" na przeciwne (update(...).await())
    suspend fun toggle(item: Item) {
    }

    suspend fun remove(item: Item) {
        ref.document(item.id).delete().await()
    }
}
