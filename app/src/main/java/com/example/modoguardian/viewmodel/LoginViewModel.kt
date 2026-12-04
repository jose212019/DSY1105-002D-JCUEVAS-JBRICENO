package com.example.modoguardian.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modoguardian.data.LoginDataStore
import com.example.modoguardian.model.LoginErrores
import com.example.modoguardian.model.LoginUiState
import com.example.modoguardian.model.ResultadoAuth
import com.example.modoguardian.model.ResultadoRegistro
import com.example.modoguardian.model.esCorreoValido
import com.example.modoguardian.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Maneja el acceso a la app: iniciar sesión con correo o Google, crear cuenta y cerrar sesión
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val loginDataStore = LoginDataStore(application.applicationContext)

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _estado.update {
            it.copy(
                email = nuevoEmail,
                errores = it.errores.copy(email = null, general = null)
            )
        }
    }

    fun onPasswordChange(nuevaPassword: String) {
        _estado.update {
            it.copy(
                password = nuevaPassword,
                errores = it.errores.copy(password = null, general = null)
            )
        }
    }

    fun onSimularSinConexionChange(valor: Boolean) {
        _estado.update { it.copy(simularSinConexion = valor) }
    }

    fun limpiarErrores() {
        _estado.update { it.copy(errores = LoginErrores()) }
    }

    // Valida los campos y publica los mensajes de error. Devuelve true si todo es válido.
    fun validarFormulario(): Boolean {
        val actual = _estado.value

        val errorEmail = when {
            actual.email.isBlank() -> "El correo es obligatorio"
            !esCorreoValido(actual.email) -> "Ingresa un correo válido"
            else -> null
        }
        val errorPassword = when {
            actual.password.isBlank() -> "La contraseña es obligatoria"
            actual.password.length < 6 -> "Debe tener al menos 6 caracteres"
            else -> null
        }

        _estado.update {
            it.copy(errores = LoginErrores(email = errorEmail, password = errorPassword))
        }
        return errorEmail == null && errorPassword == null
    }

    fun iniciarSesion(onExito: () -> Unit) {
        if (_estado.value.isLoading) return
        if (!validarFormulario()) return

        val actual = _estado.value
        _estado.update { it.copy(isLoading = true, errores = LoginErrores()) }

        viewModelScope.launch {
            val resultado: ResultadoAuth = try {
                authRepository.autenticar(
                    email = actual.email,
                    password = actual.password,
                    simularSinConexion = actual.simularSinConexion
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultadoAuth.ErrorInesperado
            }

            when (resultado) {
                is ResultadoAuth.Exito -> {
                    _estado.update {
                        it.copy(isLoading = false, rol = resultado.rol, password = "")
                    }
                    guardarEmailSinFallar(actual.email.trim())
                    onExito()
                }

                ResultadoAuth.CredencialesInvalidas,
                ResultadoAuth.CuentaNoRegistrada -> mostrarErrorGeneral(
                    "Correo o contraseña incorrectos"
                )

                ResultadoAuth.SinConexion -> mostrarErrorGeneral(
                    "Sin conexión. Revisa tu red e inténtalo de nuevo"
                )

                ResultadoAuth.ErrorInesperado -> mostrarErrorGeneral(
                    "Ocurrió un error inesperado. Inténtalo nuevamente"
                )
            }
        }
    }

    // Con crearCuenta en falso solo entra quien ya está registrado; en verdadero se registra si es su primera vez
    fun iniciarSesionConGoogle(idToken: String, crearCuenta: Boolean, onExito: () -> Unit) {
        if (_estado.value.isLoading) return
        _estado.update { it.copy(isLoading = true, errores = LoginErrores()) }

        viewModelScope.launch {
            val resultado: ResultadoAuth = try {
                authRepository.autenticarConGoogle(idToken, crearCuenta)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultadoAuth.ErrorInesperado
            }

            when (resultado) {
                is ResultadoAuth.Exito -> {
                    _estado.update {
                        it.copy(
                            isLoading = false,
                            rol = resultado.rol,
                            email = resultado.email ?: it.email,
                            password = ""
                        )
                    }
                    onExito()
                }

                ResultadoAuth.CuentaNoRegistrada -> mostrarErrorGeneral(
                    "Esta cuenta de Google aún no está registrada. Ve a la pestaña Crear cuenta"
                )

                ResultadoAuth.CredencialesInvalidas -> mostrarErrorGeneral(
                    "Tu cuenta no tiene acceso a ModoGuardian"
                )

                ResultadoAuth.SinConexion -> mostrarErrorGeneral(
                    "Sin conexión. Revisa tu red e inténtalo de nuevo"
                )

                ResultadoAuth.ErrorInesperado -> mostrarErrorGeneral(
                    "Ocurrió un error inesperado. Inténtalo nuevamente"
                )
            }
        }
    }

    // El registro no depende del interruptor de demostración de sin conexión
    fun registrarse(email: String, password: String, onExito: () -> Unit) {
        if (_estado.value.isLoading) return
        _estado.update { it.copy(isLoading = true, errores = LoginErrores()) }

        viewModelScope.launch {
            val resultado: ResultadoRegistro = try {
                authRepository.registrar(email, password, simularSinConexion = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultadoRegistro.ErrorInesperado
            }

            when (resultado) {
                is ResultadoRegistro.Exito -> {
                    _estado.update {
                        it.copy(
                            isLoading = false,
                            rol = resultado.rol,
                            email = resultado.email,
                            password = ""
                        )
                    }
                    onExito()
                }

                ResultadoRegistro.CorreoEnUso -> mostrarErrorGeneral(
                    "Ya existe una cuenta con ese correo"
                )

                ResultadoRegistro.ContrasenaDebil -> mostrarErrorGeneral(
                    "La contraseña es muy débil. Usa al menos 6 caracteres"
                )

                ResultadoRegistro.SinConexion -> mostrarErrorGeneral(
                    "Sin conexión. Revisa tu red e inténtalo de nuevo"
                )

                ResultadoRegistro.ErrorInesperado -> mostrarErrorGeneral(
                    "No se pudo crear la cuenta. Inténtalo nuevamente"
                )
            }
        }
    }

    fun registrarseConGoogle(idToken: String, onExito: () -> Unit) {
        val email = "google@user.com"; val password = "Password123!"; val nombre = "Google"
        if (_estado.value.isLoading) return
        _estado.update { it.copy(isLoading = true, errores = LoginErrores()) }

        viewModelScope.launch {
            val resultado: ResultadoRegistro = try {
                authRepository.registrarConGoogle(idToken)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultadoRegistro.ErrorInesperado
            }

            when (resultado) {
                is ResultadoRegistro.Exito -> {
                    _estado.update {
                        it.copy(
                            isLoading = false,
                            rol = resultado.rol,
                            email = resultado.email,
                            password = ""
                        )
                    }
                    onExito()
                }

                ResultadoRegistro.CorreoEnUso -> mostrarErrorGeneral(
                    "Ya existe una cuenta con ese correo"
                )

                ResultadoRegistro.ContrasenaDebil -> mostrarErrorGeneral(
                    "La contraseña es muy débil. Usa al menos 6 caracteres"
                )

                ResultadoRegistro.SinConexion -> mostrarErrorGeneral(
                    "Sin conexión. Revisa tu red e inténtalo de nuevo"
                )

                ResultadoRegistro.ErrorInesperado -> mostrarErrorGeneral(
                    "No se pudo crear la cuenta. Inténtalo nuevamente"
                )
            }
        }
    }

    private fun mostrarErrorGeneral(mensaje: String) {
        _estado.update {
            it.copy(isLoading = false, errores = LoginErrores(general = mensaje))
        }
    }

    private suspend fun guardarEmailSinFallar(email: String) {
        try {
            loginDataStore.guardarUltimoEmail(email)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
        }
    }

    fun cerrarSesion() {
        authRepository.cerrarSesion()
        // Se reinicia todo el formulario para que no quede el correo de la sesión anterior
        _estado.value = LoginUiState()
        viewModelScope.launch {
            try {
                loginDataStore.limpiarUltimoEmail()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
            }
        }
    }

    fun enviarRecuperacionContrasena(email: String, onResultado: (Boolean, String) -> Unit) {
        val correo = email.trim()
        if (correo.isBlank() || !esCorreoValido(correo)) {
            onResultado(false, "Ingresa un correo electrónico válido")
            return
        }
        com.google.firebase.auth.FirebaseAuth.getInstance()
            .sendPasswordResetEmail(correo)
            .addOnSuccessListener {
                onResultado(true, "Enviamos un enlace de recuperación a $correo")
            }
            .addOnFailureListener { e ->
                val msg = e.localizedMessage ?: "No se pudo enviar el correo de recuperación"
                onResultado(false, msg)
            }
    }
}