package com.example.mpaz_real_real.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mpaz_real_real.model.Asignacion
import com.example.mpaz_real_real.model.Estudiante
import com.example.mpaz_real_real.model.RespuestaEntregada
import kotlinx.coroutines.flow.Flow

import androidx.room.Update
@Dao
interface AsignacionDao {

    @Query("SELECT * FROM estudiantes ORDER BY codigo")
    fun observarEstudiantes(): Flow<List<Estudiante>>

    @Query("SELECT * FROM asignaciones ORDER BY rowid")
    fun observarAsignaciones(): Flow<List<Asignacion>>

    @Query("SELECT * FROM respuestas ORDER BY codigoTemporal, numeroPregunta")
    fun observarRespuestas(): Flow<List<RespuestaEntregada>>

    @Query("SELECT * FROM estudiantes ORDER BY codigo")
    suspend fun obtenerEstudiantes(): List<Estudiante>

    @Query("SELECT * FROM asignaciones ORDER BY rowid")
    suspend fun obtenerAsignaciones(): List<Asignacion>

    @Query("SELECT * FROM respuestas ORDER BY codigoTemporal, numeroPregunta")
    suspend fun obtenerRespuestas(): List<RespuestaEntregada>

    @Query("SELECT * FROM asignaciones WHERE codigoTemporal = :codigo")
    suspend fun buscarAsignacion(codigo: String): Asignacion?

    @Query("SELECT * FROM estudiantes WHERE usuario = :usuario")
    suspend fun buscarEstudianteDeUsuario(usuario: String): Estudiante?

    @Query("SELECT * FROM asignaciones WHERE estudianteCodigo = :codigo ORDER BY rowid")
    suspend fun buscarAsignacionesDeEstudiante(codigo: String): List<Asignacion>

    @Query("SELECT COUNT(*) FROM estudiantes")
    suspend fun contarEstudiantes(): Int

    @Insert
    suspend fun insertarEstudiante(estudiante: Estudiante)

    @Insert
    suspend fun insertarAsignacion(asignacion: Asignacion)

    @Insert
    suspend fun insertarRespuesta(respuesta: RespuestaEntregada)

    @Query("DELETE FROM respuestas WHERE codigoTemporal = :codigo")
    suspend fun borrarRespuestasDe(codigo: String)

    @Update
    suspend fun actualizarAsignacion(asignacion: Asignacion)
}