@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modoguardian.ui.screens

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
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

    var nombre by remember { mutableStateOf("") }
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
            modifier = Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Regístrate como guardián", style = MaterialTheme.typography.headlineMedium)
            Text("Completa tus datos o crea tu acceso rápidamente con Google.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BordeSutil),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nombre, onValueChange = { nombre = it; errorLocal = null },
                        label = { Text("Nombre") }, leadingIcon = { Icon(Icons.Filled.Person, null) },
                        singleLine = true, enabled = !estado.isLoading, shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email, onValueChange = { email = it; errorLocal = null },
                        label = { Text("Correo electrónico") }, leadingIcon = { Icon(Icons.Filled.Email, null) },
                        singleLine = true, enabled = !estado.isLoading, shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it; errorLocal = null },
                        label = { Text("Contraseña (mín. 6 caracteres)") }, leadingIcon = { Icon(Icons.Filled.Lock, null) },
                        trailingIcon = { IconButton(onClick = { verPass = !verPass }) { Icon(if (verPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } },
                        singleLine = true, enabled = !estado.isLoading,
                        visualTransformation = if (verPass) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmacion, onValueChange = { confirmacion = it; errorLocal = null },
                        label = { Text("Confirmar contraseña") }, leadingIcon = { Icon(Icons.Filled.Lock, null) },
                        trailingIcon = { IconButton(onClick = { verConf = !verConf }) { Icon(if (verConf) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } },
                        singleLine = true, enabled = !estado.isLoading,
                        visualTransformation = if (verConf) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val msgError = errorLocal ?: estado.errores.general
                    if (msgError != null) {
                        Text(msgError, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        enabled = !estado.isLoading, shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        onClick = {
                            focusManager.clearFocus()
                            val correo = email.trim()
                            errorLocal = when {
                                nombre.trim().isBlank() -> "Ingresa tu nombre"
                                correo.isBlank() -> "Ingresa tu correo electrónico"
                                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> "Ingresa un correo válido"
                                password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                                password != confirmacion -> "Las contraseñas no coinciden"
                                else -> null
                            }
                            if (errorLocal == null) {
                                loginViewModel.registrarse(nombre.trim(), correo, password) {
                                    mainViewModel.navigateTo(Screen.Home, limpiarPila = true)
                                }
                            }
                        }
                    ) {
                        if (estado.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(10.dp))
                            Text("Creando cuenta...")
                        } else {
                            Text("Crear cuenta", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.weight(1f), color = BordeSutil)
                        Text("O regístrate con", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp))
                        HorizontalDivider(Modifier.weight(1f), color = BordeSutil)
                    }

                    OutlinedButton(
                        onClick = registrarConGoogle, enabled = !estado.isLoading, shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BordeSutil),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Registrarse con Google", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("¿Ya tienes cuenta?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { loginViewModel.limpiarErrores(); onVolverLogin() }) { Text("Iniciar sesión") }
            }
        }
    }
}