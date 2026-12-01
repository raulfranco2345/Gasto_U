package com.example.gastou.presentation.expense

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import com.example.gastou.domain.model.catalogNameError
import java.io.IOException

@Composable
internal fun AddCatalogNameDialog(
    title: String, existing: List<String>, save: suspend (String) -> Unit,
    onAdded: (String) -> Unit, onDismiss: () -> Unit
) {
    var input by rememberSaveable { mutableStateOf("") }
    var failure by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val name = input.trim()
    val validation = if (input.isEmpty()) null else catalogNameError(name, existing)
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(title) },
        text = {
            OutlinedTextField(input, { input = it; failure = null }, label = { Text("Nombre") },
                singleLine = true, enabled = !saving, isError = validation != null || failure != null,
                supportingText = { Text(validation ?: failure ?: "Hasta 60 caracteres") })
        },
        confirmButton = {
            TextButton(enabled = !saving && name.isNotEmpty() && validation == null, onClick = {
                saving = true
                scope.launch {
                    try {
                        save(name)
                        onAdded(name)
                    } catch (e: IOException) {
                        failure = "No se pudo guardar. Intenta de nuevo."
                    } catch (e: IllegalArgumentException) {
                        failure = "Revisa el nombre. Puede que ya exista."
                    } finally {
                        saving = false
                    }
                }
            }) { Text("Agregar") }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text("Cancelar") } }
    )
}
