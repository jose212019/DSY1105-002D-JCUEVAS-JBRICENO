package com.example.modoguardian.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.modoguardian.model.Rol
import com.example.modoguardian.model.SecurityEvent
import com.example.modoguardian.ui.theme.BordeSutil
import com.example.modoguardian.ui.theme.VerdeBrillo
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EncabezadoHome(
    rol: Rol,
    email: String,
    onIrAPosts: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nombre = email.substringBefore("@").replaceFirstChar { it.uppercase() }.ifBlank { "Guardián" }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(48.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f), CircleShape)
                    .padding(3.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nombre.take(1),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .background(MaterialTheme.colorScheme.background, CircleShape)
                    .padding(2.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hola, $nombre",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = rol.etiqueta.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "• Central conectada",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, BordeSutil)
            ) {
                IconButton(onClick = onIrAPosts, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = "Posts",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, BordeSutil)
            ) {
                IconButton(onClick = onCerrarSesion, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Cerrar sesión",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ModoGuardianHero(
    estadoActivo: Boolean?,
    mostrarMensaje: Boolean,
    onAlternarEstado: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activo = estadoActivo == true
    val colorPrimario = MaterialTheme.colorScheme.primary
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val formatoHora = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ahora = System.currentTimeMillis()
        }
    }

    val colorGlow by animateColorAsState(
        targetValue = if (activo) colorPrimario.copy(alpha = 0.24f) else Color.Transparent,
        animationSpec = tween(durationMillis = 600),
        label = "colorGlowModo"
    )
    val colorIcono by animateColorAsState(
        targetValue = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 400),
        label = "colorIconoModo"
    )

    val transicion = rememberInfiniteTransition(label = "pulsoModo")
    val escala by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "escalaModo"
    )
    val opacidad by transicion.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "opacidadModo"
    )
    val pulsoPunto by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsoPuntoLive"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (activo) colorPrimario.copy(alpha = 0.35f) else BordeSutil
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(colorGlow, Color.Transparent),
                        radius = 520f
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (activo) colorPrimario.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (activo) colorPrimario.copy(alpha = 0.4f) else BordeSutil
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .graphicsLayer { alpha = if (activo) pulsoPunto else 1f }
                                    .clip(CircleShape)
                                    .background(
                                        if (activo) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                            )
                            Text(
                                text = if (activo) "EN VIVO • PROTECCIÓN ACTIVA" else "EN ESPERA • INACTIVO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (activo) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, BordeSutil)
                    ) {
                        Text(
                            text = formatoHora.format(Date(ahora)),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                            color = if (activo) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (estadoActivo == null) {
                    CircularProgressIndicator(modifier = Modifier.padding(vertical = 24.dp))
                    Text(
                        text = "Sincronizando telemetría...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(186.dp)
                                .clip(CircleShape)
                                .background(
                                    if (activo) colorPrimario.copy(alpha = 0.08f) else Color.Transparent
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(162.dp)
                                .clip(CircleShape)
                                .background(
                                    if (activo) colorPrimario.copy(alpha = 0.16f) else Color.Transparent
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(138.dp)
                                .graphicsLayer {
                                    scaleX = escala
                                    scaleY = escala
                                    alpha = if (activo) opacidad else 0f
                                }
                                .border(2.dp, colorPrimario, CircleShape)
                        )
                        Surface(
                            onClick = onAlternarEstado,
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = if (activo) {
                                BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            },
                            modifier = Modifier.size(138.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (activo) {
                                            Brush.verticalGradient(
                                                colors = listOf(VerdeBrillo, colorPrimario)
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.surfaceVariant,
                                                    MaterialTheme.colorScheme.surface
                                                )
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PowerSettingsNew,
                                    contentDescription = if (activo) "Desactivar Modo Guardián" else "Activar Modo Guardián",
                                    tint = colorIcono,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (activo) "Sistema Armado y Vigilando" else "Vigilancia en Pausa",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (activo) colorPrimario else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (activo) "Toca el núcleo para desactivar la guardia" else "Toca el núcleo para iniciar monitoreo en vivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (mostrarMensaje) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colorPrimario.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Estado sincronizado en tiempo real",
                                color = colorPrimario,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = BordeSutil)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activo) "CANAL CIFRADO • TLS 1.3" else "SENSORES EN ESPERA",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (activo) "LATENCIA 16 ms" else "MODO STAND-BY",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = if (activo) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResumenEventos(
    eventos: List<SecurityEvent>,
    modifier: Modifier = Modifier
) {
    val pendientes = eventos.count { !it.isResolved }
    val resueltos = eventos.count { it.isResolved }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ContadorEventos(
            etiqueta = "Pendientes",
            valor = pendientes,
            color = if (pendientes > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            icono = Icons.Filled.Warning,
            destacado = pendientes > 0,
            modifier = Modifier.weight(1f)
        )
        ContadorEventos(
            etiqueta = "Resueltos",
            valor = resueltos,
            color = MaterialTheme.colorScheme.primary,
            icono = Icons.Filled.CheckCircle,
            destacado = false,
            modifier = Modifier.weight(1f)
        )
        ContadorEventos(
            etiqueta = "Total",
            valor = eventos.size,
            color = MaterialTheme.colorScheme.onSurface,
            icono = Icons.Filled.Shield,
            destacado = false,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ContadorEventos(
    etiqueta: String,
    valor: Int,
    color: Color,
    icono: ImageVector,
    destacado: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (destacado) color.copy(alpha = 0.4f) else BordeSutil
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color.copy(alpha = 0.8f))
            )
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = valor.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}