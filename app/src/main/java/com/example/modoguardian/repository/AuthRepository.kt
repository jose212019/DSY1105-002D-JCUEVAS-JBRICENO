package com.example.modoguardian.repository

import com.example.modoguardian.model.ResultadoAuth
import com.example.modoguardian.model.ResultadoRegistro
import kotlinx.coroutines.withTimeoutOrNull

private const val TIEMPO_MAXIMO_MS = 20_000L

// Repositorio de autenticación: normaliza el correo, maneja la simulación sin conexión y corta las esperas demasiado largas
class AuthRepository(private val servicio: AuthService = FirebaseAuthService()) {

    suspend fun autenticar(
        email: String,
        password: String,
        simularSinConexion: Boolean
    ): ResultadoAuth {
        // Interruptor de demostración: simula una caída de conexión sin llamar al servicio
        if (simularSinConexion) return ResultadoAuth.SinConexion

        return withTimeoutOrNull(TIEMPO_MAXIMO_MS) {
            servicio.iniciarSesion(email.trim().lowercase(), password)
        } ?: ResultadoAuth.SinConexion
    }

    // Con crearCuenta en falso solo entra quien ya está registrado; en verdadero la cuenta se crea si no existe
    suspend fun autenticarConGoogle(idToken: String, crearCuenta: Boolean): ResultadoAuth {
        return withTimeoutOrNull(TIEMPO_MAXIMO_MS) {
            servicio.iniciarSesionConGoogle(idToken, crearCuenta)
        } ?: ResultadoAuth.SinConexion
    }

    suspend fun registrar(
        email: String,
        password: String,
        simularSinConexion: Boolean
    ): ResultadoRegistro {
        if (simularSinConexion) return ResultadoRegistro.SinConexion

        return withTimeoutOrNull(TIEMPO_MAXIMO_MS) {
            servicio.registrar(email.trim().lowercase(), password)
        } ?: ResultadoRegistro.SinConexion
    }

    suspend fun registrarConGoogle(idToken: String): ResultadoRegistro = servicio.registrarConGoogle(idToken)

    fun cerrarSesion() {
        servicio.cerrarSesion()
    }
}