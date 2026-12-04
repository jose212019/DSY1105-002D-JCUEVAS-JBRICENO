@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modoguardian.ui.screens

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.modoguardian.R
import com.example.modoguardian.data.GoogleSignInHelper
import com.example.modoguardian.data.ResultadoGoogle
import com.example.modoguardian.navigation.Screen
import com.example.modoguardian.ui.theme.BordeSutil
import com.example.modoguardian.viewmodel.LoginViewModel
import com.example.modoguardian.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(loginViewModel: LoginViewModel, mainViewModel: MainViewModel, onVolverLogin: () -> Unit) {
    val estado by loginViewModel.estado.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var verPass by remember { mutableStateOf(false) }
    var verConf by remember { mutableStateOf(false) }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    val registrarConGoogle: () -> Unit = {
        scope.launch {
            val helper = GoogleSignInHelper(context.getString(R.string.default_web_client_id))
            when (val res = helper.obtenerIdToken(context)) {
                is ResultadoGoogle.Token -> loginViewModel.registrarseConGoogle(res.idToken) {
                    mainViewModel.navigateTo(Screen.Home, limpiarPila = true)
                }
                ResultadoGoogle.Cancelado -> Unit
                ResultadoGoogle.SinCuentas -> Toast.makeText(context, "No hay cuentas de Google en este dispositivo", Toast.LENGTH_SHORT).show()
                ResultadoGoogle.Error -> Toast.makeText(context, "No se pudo continuar con Google", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
        unfocusedBorderColor = BordeSutil
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = { loginViewModel.limpiarErrores(); onVolverLogin() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Regístrate como guardián",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Ingresa tu correo y contraseña o crea tu acceso con Google.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BordeSutil),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorLocal = null },
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, null) },
                        singleLine = true,
                        enabled = !estado.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorLocal = null },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { verPass = !verPass }) {
                                Icon(if (verPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
                            }
                        },
                        singleLine = true,
                        enabled = !estado.isLoading,
                        visualTransformation = if (verPass) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmacion,
                        onValueChange = { confirmacion = it; errorLocal = null },
                        label = { Text("Confirmar contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { verConf = !verConf }) {
                                Icon(if (verConf) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
                            }
                        },
                        singleLine = true,
                        enabled = !estado.isLoading,
                        visualTransformation = if (verConf) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier.fillMaxWidth()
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

                    val msgError = errorLocal ?: estado.errores.general
                    if (msgError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msgError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    BotonPrincipal(
                        texto = "Crear cuenta",
                        textoCargando = "Creando cuenta...",
                        cargando = estado.isLoading,
                        conFlecha = false,
                        onClick = {
                            focusManager.clearFocus()
                            val correo = email.trim()
                            errorLocal = when {
                                correo.isBlank() -> "Ingresa tu correo electrónico"
                                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> "Ingresa un correo válido"
                                password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                                password != confirmacion -> "Las contraseñas no coinciden"
                                else -> null
                            }
                            if (errorLocal == null) {
                                loginViewModel.registrarse(correo, password) {
                                    mainViewModel.navigateTo(Screen.Home, limpiarPila = true)
                                }
                            }
                        }
                    )

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.weight(1f), color = BordeSutil)
                        Text(
                            text = "o continúa con",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(Modifier.weight(1f), color = BordeSutil)
                    }

                    BotonGoogle(
                        texto = "Registrarme con Google",
                        habilitado = !estado.isLoading,
                        onClick = registrarConGoogle
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Ya tienes cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { loginViewModel.limpiarErrores(); onVolverLogin() }) {
                    Text("Iniciar sesión")
                }
            }
        }
    }
}