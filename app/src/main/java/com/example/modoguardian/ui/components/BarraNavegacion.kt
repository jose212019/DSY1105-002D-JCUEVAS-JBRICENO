package com.example.modoguardian.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.modoguardian.navigation.Screen
import com.example.modoguardian.ui.theme.BordeSutil

private data class DestinoBarra(val pantalla: Screen, val etiqueta: String, val icono: ImageVector)

private val destinos = listOf(
    DestinoBarra(Screen.Home, "Inicio", Icons.Filled.Home),
    DestinoBarra(Screen.Cameras, "Cámaras", Icons.Filled.Videocam),
    DestinoBarra(Screen.Events, "Eventos", Icons.Filled.Checklist),
    DestinoBarra(Screen.Alerts, "Alertas", Icons.Filled.Notifications),
    DestinoBarra(Screen.Profile, "Perfil", Icons.Filled.Person)
)

@Composable
fun BarraNavegacion(rutaActual: String?, alertasPendientes: Int, onSeleccionar: (Screen) -> Unit) {
    Column {
        HorizontalDivider(thickness = 0.5.dp, color = BordeSutil)
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
            destinos.forEach { destino ->
                NavigationBarItem(
                    selected = rutaActual == destino.pantalla.route,
                    onClick = { onSeleccionar(destino.pantalla) },
                    alwaysShowLabel = true,
                    icon = {
                        if (destino.pantalla == Screen.Alerts && alertasPendientes > 0) {
                            BadgedBox(badge = { Badge { Text(alertasPendientes.toString()) } }) {
                                Icon(destino.icono, contentDescription = destino.etiqueta)
                            }
                        } else {
                            Icon(destino.icono, contentDescription = destino.etiqueta)
                        }
                    },
                    label = { Text(destino.etiqueta, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}