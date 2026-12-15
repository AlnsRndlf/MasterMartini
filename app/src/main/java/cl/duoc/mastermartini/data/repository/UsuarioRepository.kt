package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.remote.BackendRetrofitInstance
import cl.duoc.mastermartini.data.remote.MasterMartiniApiService
import cl.duoc.mastermartini.model.LoginRequestDto
import cl.duoc.mastermartini.model.MensajeApiResponse
import cl.duoc.mastermartini.model.RecuperarClaveRequestDto
import cl.duoc.mastermartini.model.UsuarioBackendDto

open class UsuarioRepository(
    private val backendApi: MasterMartiniApiService = BackendRetrofitInstance.api
) {
    open suspend fun registrarUsuario(usuario: UsuarioBackendDto): UsuarioBackendDto {
        return backendApi.registrarUsuario(usuario)
    }

    open suspend fun actualizarUsuario(id: Int, usuario: UsuarioBackendDto): UsuarioBackendDto {
        return backendApi.actualizarUsuario(id, usuario)
    }

    open suspend fun iniciarSesion(correo: String, clave: String): UsuarioBackendDto {
        return backendApi.iniciarSesion(LoginRequestDto(correo.trim(), clave))
    }

    open suspend fun recuperarClave(
        correo: String,
        rutEmpresa: String,
        nuevaClave: String
    ): MensajeApiResponse {
        return backendApi.recuperarClave(
            RecuperarClaveRequestDto(correo.trim(), rutEmpresa.trim(), nuevaClave)
        )
    }

    open suspend fun obtenerUsuarios(): List<UsuarioBackendDto> {
        return backendApi.obtenerUsuarios()
    }
}