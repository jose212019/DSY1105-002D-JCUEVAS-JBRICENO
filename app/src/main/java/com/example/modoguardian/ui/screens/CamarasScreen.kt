package com.example.modoguardian.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.modoguardian.model.Camara
import com.example.modoguardian.model.EstadoCamara
import com.example.modoguardian.ui.theme.BordeSutil
import com.example.modoguardian.ui.theme.ModoGuardianTheme
import com.example.modoguardian.viewmodel.CamarasViewModel
import com.example.modoguardian.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CamarasScreen(
    camarasViewModel: CamarasViewModel,
    mainViewModel: MainViewModel,
    onAbrirCamara: (String) -> Unit
) {
    val camaras by camarasViewModel.camaras.collectAsState()
    val cargando by camarasViewModel.cargando.collectAsState()
    val error by camarasViewModel.error.collectAsState()
    val eventos by mainViewModel.events.collectAsState()
    val pendientesPorCamara = eventos.filter { !it.isResolved }.groupingBy { it.camara }.eachCount()

    CamarasContenido(
        camaras = camaras,
        pendientesPorCamara = pendientesPorCamara,
        cargando = cargando,
        error = error,
        onReintentar = camarasViewModel::cargarCamaras,
        onAbrirCamara = onAbrirCamara
    )
}

@Composable
fun CamarasContenido(
    camaras: List<Camara>,
    pendientesPorCamara: Map<String, Int>,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit,
    onAbrirCamara: (String) -> Unit
) {
    val enLinea = camaras.count { it.estado == EstadoCamara.EN_LINEA }
    val conAlertas = camaras.count { (pendientesPorCamara[it.codigo] ?: 0) > 0 }
    val fueraDeLinea = camaras.count { it.estado != EstadoCamara.EN_LINEA }

    var filtroSeleccionado by remember { mutableIntStateOf(0) }
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val formatoHora = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ahora = System.currentTimeMillis()
        }
    }

    val pulso = rememberInfiniteTransition(label = "pulsoCamaras")
    val alphaLive by pulso.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alphaLive"
    )

    val camarasFiltradas = remember(camaras, filtroSeleccionado, pendientesPorCamara) {
        when (filtroSeleccionado) {
            1 -> camaras.filter { it.estado == EstadoCamara.EN_LINEA }
            2 -> camaras.filter { (pendientesPorCamara[it.codigo] ?: 0) > 0 }
            3 -> camaras.filter { it.estado != EstadoCamara.EN_LINEA }
            else -> camaras
        }
    }

    val horaActualTexto = formatoHora.format(Date(ahora))

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Top)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Cámaras",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "$enLinea de ${camaras.size} canales transmitiendo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .graphicsLayer { alpha = alphaLive }
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                            Text(
                                text = "EN VIVO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = horaActualTexto,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filtros = listOf(
                    "Todas (${camaras.size})",
                    "En línea ($enLinea)",
                    "Alertas ($conAlertas)",
                    "Sin señal ($fueraDeLinea)"
                )
                filtros.forEachIndexed { index, titulo ->
                    FilterChip(
                        selected = filtroSeleccionado == index,
                        onClick = { filtroSeleccionado = index },
                        label = {
                            Text(
                                text = titulo,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            when {
                cargando -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onReintentar) {
                            Text(text = "Reintentar")
                        }
                    }
                }

                camarasFiltradas.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No hay cámaras en esta categoría.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 164.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = camarasFiltradas, key = { it.id }) { camara ->
                            CamaraCard(
                                camara = camara,
                                pendientes = pendientesPorCamara[camara.codigo] ?: 0,
                                horaActual = horaActualTexto,
                                alphaRec = alphaLive,
                                onClick = { onAbrirCamara(camara.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun colorEstadoCamara(estado: EstadoCamara): Color {
    return when (estado) {
        EstadoCamara.EN_LINEA -> MaterialTheme.colorScheme.primary
        EstadoCamara.MANTENCION -> MaterialTheme.colorScheme.secondary
        EstadoCamara.SIN_CONEXION -> MaterialTheme.colorScheme.error
    }
}

@Composable
private fun CamaraCard(
    camara: Camara,
    pendientes: Int,
    horaActual: String,
    alphaRec: Float,
    onClick: () -> Unit
) {
    val activa = camara.estado == EstadoCamara.EN_LINEA
    val colorEstado = colorEstadoCamara(camara.estado)
    val colorPrimario = MaterialTheme.colorScheme.primary

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                pendientes > 0 -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                activa -> colorPrimario.copy(alpha = 0.28f)
                else -> BordeSutil
            }
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = if (activa) {
                                listOf(Color(0xFF0A1D17), Color(0xFF0F2921), Color(0xFF091216))
                            } else {
                                listOf(Color(0xFF171C26), Color(0xFF0E1219))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 1.5.dp.toPx()
                    val len = 12.dp.toPx()
                    val pad = 8.dp.toPx()
                    val hudColor = if (activa) colorPrimario.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)

                    // Esquina superior izquierda
                    drawLine(hudColor, Offset(pad, pad), Offset(pad + len, pad), stroke)
                    drawLine(hudColor, Offset(pad, pad), Offset(pad, pad + len), stroke)
                    // Esquina superior derecha
                    drawLine(hudColor, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), stroke)
                    drawLine(hudColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), stroke)
                    // Esquina inferior izquierda
                    drawLine(hudColor, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), stroke)
                    drawLine(hudColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), stroke)
                    // Esquina inferior derecha
                    drawLine(hudColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), stroke)
                    drawLine(hudColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), stroke)

                    if (activa) {
                        var y = 18.dp.toPx()
                        while (y < size.height - 14.dp.toPx()) {
                            drawLine(
                                color = colorPrimario.copy(alpha = 0.05f),
                                start = Offset(pad, y),
                                end = Offset(size.width - pad, y),
                                strokeWidth = 1f
                            )
                            y += 14.dp.toPx()
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = if (activa) colorPrimario.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = if (activa) colorPrimario.copy(alpha = 0.35f) else BordeSutil,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activa) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                        contentDescription = null,
                        tint = if (activa) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (camara.grabando) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF2B0E12),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .graphicsLayer { alpha = alphaRec }
                                    .background(MaterialTheme.colorScheme.error, CircleShape)
                            )
                            Text(
                                text = "REC",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else if (activa) {
                    Surface(
                        shape = CircleShape,
                        color = colorPrimario.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, colorPrimario.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colorPrimario,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                if (pendientes > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = pendientes.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                } else if (activa) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "1080p",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = colorPrimario.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, BordeSutil)
                    ) {
                        Text(
                            text = if (activa) "${camara.codigo} • $horaActual" else camara.codigo,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = if (activa) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val barrasActivas = when (camara.estado) {
                            EstadoCamara.EN_LINEA -> 4
                            EstadoCamara.MANTENCION -> 2
                            EstadoCamara.SIN_CONEXION -> 0
                        }
                        for (i in 1..4) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height((4 + i * 2).dp)
                                    .background(
                                        color = if (i <= barrasActivas) colorEstado else Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(1.dp)
                                    )
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = camara.nombre,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = camara.zona.ifBlank { "Sector sin asignar" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(colorEstado, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = camara.estado.etiqueta,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = colorEstado
                        )
                    }
                    Text(
                        text = "Abrir →",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activa) colorPrimario else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "Cámaras", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun CamarasPreview() {
    ModoGuardianTheme {
        CamarasContenido(
            camaras = listOf(
                Camara("1", "Entrada Principal", "Zona Sur", EstadoCamara.EN_LINEA, true),
                Camara("3", "Perímetro Norte", "Zona Norte", EstadoCamara.EN_LINEA, true),
                Camara("6", "Perímetro Este", "Zona Este", EstadoCamara.MANTENCION, false),
                Camara("7", "Bodega A", "Zona Sur", EstadoCamara.SIN_CONEXION, false)
            ),
            pendientesPorCamara = mapOf("CAM-03" to 1, "CAM-06" to 1),
            cargando = false,
            error = null,
            onReintentar = {},
            onAbrirCamara = {}
        )
    }
}