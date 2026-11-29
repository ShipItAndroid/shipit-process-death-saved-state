package dev.shipit.processdeathsavedstate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Broken: every field lives only in the ViewModel's memory.
 * It survives rotation, so manual QA passes.
 * It does not survive the system killing the process.
 */
class OrderViewModel : ViewModel() {

    var quantity by mutableIntStateOf(1)
        private set

    var step by mutableIntStateOf(1)
        private set

    var note by mutableStateOf("")
        private set

    fun addOne() {
        quantity += 1
    }

    fun nextStep() {
        step = (step % LAST_STEP) + 1
    }

    fun updateNote(value: String) {
        note = value
    }

    companion object {
        const val VARIANT = "broken"
        const val LAST_STEP = 3
    }
}
