package com.example.modoguardian.model

private val PATRON_CORREO = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

// Un correo es válido si tiene texto, una arroba y un dominio con punto, sin restringir las letras que se usen
fun esCorreoValido(correo: String): Boolean {
    return PATRON_CORREO.matches(correo.trim())
}

// Valida el formulario de registro y devuelve el mensaje del primer problema, o null si todo está bien
fun validarRegistro(email: String, password: String, confirmacion: String): String? {
    return when {
        email.isBlank() -> "El correo es obligatorio"
        !esCorreoValido(email) -> "Ingresa un correo válido"
        password.isBlank() -> "La contraseña es obligatoria"
        password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
        confirmacion.isBlank() -> "Confirma tu contraseña"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }
}