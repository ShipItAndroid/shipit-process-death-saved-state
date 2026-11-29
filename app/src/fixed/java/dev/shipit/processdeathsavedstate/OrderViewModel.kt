package dev.shipit.processdeathsavedstate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

/**
 * Fixed: the ViewModel still holds the state, but every write
 * is mirrored into SavedStateHandle. The handle is saved into
 * the activity's saved-state Bundle, which outlives the process.
 */
class OrderViewModel(
    private val handle: SavedStateHandle,
) : ViewModel() {

    var quantity by mutableIntStateOf(handle[KEY_QUANTITY] ?: 1)
        private set

    var step by mutableIntStateOf(handle[KEY_STEP] ?: 1)
        private set

    var note by mutableStateOf(handle[KEY_NOTE] ?: "")
        private set

    fun addOne() {
        quantity += 1
        handle[KEY_QUANTITY] = quantity
    }

    fun nextStep() {
        step = (step % LAST_STEP) + 1
        handle[KEY_STEP] = step
    }

    fun updateNote(value: String) {
        note = value
        handle[KEY_NOTE] = value
    }

    companion object {
        const val VARIANT = "fixed"
        const val LAST_STEP = 3
        private const val KEY_QUANTITY = "quantity"
        private const val KEY_STEP = "step"
        private const val KEY_NOTE = "note"
    }
}
