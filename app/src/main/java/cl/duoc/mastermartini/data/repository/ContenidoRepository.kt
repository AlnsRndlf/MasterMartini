package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.local.AppDataBase
import cl.duoc.mastermartini.data.local.ContenidoDao
import cl.duoc.mastermartini.data.local.toDomain
import cl.duoc.mastermartini.data.local.toEntity
import cl.duoc.mastermartini.data.remote.BackendRetrofitInstance
import cl.duoc.mastermartini.data.remote.MasterMartiniApiService
import cl.duoc.mastermartini.model.Contenido
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

open class ContenidoRepository(
    private val dao: ContenidoDao,
    private val backendApi: MasterMartiniApiService = BackendRetrofitInstance.api
) {

    open var ultimoErrorRed: String? = null
        protected set

    open val contenidos: Flow<List<Contenido>> = dao.obtenerTodos().map { listaEntities ->
        listaEntities.map { it.toDomain() }
    }

    open suspend fun sincronizarConServidor(): Boolean {
        return try {
            val remotos = backendApi.obtenerContenidos()
            dao.eliminarTodos()
            dao.insertarVarios(remotos.map { it.toEntity() })
            ultimoErrorRed = null
            true
        } catch (e: SocketTimeoutException) {
            ultimoErrorRed = "Modo local (Room): tiempo de espera agotado con Spring Boot"
            precargarSiEstaVacio()
            false
        } catch (e: HttpException) {
            ultimoErrorRed = "Modo local (Room): error HTTP ${e.code()} del servidor"
            precargarSiEstaVacio()
            false
        } catch (e: IOException) {
            ultimoErrorRed = "Modo local (Room): sin conexión con el microservicio"
            precargarSiEstaVacio()
            false
        } catch (e: Exception) {
            ultimoErrorRed = "Modo local (Room): ${e.localizedMessage ?: "error inesperado"}"
            precargarSiEstaVacio()
            false
        }
    }

    open suspend fun precargarSiEstaVacio() {
        if (dao.contarRegistros() == 0) {
            dao.insertarVarios(AppDataBase.obtenerContenidosIniciales())
        }
    }

    open suspend fun obtenerPorId(id: Int): Contenido? {
        return dao.obtenerPorId(id)?.toDomain()
    }

    open suspend fun insertar(contenido: Contenido): Boolean {
        return try {
            val creadoRemoto = backendApi.crearContenido(contenido)
            dao.insertar(creadoRemoto.toEntity())
            ultimoErrorRed = null
            true
        } catch (e: SocketTimeoutException) {
            ultimoErrorRed = "Guardado en Room: servidor lento (timeout)"
            dao.insertar(contenido.toEntity())
            false
        } catch (e: HttpException) {
            ultimoErrorRed = "Guardado en Room: servidor rechazó solicitud (HTTP ${e.code()})"
            dao.insertar(contenido.toEntity())
            false
        } catch (e: IOException) {
            ultimoErrorRed = "Guardado en Room: sin conexión al servidor"
            dao.insertar(contenido.toEntity())
            false
        } catch (e: Exception) {
            ultimoErrorRed = "Guardado en Room: ${e.localizedMessage ?: "error de red"}"
            dao.insertar(contenido.toEntity())
            false
        }
    }

    open suspend fun actualizar(contenido: Contenido): Boolean {
        return try {
            val actualizadoRemoto = backendApi.actualizarContenido(contenido.id, contenido)
            dao.actualizar(actualizadoRemoto.toEntity())
            ultimoErrorRed = null
            true
        } catch (e: SocketTimeoutException) {
            ultimoErrorRed = "Actualizado en Room: tiempo de espera agotado"
            dao.actualizar(contenido.toEntity())
            false
        } catch (e: HttpException) {
            ultimoErrorRed = "Actualizado en Room: error HTTP ${e.code()}"
            dao.actualizar(contenido.toEntity())
            false
        } catch (e: IOException) {
            ultimoErrorRed = "Actualizado en Room: sin conexión al servidor"
            dao.actualizar(contenido.toEntity())
            false
        } catch (e: Exception) {
            ultimoErrorRed = "Actualizado en Room: ${e.localizedMessage ?: "error de red"}"
            dao.actualizar(contenido.toEntity())
            false
        }
    }

    open suspend fun eliminar(contenido: Contenido): Boolean {
        return try {
            backendApi.eliminarContenido(contenido.id)
            dao.eliminar(contenido.toEntity())
            ultimoErrorRed = null
            true
        } catch (e: SocketTimeoutException) {
            ultimoErrorRed = "Eliminado en Room: tiempo de espera agotado"
            dao.eliminar(contenido.toEntity())
            false
        } catch (e: HttpException) {
            ultimoErrorRed = "Eliminado en Room: error HTTP ${e.code()}"
            dao.eliminar(contenido.toEntity())
            false
        } catch (e: IOException) {
            ultimoErrorRed = "Eliminado en Room: sin conexión al servidor"
            dao.eliminar(contenido.toEntity())
            false
        } catch (e: Exception) {
            ultimoErrorRed = "Eliminado en Room: ${e.localizedMessage ?: "error de red"}"
            dao.eliminar(contenido.toEntity())
            false
        }
    }
}