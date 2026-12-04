@file:OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)

package com.example.modoguardian.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.modoguardian.R
import com.example.modoguardian.data.GoogleSignInHelper
import com.example.modoguardian.data.ResultadoGoogle
import com.example.modoguardian.model.LoginErrores
import com.example.modoguardian.model.LoginUiState
import com.example.modoguardian.model.validarRegistro
import com.example.modoguardian.navigation.Screen
import com.example.modoguardian.ui.theme.BordeSutil
import com.example.modoguardian.ui.theme.ModoGuardianTheme
import com.example.modoguardian.ui.theme.VerdeBrillo
import com.example.modoguardian.ui.utils.obtenerWindowSizeClass
import com.example.modoguardian.viewmodel.LoginViewModel
import com.example.modoguardian.viewmodel.MainViewModel
import kotlinx.coroutines.launch

enum class PestanaAcceso(val etiqueta: String) {
    INICIAR("Iniciar sesión"),
    CREAR("Crear cuenta")
}

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    mainViewModel: MainViewModel
) {
    val estado by loginViewModel.estado.collectAsState()
    val windowSizeClass = obtenerWindowSizeClass()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pestana by rememberSaveable { mutableStateOf(PestanaAcceso.INICIAR) }

    val irAlInicio: () -> Unit = {
        mainViewModel.navigateTo(Screen.Home, limpiarPila = true)
    }

    val accederConGoogle: (Boolean) -> Unit = { crearCuenta ->
        scope.launch {
            val ayudante = GoogleSignInHelper(context.getString(R.string.default_web_client_id))
            when (val resultado = ayudante.obtenerIdToken(context)) {
                is ResultadoGoogle.Token -> loginViewModel.iniciarSesionConGoogle(
                    resultado.idToken,
                    crearCuenta,
                    irAlInicio
                )
                ResultadoGoogle.Cancelado -> Unit
                ResultadoGoogle.SinCuentas -> Toast.makeText(context, "No hay cuentas de Google en este dispositivo", Toast.LENGTH_SHORT).show()
                ResultadoGoogle.Error -> Toast.makeText(context, "No se pudo iniciar con Google. Inténtalo de nuevo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LoginContenido(
        estado = estado,
        widthSizeClass = windowSizeClass.widthSizeClass,
        pestana = pestana,
        onPestanaChange = {
            loginViewModel.limpiarErrores()
            pestana = it
        },
        onEmailChange = loginViewModel::onEmailChange,
        onPasswordChange = loginViewModel::onPasswordChange,
        onSimularSinConexionChange = loginViewModel::onSimularSinConexionChange,
        onIniciarSesion = { loginViewModel.iniciarSesion(irAlInicio) },
        onGoogleIniciar = { accederConGoogle(false) },
        onGoogleRegistrar = { accederConGoogle(true) },
        onRegistrar = { email, password -> loginViewModel.registrarse(email, password, irAlInicio) },
        onRecuperarContrasena = { correo, onRes ->
            loginViewModel.enviarRecuperacionContrasena(correo) { ok, msg ->
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                onRes(ok, msg)
            }
        }
    )
}

@Composable
fun LoginContenido(
    estado: LoginUiState,
    widthSizeClass: WindowWidthSizeClass,
    pestana: PestanaAcceso,
    onPestanaChange: (PestanaAcceso) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSimularSinConexionChange: (Boolean) -> Unit,
    onIniciarSesion: () -> Unit,
    onGoogleIniciar: () -> Unit,
    onGoogleRegistrar: () -> Unit,
    onRegistrar: (String, String) -> Unit,
    onRecuperarContrasena: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> }
) {
    var mostrarDialogoRecuperar by remember { mutableStateOf(false) }

    if (mostrarDialogoRecuperar) {
        DialogoRecuperarContrasena(
            correoInicial = estado.email,
            onDismiss = { mostrarDialogoRecuperar = false },
            onEnviar = { correo, callback ->
                onRecuperarContrasena(correo) { ok, msg ->
                    if (ok) mostrarDialogoRecuperar = false
                    callback(ok, msg)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 750f
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Barra superior discreta con estado de cifrado y chip de Modo Demo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "ACCESO CIFRADO",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        onClick = { onSimularSinConexionChange(!estado.simularSinConexion) },
                        enabled = !estado.isLoading,
                        shape = CircleShape,
                        color = if (estado.simularSinConexion) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (estado.simularSinConexion) {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                            } else {
                                BordeSutil
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        color = if (estado.simularSinConexion) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        shape = CircleShape
                                    )
                            )
                            Text(
                                text = if (estado.simularSinConexion) "Demo: Sin red" else "Modo demo",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = if (estado.simularSinConexion) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                if (widthSizeClass == WindowWidthSizeClass.Compact) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        EncabezadoLogin(tamanoLogo = 72.dp, pestana = pestana)
                        Spacer(modifier = Modifier.height(18.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, BordeSutil)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                SelectorPestanas(pestana = pestana, onPestanaChange = onPestanaChange)
                                ContenidoPestana(
                                    estado = estado,
                                    pestana = pestana,
                                    onEmailChange = onEmailChange,
                                    onPasswordChange = onPasswordChange,
                                    onIniciarSesion = onIniciarSesion,
                                    onGoogleIniciar = onGoogleIniciar,
                                    onGoogleRegistrar = onGoogleRegistrar,
                                    onRegistrar = onRegistrar,
                                    onAbrirRecuperar = { mostrarDialogoRecuperar = true }
                                )
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                            .padding(32.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BordeSutil)
                    ) {
                        Row(
                            modifier = Modifier.padding(32.dp),
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EncabezadoLogin(
                                tamanoLogo = 132.dp,
                                pestana = pestana,
                                modifier = Modifier.weight(1f)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                SelectorPestanas(pestana = pestana, onPestanaChange = onPestanaChange)
                                ContenidoPestana(
                                    estado = estado,
                                    pestana = pestana,
                                    onEmailChange = onEmailChange,
                                    onPasswordChange = onPasswordChange,
                                    onIniciarSesion = onIniciarSesion,
                                    onGoogleIniciar = onGoogleIniciar,
                                    onGoogleRegistrar = onGoogleRegistrar,
                                    onRegistrar = onRegistrar,
                                    onAbrirRecuperar = { mostrarDialogoRecuperar = true }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DialogoRecuperarContrasena(
    correoInicial: String,
    onDismiss: () -> Unit,
    onEnviar: (String, (Boolean, String) -> Unit) -> Unit
) {
    var correo by remember { mutableStateOf(correoInicial) }
    var enviando by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!enviando) onDismiss() },
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Recuperar contraseña",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ingresa tu correo registrado y te enviaremos un enlace para restablecer tu clave.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it; errorMsg = null },
                    label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    singleLine = true,
                    enabled = !enviando,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !enviando,
                onClick = {
                    enviando = true
                    errorMsg = null
                    onEnviar(correo) { ok, msg ->
                        enviando = false
                        if (!ok) errorMsg = msg
                    }
                }
            ) {
                Text(if (enviando) "Enviando..." else "Enviar enlace")
            }
        },
        dismissButton = {
            TextButton(enabled = !enviando, onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun LogoConPulso(tamano: Dp) {
    val transicion = rememberInfiniteTransition(label = "pulso")
    val escala by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "escala"
    )
    val opacidad by transicion.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "opacidad"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(tamano * 1.45f)
    ) {
        Box(
            modifier = Modifier
                .size(tamano)
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                    alpha = opacidad
                }
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(tamano)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .padding(6.dp)
                .clip(CircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo de ModoGuardian",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun EncabezadoLogin(
    tamanoLogo: Dp,
    pestana: PestanaAcceso,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoConPulso(tamano = tamanoLogo)
        Text(
            text = "MODOGUARDIAN",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (pestana == PestanaAcceso.INICIAR) "Bienvenido, guardián" else "Crea tu cuenta",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = if (pestana == PestanaAcceso.INICIAR) {
                "Inicia sesión para activar tu turno"
            } else {
                "Acceso rápido con rol de Operador"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectorPestanas(
    pestana: PestanaAcceso,
    onPestanaChange: (PestanaAcceso) -> Unit
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        val opciones = PestanaAcceso.entries
        opciones.forEachIndexed { indice, opcion ->
            SegmentedButton(
                selected = opcion == pestana,
                onClick = { onPestanaChange(opcion) },
                shape = SegmentedButtonDefaults.itemShape(index = indice, count = opciones.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    activeBorderColor = MaterialTheme.colorScheme.primary,
                    inactiveContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                    inactiveBorderColor = BordeSutil
                ),
                label = {
                    Text(
                        text = opcion.etiqueta,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    }
}

@Composable
private fun ContenidoPestana(
    estado: LoginUiState,
    pestana: PestanaAcceso,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onIniciarSesion: () -> Unit,
    onGoogleIniciar: () -> Unit,
    onGoogleRegistrar: () -> Unit,
    onRegistrar: (String, String) -> Unit,
    onAbrirRecuperar: () -> Unit
) {
    AnimatedContent(
        targetState = pestana,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
        },
        label = "transicionAcceso"
    ) { tabActual ->
        if (tabActual == PestanaAcceso.INICIAR) {
            FormularioIniciar(
                estado = estado,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onIniciarSesion = onIniciarSesion,
                onGoogle = onGoogleIniciar,
                onAbrirRecuperar = onAbrirRecuperar
            )
        } else {
            FormularioRegistro(
                estado = estado,
                onRegistrar = onRegistrar,
                onGoogle = onGoogleRegistrar
            )
        }
    }
}

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
    unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
    errorContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
    disabledContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.35f),
    unfocusedBorderColor = BordeSutil
)

@Composable
private fun CampoCorreo(
    valor: String,
    onValor: (String) -> Unit,
    error: String?,
    habilitado: Boolean,
    imeAction: ImeAction
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(text = "Correo electrónico") },
        leadingIcon = { Icon(imageVector = Icons.Filled.Email, contentDescription = null) },
        singleLine = true,
        enabled = habilitado,
        isError = error != null,
        supportingText = error?.let { { Text(text = it) } },
        shape = RoundedCornerShape(14.dp),
        colors = coloresCampo(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CampoClave(
    valor: String,
    onValor: (String) -> Unit,
    etiqueta: String,
    visible: Boolean,
    onAlternarVisible: () -> Unit,
    error: String?,
    habilitado: Boolean,
    imeAction: ImeAction
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(text = etiqueta) },
        leadingIcon = { Icon(imageVector = Icons.Filled.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onAlternarVisible) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña"
                )
            }
        },
        singleLine = true,
        enabled = habilitado,
        isError = error != null,
        supportingText = error?.let { { Text(text = it) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        shape = RoundedCornerShape(14.dp),
        colors = coloresCampo(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SeparadorO() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = BordeSutil)
        Text(
            text = "o continúa con",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = BordeSutil)
    }
}

@Composable
internal fun LogoGoogle(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = size.minDimension * 0.2f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 220f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width - inset * 0.4f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
internal fun BotonGoogle(
    texto: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        LogoGoogle()
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
internal fun BotonPrincipal(
    texto: String,
    textoCargando: String,
    cargando: Boolean,
    onClick: () -> Unit,
    conFlecha: Boolean
) {
    val primario = MaterialTheme.colorScheme.primary
    Button(
        onClick = onClick,
        enabled = !cargando,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (!cargando) {
                        Brush.horizontalGradient(listOf(VerdeBrillo, primario))
                    } else {
                        Brush.horizontalGradient(listOf(primario.copy(alpha = 0.5f), primario.copy(alpha = 0.5f)))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = textoCargando,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Text(
                        text = texto,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (conFlecha) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun IndicadorReglaClave(
    cumplida: Boolean,
    texto: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (cumplida) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (cumplida) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = if (cumplida) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FormularioIniciar(
    estado: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onIniciarSesion: () -> Unit,
    onGoogle: () -> Unit,
    onAbrirRecuperar: () -> Unit
) {
    var verClave by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CampoCorreo(
            valor = estado.email,
            onValor = onEmailChange,
            error = estado.errores.email,
            habilitado = !estado.isLoading,
            imeAction = ImeAction.Next
        )
        CampoClave(
            valor = estado.password,
            onValor = onPasswordChange,
            etiqueta = "Contraseña",
            visible = verClave,
            onAlternarVisible = { verClave = !verClave },
            error = estado.errores.password,
            habilitado = !estado.isLoading,
            imeAction = ImeAction.Done
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onAbrirRecuperar,
                enabled = !estado.isLoading,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        estado.errores.general?.let { mensaje ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        BotonPrincipal(
            texto = "Iniciar sesión",
            textoCargando = "Ingresando...",
            cargando = estado.isLoading,
            onClick = onIniciarSesion,
            conFlecha = true
        )
        SeparadorO()
        BotonGoogle(
            texto = "Iniciar sesión con Google",
            habilitado = !estado.isLoading,
            onClick = onGoogle
        )
    }
}

@Composable
private fun FormularioRegistro(
    estado: LoginUiState,
    onRegistrar: (String, String) -> Unit,
    onGoogle: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var verClaves by remember { mutableStateOf(false) }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CampoCorreo(
            valor = email,
            onValor = {
                email = it
                errorLocal = null
            },
            error = null,
            habilitado = !estado.isLoading,
            imeAction = ImeAction.Next
        )
        CampoClave(
            valor = password,
            onValor = {
                password = it
                errorLocal = null
            },
            etiqueta = "Contraseña",
            visible = verClaves,
            onAlternarVisible = { verClaves = !verClaves },
            error = null,
            habilitado = !estado.isLoading,
            imeAction = ImeAction.Next
        )
        CampoClave(
            valor = confirmacion,
            onValor = {
                confirmacion = it
                errorLocal = null
            },
            etiqueta = "Confirmar contraseña",
            visible = verClaves,
            onAlternarVisible = { verClaves = !verClaves },
            error = null,
            habilitado = !estado.isLoading,
            imeAction = ImeAction.Done
        )

        if (password.isNotEmpty() || confirmacion.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IndicadorReglaClave(
                    cumplida = password.length >= 6,
                    texto = "Mínimo 6 caracteres"
                )
                IndicadorReglaClave(
                    cumplida = password.isNotEmpty() && password == confirmacion,
                    texto = "Las contraseñas coinciden"
                )
            }
        }

        val mensaje = errorLocal ?: estado.errores.general
        if (mensaje != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        BotonPrincipal(
            texto = "Crear cuenta",
            textoCargando = "Creando cuenta...",
            cargando = estado.isLoading,
            onClick = {
                val problema = validarRegistro(email, password, confirmacion)
                errorLocal = problema
                if (problema == null) onRegistrar(email.trim(), password)
            },
            conFlecha = false
        )
        SeparadorO()
        BotonGoogle(
            texto = "Registrarme con Google",
            habilitado = !estado.isLoading,
            onClick = onGoogle
        )
    }
}

@Preview(name = "Acceso - iniciar sesión", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun LoginIniciarPreview() {
    ModoGuardianTheme {
        LoginContenido(
            estado = LoginUiState(),
            widthSizeClass = WindowWidthSizeClass.Compact,
            pestana = PestanaAcceso.INICIAR,
            onPestanaChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onSimularSinConexionChange = {},
            onIniciarSesion = {},
            onGoogleIniciar = {},
            onGoogleRegistrar = {},
            onRegistrar = { _, _ -> }
        )
    }
}

@Preview(name = "Acceso - crear cuenta", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun LoginCrearPreview() {
    ModoGuardianTheme {
        LoginContenido(
            estado = LoginUiState(errores = LoginErrores(general = "Ya existe una cuenta con ese correo")),
            widthSizeClass = WindowWidthSizeClass.Compact,
            pestana = PestanaAcceso.CREAR,
            onPestanaChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onSimularSinConexionChange = {},
            onIniciarSesion = {},
            onGoogleIniciar = {},
            onGoogleRegistrar = {},
            onRegistrar = { _, _ -> }
        )
    }
}