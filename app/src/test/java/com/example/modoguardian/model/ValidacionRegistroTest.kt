package com.example.modoguardian.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

// Pruebas de la validación del correo y del formulario de registro
class ValidacionRegistroTest : StringSpec({

    "un registro con correo, contraseña y confirmación correctos no tiene errores" {
        validarRegistro("nuevo@guardian.test", "secreta1", "secreta1").shouldBeNull()
    }

    "el correo es obligatorio" {
        validarRegistro("  ", "secreta1", "secreta1") shouldBe "El correo es obligatorio"
    }

    "un correo sin arroba o sin dominio no es válido" {
        validarRegistro("nuevo.guardian.test", "secreta1", "secreta1") shouldBe "Ingresa un correo válido"
        validarRegistro("nuevo@guardian", "secreta1", "secreta1") shouldBe "Ingresa un correo válido"
    }

    "la contraseña debe tener al menos 6 caracteres" {
        validarRegistro("nuevo@guardian.test", "12345", "12345") shouldBe "La contraseña debe tener al menos 6 caracteres"
    }

    "la confirmación es obligatoria y debe coincidir" {
        validarRegistro("nuevo@guardian.test", "secreta1", "") shouldBe "Confirma tu contraseña"
        validarRegistro("nuevo@guardian.test", "secreta1", "secreta2") shouldBe "Las contraseñas no coinciden"
    }

    "la contraseña acepta ñ, tildes y símbolos" {
        validarRegistro("nuevo@guardian.test", "Contraseña-ñandú_1", "Contraseña-ñandú_1").shouldBeNull()
    }

    "esCorreoValido acepta letras con tilde o ñ y rechaza espacios en medio" {
        esCorreoValido("ñandú@guardian.test") shouldBe true
        esCorreoValido("con espacio@guardian.test") shouldBe false
    }
})