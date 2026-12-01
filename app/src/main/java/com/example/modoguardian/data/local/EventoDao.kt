package com.example.modoguardian.data.local

import androidx.room.*

@Dao
abstract class EventoDao {
    @Query("SELECT * FROM eventos ORDER BY CAST(id AS INTEGER) ASC")
    abstract suspend fun obtenerTodos(): List<EventoEntity>

    @Update
    abstract suspend fun actualizar(evento: EventoEntity)

    @Query("DELETE FROM eventos")
    abstract suspend fun borrarTodos()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarTodos(eventos: List<EventoEntity>)

    @Transaction
    open suspend fun reemplazarTodos(eventos: List<EventoEntity>) {
        borrarTodos()
        insertarTodos(eventos)
    }
}