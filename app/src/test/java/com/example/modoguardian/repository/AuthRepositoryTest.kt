package com.example.modoguardian.repository

import com.example.modoguardian.model.ResultadoAuth
import com.example.modoguardian.model.ResultadoRegistro
import com.example.modoguardian.model.Rol
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest

// Pruebas de AuthRepository con un AuthService simulado con MockK
class AuthRepositoryTest : StringSpec({

    "un inicio de sesión correcto devuelve el rol que entrega el servicio" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesion("admin@guardian.test", "123456") } returns ResultadoAuth.Exito(Rol.ADMIN)

        val resultado = AuthRepository(servicio).autenticar("admin@guardian.test", "123456", false)

        resultado shouldBe ResultadoAuth.Exito(Rol.ADMIN)
    }

    "el correo se limpia: sin espacios y en minúsculas antes de llamar al servicio" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesion("operador@guardian.test", "123456") } returns ResultadoAuth.Exito(Rol.OPERADOR)

        val resultado = AuthRepository(servicio).autenticar("  OPERADOR@Guardian.Test ", "123456", false)

        resultado shouldBe ResultadoAuth.Exito(Rol.OPERADOR)
        coVerify(exactly = 1) { servicio.iniciarSesion("operador@guardian.test", "123456") }
    }

    "las credenciales inválidas del servicio se propagan tal cual" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesion(any(), any()) } returns ResultadoAuth.CredencialesInvalidas

        AuthRepository(servicio).autenticar("admin@guardian.test", "clave-mala", false) shouldBe ResultadoAuth.CredencialesInvalidas
    }

    "un error de conexión del servicio se propaga tal cual" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesion(any(), any()) } returns ResultadoAuth.SinConexion

        AuthRepository(servicio).autenticar("admin@guardian.test", "123456", false) shouldBe ResultadoAuth.SinConexion
    }

    "con la simulación de conexión caída devuelve SinConexion y no llama al servicio" {
        val servicio = mockk<AuthService>()

        val resultado = AuthRepository(servicio).autenticar("admin@guardian.test", "123456", true)

        resultado shouldBe ResultadoAuth.SinConexion
        coVerify(exactly = 0) { servicio.iniciarSesion(any(), any()) }
    }

    "iniciar con Google entrega el token al servicio sin crear la cuenta" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesionConGoogle("token-123", false) } returns ResultadoAuth.Exito(Rol.OPERADOR, "alguien@gmail.com")

        val resultado = AuthRepository(servicio).autenticarConGoogle("token-123", false)

        resultado shouldBe ResultadoAuth.Exito(Rol.OPERADOR, "alguien@gmail.com")
        coVerify(exactly = 1) { servicio.iniciarSesionConGoogle("token-123", false) }
    }

    "registrarse con Google le pide al servicio que cree la cuenta" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesionConGoogle("token-123", true) } returns ResultadoAuth.Exito(Rol.OPERADOR, "nuevo@gmail.com")

        val resultado = AuthRepository(servicio).autenticarConGoogle("token-123", true)

        resultado shouldBe ResultadoAuth.Exito(Rol.OPERADOR, "nuevo@gmail.com")
        coVerify(exactly = 1) { servicio.iniciarSesionConGoogle("token-123", true) }
    }

    "iniciar con Google propaga cuando la cuenta aún no está registrada" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.iniciarSesionConGoogle(any(), any()) } returns ResultadoAuth.CuentaNoRegistrada

        AuthRepository(servicio).autenticarConGoogle("token-123", false) shouldBe ResultadoAuth.CuentaNoRegistrada
    }

    "si el servicio tarda demasiado, devuelve SinConexion en vez de quedarse cargando" {
        runTest {
            val servicio = mockk<AuthService>()
            coEvery { servicio.iniciarSesionConGoogle(any(), any()) } coAnswers {
                delay(60_000)
                ResultadoAuth.Exito(Rol.OPERADOR)
            }

            AuthRepository(servicio).autenticarConGoogle("token-123", true) shouldBe ResultadoAuth.SinConexion
        }
    }

    "registrar limpia el correo y entrega solo correo y contraseña al servicio" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.registrar("nuevo@guardian.test", "secreta1") } returns ResultadoRegistro.Exito(Rol.OPERADOR, "nuevo@guardian.test")

        val resultado = AuthRepository(servicio).registrar("  Nuevo@Guardian.Test ", "secreta1", false)

        resultado shouldBe ResultadoRegistro.Exito(Rol.OPERADOR, "nuevo@guardian.test")
        coVerify(exactly = 1) { servicio.registrar("nuevo@guardian.test", "secreta1") }
    }

    "registrar propaga cuando el correo ya está en uso" {
        val servicio = mockk<AuthService>()
        coEvery { servicio.registrar(any(), any()) } returns ResultadoRegistro.CorreoEnUso

        AuthRepository(servicio).registrar("admin@guardian.test", "secreta1", false) shouldBe ResultadoRegistro.CorreoEnUso
    }

    "registrar con la simulación de conexión caída no llama al servicio" {
        val servicio = mockk<AuthService>()

        val resultado = AuthRepository(servicio).registrar("nuevo@guardian.test", "secreta1", true)

        resultado shouldBe ResultadoRegistro.SinConexion
        coVerify(exactly = 0) { servicio.registrar(any(), any()) }
    }

    "si el registro tarda demasiado, devuelve SinConexion" {
        runTest {
            val servicio = mockk<AuthService>()
            coEvery { servicio.registrar(any(), any()) } coAnswers {
                delay(60_000)
                ResultadoRegistro.Exito(Rol.OPERADOR, "nuevo@guardian.test")
            }

            AuthRepository(servicio).registrar("nuevo@guardian.test", "secreta1", false) shouldBe ResultadoRegistro.SinConexion
        }
    }

    "cerrarSesion() delega en el servicio" {
        val servicio = mockk<AuthService>(relaxed = true)

        AuthRepository(servicio).cerrarSesion()

        verify(exactly = 1) { servicio.cerrarSesion() }
    }
})