package com.eatme.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface InventoryState {
    data object Loading : InventoryState
    data object Error : InventoryState
    data class Ready(val foods: List<Food>) : InventoryState
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class InventoryViewModel(application: Application, private val savedState: SavedStateHandle) :
    AndroidViewModel(application) {
    private val dao = (application as EatMeApplication).database.foodDao()
    private val refresh = MutableStateFlow(0)
    val inventory = refresh.flatMapLatest {
        dao.observeAll().map<List<Food>, InventoryState> { InventoryState.Ready(it) }
            .catch { emit(InventoryState.Error) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InventoryState.Loading)

    val name = savedState.getStateFlow("name", "")
    val expiryDate = savedState.getStateFlow("expiryDate", "")
    var attemptedSave by mutableStateOf(false)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveFailed by mutableStateOf(false)
        private set
    var saveCompleted by mutableStateOf(false)
        private set

    fun setName(value: String) { savedState["name"] = value }
    fun setExpiryDate(value: LocalDate) { savedState["expiryDate"] = value.toString() }
    fun retry() { refresh.value += 1 }

    fun resetForm() {
        savedState["name"] = ""
        savedState["expiryDate"] = ""
        attemptedSave = false
        saveFailed = false
        saveCompleted = false
    }

    fun save() {
        if (isSaving || saveCompleted) return
        attemptedSave = true
        val trimmedName = name.value.trim()
        val date = runCatching { LocalDate.parse(expiryDate.value) }.getOrNull()
        if (trimmedName.isEmpty() || date == null) return
        isSaving = true
        saveFailed = false
        viewModelScope.launch {
            try {
                dao.insert(Food(name = trimmedName, expiryEpochDay = date.toEpochDay()))
                saveCompleted = true
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                saveFailed = true
            } finally {
                isSaving = false
            }
        }
    }
}
