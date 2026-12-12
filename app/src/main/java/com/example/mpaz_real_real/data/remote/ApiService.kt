package com.example.mpaz_real_real.data.remote

import com.example.mpaz_real_real.data.model.ActividadResponse
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.model.Pregunta
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import com.example.mpaz_real_real.data.model.LoginRequest
import com.example.mpaz_real_real.data.model.SolicitudRequest
import com.example.mpaz_real_real.data.model.SolicitudResponse
import com.example.mpaz_real_real.data.model.UsuarioResponse
import com.example.mpaz_real_real.data.model.SolicitudCuentaRequest
import com.example.mpaz_real_real.data.model.SolicitudCuentaResponse
import com.example.mpaz_real_real.data.model.AsignarRolRequest
import com.example.mpaz_real_real.data.model.PerfilRequest

interface ApiService {
    @GET("/api/actividad")
    suspend fun obtenerActividades(): List<ActividadResponse>

    @GET("/api/actividad")
    suspend fun buscarActividades(@Query("search") codigo: String): List<ActividadResponse>

    @POST("/api/actividad")
    suspend fun crearActividad(@Body actividad: Actividad): ActividadResponse

    @PUT("/api/actividad/{id}")
    suspend fun actualizarActividad(@Path("id") id: Int, @Body actividad: Actividad): ActividadResponse

    @DELETE("/api/actividad/{id}")
    suspend fun eliminarActividad(@Path("id") id: Int)

    @GET("/api/pregunta")
    suspend fun obtenerPreguntas(@Query("actividad") codigo: String): List<Pregunta>

    @POST("/api/pregunta")
    suspend fun crearPregunta(@Body pregunta: Pregunta): Pregunta

    @DELETE("/api/pregunta/{id}")
    suspend fun eliminarPregunta(@Path("id") id: Long)

    @POST("/api/usuario/login")
    suspend fun ingresar(@Body login: LoginRequest): UsuarioResponse

    @PUT("/api/usuario/{usuario}/perfil")
    suspend fun actualizarPerfil(@Path("usuario") usuario: String, @Body perfil: PerfilRequest): UsuarioResponse

    @POST("/api/solicitud")
    suspend fun crearSolicitud(@Body solicitud: SolicitudRequest): SolicitudResponse

    @GET("/api/solicitud")
    suspend fun obtenerSolicitudes(): List<SolicitudResponse>

    @PUT("/api/solicitud/{id}/aceptar")
    suspend fun aceptarSolicitud(@Path("id") id: Int): SolicitudResponse

    @PUT("/api/solicitud/{id}/rechazar")
    suspend fun rechazarSolicitud(@Path("id") id: Int): SolicitudResponse

    @POST("/api/cuenta")
    suspend fun crearCuenta(@Body solicitud: SolicitudCuentaRequest): SolicitudCuentaResponse

    @GET("/api/cuenta")
    suspend fun obtenerCuentas(): List<SolicitudCuentaResponse>

    @PUT("/api/cuenta/{id}/aceptar")
    suspend fun aceptarCuenta(@Path("id") id: Int, @Body rol: AsignarRolRequest): SolicitudCuentaResponse

    @DELETE("/api/cuenta/{id}")
    suspend fun rechazarCuenta(@Path("id") id: Int)
}