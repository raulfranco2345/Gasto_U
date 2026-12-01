package com.example.gastou.presentation.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.gastou.domain.model.validAllocation
import kotlinx.coroutines.launch
import java.io.IOException

internal val allocationLabels = listOf("Comida y snacks", "Transporte", "Estudios / Copias", "Ocio y salidas", "Ahorro y otros")

@Composable
internal fun AllocationDialog(initial: List<Int>, save: suspend (List<Int>) -> Unit, close: () -> Unit) {
    var fields by rememberSaveable { mutableStateOf(ArrayList(initial.map { it.toString() })) }
    var saving by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val values = fields.mapNotNull { it.toIntOrNull() }
    AlertDialog(onDismissRequest = { if (!saving) close() },
        title = { Text("Reajustar porcentajes") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                fields.forEachIndexed { index, value ->
                    OutlinedTextField(value, { input ->
                        if (input.length <= 3 && input.all { it in '0'..'9' }) {
                            fields = ArrayList(fields).also { it[index] = input }
                        }
                    }, label = { Text(allocationLabels[index]) }, suffix = { Text("%") },
                        enabled = !saving, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Text("Total: ${values.sum()}% de 100%")
                if (failure) Text("No se pudo guardar. Intenta de nuevo.")
            }
        },
        confirmButton = {
            TextButton(enabled = !saving && validAllocation(values), onClick = {
                saving = true
                scope.launch {
                    try { save(values); close() }
                    catch (e: IOException) { failure = true }
                    finally { saving = false }
                }
            }) { Text("Guardar distribución") }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = close) { Text("Cancelar") } }
    )
}
