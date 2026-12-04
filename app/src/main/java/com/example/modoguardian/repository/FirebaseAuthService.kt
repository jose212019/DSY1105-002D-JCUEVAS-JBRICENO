package com.example.modoguardian.repository

import com.example.modoguardian.model.ResultadoAuth
import com.example.modoguardian.model.ResultadoRegistro
import com.example.modoguardian.model.Rol
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

// Autenticación con Firebase (correo y Google): el rol de cada persona se lee o se crea en la colección usuarios de Firestore
class FirebaseAuthService(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthService {

    override suspend fun iniciarSesion(email: String, password: String): ResultadoAuth {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            resolverAcceso(
                email = email,
                nombre = null,
                crearSiNoExiste = false,
                resultadoSiNoExiste = ResultadoAuth.CredencialesInvalidas
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            traducirError(e)
        }
    }

    override suspend fun iniciarSesionConGoogle(idToken: String, crearCuenta: Boolean): ResultadoAuth {
        return try {
            val credencial = GoogleAuthProvider.getCredential(idToken, null)
            val usuario = auth.signInWithCredential(credencial).await().user
            val email = usuario?.email?.lowercase()

            if (email == null) {
                auth.signOut()
                ResultadoAuth.ErrorInesperado
            } else {
                resolverAcceso(
                    email = email,
                    nombre = usuario.displayName,
                    crearSiNoExiste = crearCuenta,
                    resultadoSiNoExiste = ResultadoAuth.CuentaNoRegistrada
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            traducirError(e)
        }
    }

    // Crea la cuenta en Firebase y su ficha en usuarios con el rol de menos permisos (Operador)
    override suspend fun registrar(email: String, password: String): ResultadoRegistro {
        return try {
            val creado = auth.createUserWithEmailAndPassword(email, password).await().user
            try {
                db.collection("usuarios").document(email).set(
                    mapOf(
                        "rol" to Rol.OPERADOR.name,
                        "nombre" to nombreDesdeCorreo(email),
                        "activo" to true
                    )
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si no se pudo guardar la ficha se elimina la cuenta recién creada, para poder reintentar
                try {
                    creado?.delete()?.await()
                } catch (ignorado: Exception) {
                }
                auth.signOut()
                throw e
            }
            ResultadoRegistro.Exito(Rol.OPERADOR, email)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            traducirErrorRegistro(e)
        }
    }

    override suspend fun registrarConGoogle(idToken: String): ResultadoRegistro {
        return try {
            val res = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
            val u = res.user ?: return ResultadoRegistro.CorreoEnUso
            val email = u.email ?: return ResultadoRegistro.CorreoEnUso
            val esNuevo = res.additionalUserInfo?.isNewUser ?: false
            val existe = try { db.collection("usuarios").document(email).get().await().exists() } catch (e: CancellationException) { throw e } catch (_: Exception) { false }
            if (!esNuevo || existe) {
                auth.signOut()
                return ResultadoRegistro.CorreoEnUso
            }
            try { db.collection("usuarios").document(email).set(mapOf("rol" to Rol.OPERADOR.name, "nombre" to (u.displayName ?: email.substringBefore("@")), "activo" to true)).await() } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            ResultadoRegistro.Exito(Rol.OPERADOR, email)
        } catch (e: CancellationException) { throw e } catch (e: Exception) { traducirErrorRegistro(e) }
    }

    override fun cerrarSesion() {
        auth.signOut()
    }

    private fun nombreDesdeCorreo(email: String): String {
        return email.substringBefore("@").replaceFirstChar { it.uppercase() }
    }

    // Busca el rol de la persona; si no existe, la crea como Operador cuando se permite, o devuelve el resultado indicado
    private suspend fun resolverAcceso(
        email: String,
        nombre: String?,
        crearSiNoExiste: Boolean,
        resultadoSiNoExiste: ResultadoAuth
    ): ResultadoAuth {
        val referencia = db.collection("usuarios").document(email)
        val documento = referencia.get().await()

        if (!documento.exists()) {
            if (!crearSiNoExiste) {
                auth.signOut()
                return resultadoSiNoExiste
            }
            referencia.set(
                mapOf(
                    "rol" to Rol.OPERADOR.name,
                    "nombre" to (nombre ?: nombreDesdeCorreo(email)),
                    "activo" to true
                )
            ).await()
            return ResultadoAuth.Exito(Rol.OPERADOR, email)
        }

        val rol = Rol.entries.firstOrNull { it.name == documento.getString("rol") }
        val activo = documento.getBoolean("activo") ?: true

        if (rol == null || !activo) {
            auth.signOut()
            return ResultadoAuth.CredencialesInvalidas
        }
        return ResultadoAuth.Exito(rol, email)
    }

    private fun traducirErrorRegistro(e: Exception): ResultadoRegistro {
        return when (e) {
            is FirebaseAuthUserCollisionException -> ResultadoRegistro.CorreoEnUso
            is FirebaseAuthWeakPasswordException -> ResultadoRegistro.ContrasenaDebil
            is FirebaseNetworkException -> ResultadoRegistro.SinConexion
            is FirebaseFirestoreException -> {
                if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                    ResultadoRegistro.SinConexion
                } else {
                    ResultadoRegistro.ErrorInesperado
                }
            }
            else -> ResultadoRegistro.ErrorInesperado
        }
    }

    private fun traducirError(e: Exception): ResultadoAuth {
        return when (e) {
            is FirebaseAuthInvalidUserException -> ResultadoAuth.CredencialesInvalidas
            is FirebaseAuthInvalidCredentialsException -> ResultadoAuth.CredencialesInvalidas
            is FirebaseNetworkException -> ResultadoAuth.SinConexion
            is FirebaseFirestoreException -> {
                if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                    ResultadoAuth.SinConexion
                } else {
                    ResultadoAuth.ErrorInesperado
                }
            }
            else -> ResultadoAuth.ErrorInesperado
        }
    }
}