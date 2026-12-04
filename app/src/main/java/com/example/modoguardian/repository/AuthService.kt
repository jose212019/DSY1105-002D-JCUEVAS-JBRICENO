package com.example.modoguardian.repository

import com.example.modoguardian.model.ResultadoAuth
import com.example.modoguardian.model.ResultadoRegistro

// Contrato del servicio de autenticación: permite cambiar Firebase por un servicio falso en los tests
interface AuthService {
    suspend fun iniciarSesion(email: String, password: String): ResultadoAuth
    suspend fun iniciarSesionConGoogle(idToken: String, crearCuenta: Boolean): ResultadoAuth
    suspend fun registrar(email: String, password: String): ResultadoRegistro
    suspend fun registrarConGoogle(idToken: String): ResultadoRegistro
    fun cerrarSesion()
}