package com.example.modoguardian.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.modoguardian.model.Camara
import com.example.modoguardian.model.EstadoCamara
import com.example.modoguardian.model.SecurityEvent
import com.example.modoguardian.model.Severidad
import com.example.modoguardian.ui.theme.BordeSutil
import com.example.modoguardian.ui.theme.ModoGuardianTheme
import com.example.modoguardian.viewmodel.CamarasViewModel
import com.example.modoguardian.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CamaraDetalleScreen(
    idCamara: String?,
    camarasViewModel: CamarasViewModel,
    mainViewModel: MainViewModel,
    onVolver: () -> Unit
) {
    val camaras by camarasViewModel.camaras.collectAsState()
    val eventos by mainViewModel.events.collectAsState()

    val camara = camaras.firstOrNull { it.id == idCamara }
    val eventosCamara = camara?.let { c -> eventos.filter { it.camara == c.codigo } }.orEmpty()

    CamaraDetalleContenido(
        camara = camara,
        eventosCamara = eventosCamara,
        onVolver = onVolver
    )
}

@Composable
fun CamaraDetalleContenido(
    camara: Camara?,
    eventosCamara: List<SecurityEvent>,
    onVolver: () -> Unit
) {
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var modoTermico by remember { mutableStateOf(false) }
    var ultimaCaptura by remember { mutableStateOf<String?>(null) }
    val formato = remember { SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US) }
    val formatoArchivo = remember { SimpleDateFormat("HHmmss", Locale.US) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ahora = System.currentTimeMillis()
        }
    }

    val pulso = rememberInfiniteTransition(label = "pulsoDetalle")
    val alphaRec by pulso.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alphaRecDetalle"
    )
    val progresoEscaneo by pulso.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progresoEscaneo"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Top)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVolver) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = camara?.nombre ?: "Cámara",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (camara != null) {
                        Text(
                            text = "${camara.codigo} • ${camara.zona.ifBlank { "Sector general" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (camara != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, colorEstadoCamara(camara.estado).copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = camara.estado.etiqueta,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorEstadoCamara(camara.estado),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (camara == null) {
                Text(
                    text = "No se encontró esta cámara.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val activa = camara.estado == EstadoCamara.EN_LINEA
                val colorHud = if (modoTermico) Color(0xFF38BDF8) else Color(0xFF2DE0B0)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                when {
                                    !activa -> listOf(Color(0xFF1A1F2B), Color(0xFF0E121A))
                                    modoTermico -> listOf(Color(0xFF091B2E), Color(0xFF102E4A))
                                    else -> listOf(Color(0xFF0A1F16), Color(0xFF133A29))
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 2.dp.toPx()
                        val len = 18.dp.toPx()
                        val pad = 12.dp.toPx()
                        val hud = if (activa) colorHud.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.2f)

                        // Retícula de esquinas
                        drawLine(hud, Offset(pad, pad), Offset(pad + len, pad), stroke)
                        drawLine(hud, Offset(pad, pad), Offset(pad, pad + len), stroke)
                        drawLine(hud, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), stroke)
                        drawLine(hud, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), stroke)
                        drawLine(hud, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), stroke)
                        drawLine(hud, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), stroke)
                        drawLine(hud, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), stroke)
                        drawLine(hud, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), stroke)

                        if (activa) {
                            // Mira central
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val cross = 10.dp.toPx()
                            drawLine(colorHud.copy(alpha = 0.35f), Offset(cx - cross, cy), Offset(cx + cross, cy), 1.5f)
                            drawLine(colorHud.copy(alpha = 0.35f), Offset(cx, cy - cross), Offset(cx, cy + cross), 1.5f)

                            // Línea de escaneo en vivo
                            val scanY = pad + (size.height - pad * 2) * progresoEscaneo
                            drawLine(
                                color = colorHud.copy(alpha = 0.35f),
                                start = Offset(pad, scanY),
                                end = Offset(size.width - pad, scanY),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }

                    if (activa) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            tint = colorHud.copy(alpha = 0.32f),
                            modifier = Modifier.size(60.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "${camara.codigo} • ${if (modoTermico) "MODO IR-CYAN" else "VISIÓN NOCTURNA"}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colorHud
                            )
                            Text(
                                text = formato.format(Date(ahora)),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = colorHud
                            )
                        }
                        if (camara.grabando) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2B0E12),
                                border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .graphicsLayer { alpha = alphaRec }
                                            .background(Color(0xFFFF6B6B), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "REC",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFFF6B6B)
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .graphicsLayer { alpha = alphaRec }
                                        .background(colorHud, CircleShape)
                                )
                                Text(
                                    text = "EN VIVO • 1080p HD",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colorHud
                                )
                            }
                            Text(
                                text = "2.4 Mbps • 14 ms",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = colorHud.copy(alpha = 0.85f)
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.VideocamOff,
                                contentDescription = null,
                                tint = Color(0xFF9AA8C4),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "SIN SEÑAL DE VIDEO",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                color = Color(0xFF9AA8C4)
                            )
                        }
                    }
                }

                if (activa) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                ultimaCaptura = "${camara.codigo}_${formatoArchivo.format(Date(ahora))}.jpg"
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Capturar cuadro", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = { modoTermico = !modoTermico },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (modoTermico) "Filtro Verde" else "Filtro IR-Cyan",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    ultimaCaptura?.let { archivo ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Instantánea guardada: $archivo",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "TELEMETRÍA DEL DISPOSITIVO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BordeSutil)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilaDato(etiqueta = "Código", valor = camara.codigo)
                        HorizontalDivider(color = BordeSutil)
                        FilaDato(etiqueta = "Zona", valor = camara.zona.ifBlank { "Sin zona" })
                        HorizontalDivider(color = BordeSutil)
                        FilaDato(
                            etiqueta = "Estado",
                            valor = camara.estado.etiqueta,
                            colorValor = colorEstadoCamara(camara.estado)
                        )
                        HorizontalDivider(color = BordeSutil)
                        FilaDato(
                            etiqueta = "Grabación",
                            valor = if (camara.grabando) "Activa en nube" else "Detenida"
                        )
                        HorizontalDivider(color = BordeSutil)
                        FilaDato(
                            etiqueta = "Stream",
                            valor = if (activa) "1920x1080 • H.265 • 30 FPS" else "Sin transmisión"
                        )
                    }
                }

                Text(
                    text = "EVENTOS DE ESTA CÁMARA",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (eventosCamara.isEmpty()) {
                    Text(
                        text = "Sin eventos registrados para esta cámara.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    eventosCamara.forEach { evento ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, BordeSutil)
                        ) {
                            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(5.dp)
                                        .background(colorDeSeveridad(evento.severidad))
                                )
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = evento.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = evento.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (evento.isResolved) "Resuelto" else "Pendiente",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (evento.isResolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun colorDeSeveridad(severidad: Severidad): Color {
    return when (severidad) {
        Severidad.ALTA -> MaterialTheme.colorScheme.error
        Severidad.MEDIA -> MaterialTheme.colorScheme.secondary
        Severidad.BAJA -> MaterialTheme.colorScheme.primary
    }
}

@Composable
private fun FilaDato(
    etiqueta: String,
    valor: String,
    colorValor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleSmall,
            color = colorValor
        )
    }
}

@Preview(name = "Detalle de cámara", widthDp = 360, heightDp = 900, showBackground = true)
@Composable
private fun CamaraDetallePreview() {
    ModoGuardianTheme {
        CamaraDetalleContenido(
            camara = Camara("3", "Perímetro Norte", "Zona Norte", EstadoCamara.EN_LINEA, true),
            eventosCamara = listOf(
                SecurityEvent(id = "1", title = "Movimiento no autorizado", description = "El sensor PIR-04 detectó presencia fuera del horario.", severidad = Severidad.ALTA, camara = "CAM-03")
            ),
            onVolver = {}
        )
    }
}