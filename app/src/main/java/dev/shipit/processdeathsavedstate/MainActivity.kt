package dev.shipit.processdeathsavedstate

import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val restoredFromBundle = savedInstanceState != null
        val processId = Process.myPid()
        setContent {
            OrderApp(
                processId = processId,
                restoredFromBundle = restoredFromBundle,
                onRecreate = { recreate() },
            )
        }
    }
}

@Composable
private fun OrderApp(
    processId: Int,
    restoredFromBundle: Boolean,
    onRecreate: () -> Unit,
) {
    MaterialTheme(colorScheme = darkColorScheme()) {
        OrderScreen(
            processId = processId,
            restoredFromBundle = restoredFromBundle,
            onRecreate = onRecreate,
        )
    }
}
