package com.example.modoguardian.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.modoguardian.model.Severidad

@Composable
fun DialogoNuevoEvento(onConfirmar: (String, String) -> Unit, onCancelar: () -> Unit) {
    DialogoNuevoEvento(
        onConfirmar = { titulo, descripcion, _, _ -> onConfirmar(titulo, descripcion) },
        onCancelar = onCancelar
    )
}

@Composable
fun DialogoNuevoEvento(onConfirmar: (String, String, Severidad, String) -> Unit, onCancelar: () -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var camara by remember { mutableStateOf("") }
    var severidad by remember { mutableStateOf(Severidad.ALTA) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Nuevo evento") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = camara, onValueChange = { camara = it }, label = { Text("Cámara (opcional)") }, placeholder = { Text("CAM-01") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Severidad", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Severidad.entries.forEach { opcion ->
                        FilterChip(selected = severidad == opcion, onClick = { severidad = opcion }, label = { Text(opcion.etiqueta) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(titulo, descripcion, severidad, camara.trim().uppercase()) }, enabled = titulo.isNotBlank()) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}