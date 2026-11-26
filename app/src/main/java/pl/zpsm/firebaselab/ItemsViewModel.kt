package pl.zpsm.firebaselab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ItemsViewModel : ViewModel() {
    private val repo = ItemsRepository(GROUP)

    val items: StateFlow<List<Item>> = repo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(name: String) = viewModelScope.launch {
        if (name.isNotBlank()) repo.add(name.trim())
    }

    fun toggle(item: Item) = viewModelScope.launch { repo.toggle(item) }

    fun remove(item: Item) = viewModelScope.launch { repo.remove(item) }
}
