@file:OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)

package com.example.modoguardian.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.example.modoguardian.ui.theme.ModoGuardianTheme
import com.example.modoguardian.ui.utils.obtenerWindowSizeClass
import com.example.modoguardian.viewmodel.LoginViewModel
import com.example.modoguardian.viewmodel.MainViewModel
import kotlinx.coroutines.launch

// Las dos pestañas de la pantalla de acceso
enum class PestanaAcceso(val etiqueta: String) {
    INICIAR("Iniciar sesión"),
    CREAR("Crear cuenta")
}

// Pantalla de acceso conectada a los ViewModels: correo, registro y los dos botones de Google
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
        onRegistrar = { email, password -> loginViewModel.registrarse(email, password, irAlInicio) }
    )
}

// Pantalla de acceso adaptable: celular en una columna, tablet y horizontal en una tarjeta con dos columnas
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
    onRegistrar: (String, String) -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (widthSizeClass == WindowWidthSizeClass.Compact) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EncabezadoLogin(tamanoLogo = 72.dp, pestana = pestana)
                    Spacer(modifier = Modifier.height(16.dp))
                    SelectorPestanas(pestana = pestana, onPestanaChange = onPestanaChange)
                    Spacer(modifier = Modifier.height(16.dp))
                    ContenidoPestana(
                        estado = estado,
                        pestana = pestana,
                        onEmailChange = onEmailChange,
                        onPasswordChange = onPasswordChange,
                        onSimularSinConexionChange = onSimularSinConexionChange,
                        onIniciarSesion = onIniciarSesion,
                        onGoogleIniciar = onGoogleIniciar,
                        onGoogleRegistrar = onGoogleRegistrar,
                        onRegistrar = onRegistrar
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .widthIn(max = 900.dp)
                        .fillMaxWidth()
                        .padding(32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(32.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EncabezadoLogin(
                            tamanoLogo = 140.dp,
                            pestana = pestana,
                            modifier = Modifier.weight(1f)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            SelectorPestanas(pestana = pestana, onPestanaChange = onPestanaChange)
                            Spacer(modifier = Modifier.height(16.dp))
                            ContenidoPestana(
                                estado = estado,
                                pestana = pestana,
                                onEmailChange = onEmailChange,
                                onPasswordChange = onPasswordChange,
                                onSimularSinConexionChange = onSimularSinConexionChange,
                                onIniciarSesion = onIniciarSesion,
                                onGoogleIniciar = onGoogleIniciar,
                                onGoogleRegistrar = onGoogleRegistrar,
                                onRegistrar = onRegistrar
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogoConPulso(tamano: Dp) {
    val transicion = rememberInfiniteTransition(label = "pulso")
    val escala by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "escala"
    )
    val opacidad by transicion.animateFloat(
        initialValue = 0.7f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "opacidad"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(tamano * 1.5f)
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
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (pestana == PestanaAcceso.INICIAR) "Bienvenido, guardián" else "Crea tu cuenta",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = if (pestana == PestanaAcceso.INICIAR) {
                "Inicia sesión para activar tu turno"
            } else {
                "Las cuentas nuevas empiezan como Operador"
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
                    activeBorderColor = MaterialTheme.colorScheme.primary
                ),
                label = { Text(text = opcion.etiqueta) }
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
    onSimularSinConexionChange: (Boolean) -> Unit,
    onIniciarSesion: () -> Unit,
    onGoogleIniciar: () -> Unit,
    onGoogleRegistrar: () -> Unit,
    onRegistrar: (String, String) -> Unit
) {
    if (pestana == PestanaAcceso.INICIAR) {
        FormularioIniciar(
            estado = estado,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onSimularSinConexionChange = onSimularSinConexionChange,
            onIniciarSesion = onIniciarSesion,
            onGoogle = onGoogleIniciar
        )
    } else {
        FormularioRegistro(
            estado = estado,
            onRegistrar = onRegistrar,
            onGoogle = onGoogleRegistrar
        )
    }
}

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = MaterialTheme.colorScheme.surface,
    disabledContainerColor = MaterialTheme.colorScheme.surface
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
        supportingText = { error?.let { Text(text = it) } },
        shape = MaterialTheme.shapes.small,
        colors = coloresCampo(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth()
    )
}

// Campo de contraseña con teclado de texto normal, para que no se escondan letras como la ñ o las tildes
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
        supportingText = { error?.let { Text(text = it) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        shape = MaterialTheme.shapes.small,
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
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = "o",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun BotonGoogle(
    texto: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(text = texto)
    }
}

@Composable
private fun BotonPrincipal(
    texto: String,
    textoCargando: String,
    cargando: Boolean,
    onClick: () -> Unit,
    conFlecha: Boolean
) {
    Button(
        onClick = onClick,
        enabled = !cargando,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = textoCargando)
        } else {
            Text(text = texto)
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

@Composable
private fun FormularioIniciar(
    estado: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSimularSinConexionChange: (Boolean) -> Unit,
    onIniciarSesion: () -> Unit,
    onGoogle: () -> Unit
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

        estado.errores.general?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = estado.simularSinConexion,
                onCheckedChange = onSimularSinConexionChange,
                enabled = !estado.isLoading
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Simular sin conexión (demo)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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

        val mensaje = errorLocal ?: estado.errores.general
        if (mensaje != null) {
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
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

@Preview(name = "Acceso - tablet", widthDp = 1100, heightDp = 800, showBackground = true)
@Composable
private fun LoginExpandedPreview() {
    ModoGuardianTheme {
        LoginContenido(
            estado = LoginUiState(),
            widthSizeClass = WindowWidthSizeClass.Expanded,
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