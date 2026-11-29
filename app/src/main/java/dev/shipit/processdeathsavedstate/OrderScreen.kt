package dev.shipit.processdeathsavedstate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun OrderScreen(
    processId: Int,
    restoredFromBundle: Boolean,
    onRecreate: () -> Unit,
    viewModel: OrderViewModel = viewModel(),
) {
    var showSummary by rememberSaveable {
        mutableStateOf(false)
    }
    val focusManager = LocalFocusManager.current
    val restoredLabel = if (restoredFromBundle) {
        "yes"
    } else {
        "no"
    }
    val rootModifier = Modifier
        .fillMaxSize()
        .semantics { testTagsAsResourceId = true }

    Surface(modifier = rootModifier) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Order draft (${OrderViewModel.VARIANT})",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Process ID: $processId",
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = "Restored from saved state: $restoredLabel",
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = "Quantity: ${viewModel.quantity}",
                fontSize = 28.sp,
            )
            Text(
                text = "Checkout step: ${viewModel.step} of " +
                    "${OrderViewModel.LAST_STEP}",
                fontSize = 28.sp,
            )
            OutlinedTextField(
                value = viewModel.note,
                onValueChange = viewModel::updateNote,
                label = { Text("Delivery note", fontSize = 18.sp) },
                textStyle = TextStyle(fontSize = 24.sp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note-field"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton(
                    text = "Add one",
                    onClick = viewModel::addOne,
                )
                BigButton(
                    text = "Next step",
                    onClick = viewModel::nextStep,
                )
            }
            OutlinedButton(onClick = onRecreate) {
                Text("Recreate activity", fontSize = 22.sp)
            }
            val summaryLabel = if (showSummary) {
                "Hide summary"
            } else {
                "Show summary"
            }
            BigButton(
                text = summaryLabel,
                onClick = { showSummary = !showSummary },
            )
            if (showSummary) {
                SummaryCard(
                    quantity = viewModel.quantity,
                    step = viewModel.step,
                    note = viewModel.note,
                )
            }
        }
    }
}

@Composable
private fun BigButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick) {
        Text(text, fontSize = 22.sp)
    }
}

@Composable
private fun SummaryCard(quantity: Int, step: Int, note: String) {
    val noteText = note.ifEmpty { "(empty)" }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Summary panel", fontSize = 22.sp)
            Text("Items: $quantity", fontSize = 20.sp)
            Text("Step: $step", fontSize = 20.sp)
            Text("Note: $noteText", fontSize = 20.sp)
        }
    }
}
