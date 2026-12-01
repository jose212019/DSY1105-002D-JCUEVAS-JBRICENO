package com.example.modoguardian.repository

import com.example.modoguardian.data.local.*
import com.example.modoguardian.data.model.*
import com.example.modoguardian.data.remote.*
import com.example.modoguardian.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*

data class CargaEventos(val eventos: List<SecurityEvent>, val desdeCache: Boolean)

class SecurityRepository(
    private val api: ApiService = RetrofitInstance.api,
    private val eventoDao: EventoDao? = null,
    private val accionDao: AccionDao? = null
) {
    suspend fun getSecurityEvents(): CargaEventos {
        val locales = try { eventoDao?.obtenerTodos()?.associateBy { it.id }.orEmpty() } catch (_: Exception) { emptyMap() }
        val eventos = try {
            api.getPosts().map { post ->
                val m = post.toSecurityEvent()
                locales[m.id]?.let { m.copy(timestamp = it.marcaTiempo) } ?: m
            }
        } catch (e: CancellationException) { throw e } catch (e: Exception) { return desdeBaseLocal(e) }
        try { eventoDao?.reemplazarTodos(eventos.map { it.toEntity() }) } catch (e: CancellationException) { throw e } catch (_: Exception) {}
        return CargaEventos(eventos, false)
    }

    private suspend fun desdeBaseLocal(causa: Exception): CargaEventos {
        val guardados = try { eventoDao?.obtenerTodos().orEmpty() } catch (e: CancellationException) { throw e } catch (_: Exception) { emptyList() }
        if (guardados.isEmpty()) throw causa
        return CargaEventos(guardados.map { it.toSecurityEvent() }, true)
    }

    suspend fun actualizarEventoLocal(evento: SecurityEvent) {
        try { eventoDao?.actualizar(evento.toEntity()) } catch (e: CancellationException) { throw e } catch (_: Exception) {}
    }

    suspend fun createEvent(titulo: String, descripcion: String, severidad: Severidad = Severidad.BAJA, camara: String = ""): SecurityEvent =
        api.createPost(Post(1, 0, titulo, descripcion, severidad.clave, false, camara)).toSecurityEvent()

    suspend fun updateEvent(evento: SecurityEvent): SecurityEvent {
        val act = api.updatePost(evento.id, evento.toPost()).toSecurityEvent().copy(timestamp = evento.timestamp)
        actualizarEventoLocal(act)
        return act
    }

    suspend fun deleteEvent(id: String): Boolean = api.deletePost(id).isSuccessful

    suspend fun registrarAccion(tipo: TipoAccion, evento: SecurityEvent, usuario: String, rol: String) {
        accionDao?.insertar(AccionEntity(eventoId = evento.id, eventoTitulo = evento.title, tipo = tipo.name, usuario = usuario, rol = rol, fecha = System.currentTimeMillis()))
    }

    fun observarAcciones(): Flow<List<Accion>> = accionDao?.observarTodas()?.map { l -> l.map { it.toAccion() } } ?: flowOf(emptyList())
}