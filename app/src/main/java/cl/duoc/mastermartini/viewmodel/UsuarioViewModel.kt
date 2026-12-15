package cl.duoc.mastermartini.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import cl.duoc.mastermartini.model.RolUsuario
import cl.duoc.mastermartini.model.UsuarioBackendDto
import cl.duoc.mastermartini.model.UsuarioErrores
import cl.duoc.mastermartini.model.UsuarioUiState
import cl.duoc.mastermartini.ui.utils.ValidadorUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class UsuarioViewModel(
    private val usuarioRepository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(value = UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado.asStateFlow()

    private val _imagenPerfilUri = MutableStateFlow<Uri?>(value = null)
    val imagenPerfilUri: StateFlow<Uri?> = _imagenPerfilUri.asStateFlow()

    private val _cargandoAuth = MutableStateFlow(false)
    val cargandoAuth: StateFlow<Boolean> = _cargandoAuth.asStateFlow()

    private val _errorAuth = MutableStateFlow<String?>(null)
    val errorAuth: StateFlow<String?> = _errorAuth.asStateFlow()

    private val _mensajeAuth = MutableStateFlow<String?>(null)
    val mensajeAuth: StateFlow<String?> = _mensajeAuth.asStateFlow()

    private val _directorioUsuarios = MutableStateFlow<List<UsuarioBackendDto>>(emptyList())
    val directorioUsuarios: StateFlow<List<UsuarioBackendDto>> = _directorioUsuarios.asStateFlow()

    private val _cargandoDirectorio = MutableStateFlow(false)
    val cargandoDirectorio: StateFlow<Boolean> = _cargandoDirectorio.asStateFlow()

    private val _errorDirectorio = MutableStateFlow<String?>(null)
    val errorDirectorio: StateFlow<String?> = _errorDirectorio.asStateFlow()

    fun limpiarMensajesAuth() {
        _errorAuth.value = null
        _mensajeAuth.value = null
    }

    fun actualizarImagenGaleria(uri: Uri?) {
        if (uri != null) {
            _imagenPerfilUri.value = uri
        }
    }

    fun actualizarImagenCamara(uri: Uri?) {
        if (uri != null) {
            _imagenPerfilUri.value = uri
        }
    }

    fun onTipoPerfilChange(valor: String) {
        _estado.update { it.copy(tipoPerfil = valor) }
    }

    fun onRolChange(valor: String) {
        _estado.update { it.copy(rol = RolUsuario.desdeCodigo(valor).name) }
    }

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(nombre = valor, errores = it.errores.copy(nombre = null))
        }
    }

    fun onCorreoChange(valor: String) {
        _estado.update {
            it.copy(correo = valor, errores = it.errores.copy(correo = null))
        }
    }

    fun onClaveChange(valor: String) {
        _estado.update {
            it.copy(clave = valor, errores = it.errores.copy(clave = null))
        }
    }

    fun onTelefonoChange(valor: String) {
        _estado.update {
            it.copy(telefono = valor, errores = it.errores.copy(telefono = null))
        }
    }

    fun onDireccionChange(valor: String) {
        _estado.update {
            it.copy(direccion = valor, errores = it.errores.copy(direccion = null))
        }
    }

    fun onRutEmpresaChange(valor: String) {
        _estado.update {
            it.copy(rutEmpresa = valor, errores = it.errores.copy(rutEmpresa = null))
        }
    }

    fun onTipoNegocioChange(valor: String) {
        _estado.update {
            it.copy(tipoNegocio = valor, errores = it.errores.copy(tipoNegocio = null))
        }
    }

    fun onTamanoNegocioChange(valor: String) {
        _estado.update { it.copy(tamanoNegocio = valor) }
    }

    fun onTogglePreferencia(especialidad: String) {
        _estado.update { estadoActual ->
            val nuevasPreferencias = if (estadoActual.preferenciasContenido.contains(especialidad)) {
                estadoActual.preferenciasContenido - especialidad
            } else {
                estadoActual.preferenciasContenido + especialidad
            }
            estadoActual.copy(
                preferenciasContenido = nuevasPreferencias,
                errores = estadoActual.errores.copy(preferencias = null)
            )
        }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update {
            it.copy(aceptaTerminos = valor, errores = it.errores.copy(terminos = null))
        }
    }

    fun iniciarSesion(correo: String, clave: String, onExito: () -> Unit = {}) {
        limpiarMensajesAuth()
        if (!ValidadorUtils.esCorreoValido(correo)) {
            _errorAuth.value = "Ingrese un correo electrónico válido."
            return
        }
        if (clave.length < 6) {
            _errorAuth.value = "La contraseña debe tener al menos 6 caracteres."
            return
        }

        viewModelScope.launch {
            _cargandoAuth.value = true
            try {
                val usuario = usuarioRepository.iniciarSesion(correo, clave)
                cargarSesionDesdeDto(usuario)
                _mensajeAuth.value = "Sesión iniciada como ${usuario.nombre} (${RolUsuario.desdeCodigo(usuario.rol).etiqueta})"
                onExito()
            } catch (e: HttpException) {
                _errorAuth.value = when (e.code()) {
                    401 -> "Correo o contraseña incorrectos."
                    400 -> "Revise el formato de correo y contraseña."
                    else -> "Error del servidor al iniciar sesión (HTTP ${e.code()})."
                }
            } catch (e: SocketTimeoutException) {
                _errorAuth.value = "Tiempo de espera agotado al conectar con Spring Boot."
            } catch (e: IOException) {
                _errorAuth.value = "No se pudo conectar con el servidor Spring Boot (verifique puerto 8080)."
            } catch (e: Exception) {
                _errorAuth.value = "Error inesperado al iniciar sesión: ${e.localizedMessage ?: "desconocido"}"
            } finally {
                _cargandoAuth.value = false
            }
        }
    }

    fun recuperarClave(
        correo: String,
        rutEmpresa: String,
        nuevaClave: String,
        onExito: () -> Unit = {}
    ) {
        limpiarMensajesAuth()
        if (!ValidadorUtils.esCorreoValido(correo)) {
            _errorAuth.value = "Ingrese un correo registrado válido."
            return
        }
        if (!ValidadorUtils.esRutValido(rutEmpresa)) {
            _errorAuth.value = "Ingrese un RUT chileno válido (ej: 76.123.456-0)."
            return
        }
        if (nuevaClave.length < 6) {
            _errorAuth.value = "La nueva contraseña debe tener al menos 6 caracteres."
            return
        }

        viewModelScope.launch {
            _cargandoAuth.value = true
            try {
                val respuesta = usuarioRepository.recuperarClave(correo, rutEmpresa, nuevaClave)
                _mensajeAuth.value = respuesta.mensaje.ifBlank {
                    "Contraseña actualizada exitosamente. Ya puede iniciar sesión."
                }
                onExito()
            } catch (e: HttpException) {
                _errorAuth.value = when (e.code()) {
                    404 -> "No existe una cuenta registrada con ese correo."
                    400 -> "El RUT ingresado no coincide con el correo registrado."
                    else -> "Error del servidor al recuperar clave (HTTP ${e.code()})."
                }
            } catch (e: SocketTimeoutException) {
                _errorAuth.value = "Tiempo de espera agotado al conectar con el servidor."
            } catch (e: IOException) {
                _errorAuth.value = "Sin conexión con el servidor Spring Boot."
            } catch (e: Exception) {
                _errorAuth.value = "Error inesperado: ${e.localizedMessage ?: "desconocido"}"
            } finally {
                _cargandoAuth.value = false
            }
        }
    }

    fun cerrarSesion() {
        _estado.value = UsuarioUiState()
        _imagenPerfilUri.value = null
        _directorioUsuarios.value = emptyList()
        limpiarMensajesAuth()
    }

    fun cargarDirectorioUsuarios() {
        viewModelScope.launch {
            _cargandoDirectorio.value = true
            _errorDirectorio.value = null
            try {
                _directorioUsuarios.value = usuarioRepository.obtenerUsuarios()
            } catch (e: HttpException) {
                _errorDirectorio.value = "Error HTTP ${e.code()} al consultar el directorio."
            } catch (e: SocketTimeoutException) {
                _errorDirectorio.value = "Tiempo de espera agotado al cargar clientes."
            } catch (e: IOException) {
                _errorDirectorio.value = "Sin conexión con Spring Boot para cargar el directorio."
            } catch (e: Exception) {
                _errorDirectorio.value = "Error al cargar directorio: ${e.localizedMessage ?: "desconocido"}"
            } finally {
                _cargandoDirectorio.value = false
            }
        }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val esEdicion = estadoActual.idUsuario != null

        val claveInvalida = if (esEdicion) {
            estadoActual.clave.isNotBlank() && estadoActual.clave.length < 6
        } else {
            estadoActual.clave.length < 6
        }

        val errores = UsuarioErrores(
            nombre = if (estadoActual.nombre.isBlank()) {
                "El nombre completo es obligatorio"
            } else null,
            correo = if (!ValidadorUtils.esCorreoValido(estadoActual.correo)) {
                "Correo inválido (debe incluir @ y dominio)"
            } else null,
            clave = if (claveInvalida) {
                "La contraseña debe tener al menos 6 caracteres"
            } else null,
            telefono = if (!ValidadorUtils.esTelefonoValido(estadoActual.telefono)) {
                "Ingrese un teléfono válido (8 a 11 dígitos)"
            } else null,
            direccion = if (estadoActual.direccion.isBlank()) {
                "La dirección comercial es obligatoria"
            } else null,
            rutEmpresa = if (!ValidadorUtils.esRutValido(estadoActual.rutEmpresa)) {
                "RUT inválido (ejemplo válido: 76.123.456-0)"
            } else null,
            tipoNegocio = if (estadoActual.tipoNegocio.isBlank()) {
                "Seleccione un rubro gastronómico"
            } else null,
            preferencias = if (estadoActual.preferenciasContenido.isEmpty()) {
                "Seleccione al menos 1 área de interés técnico"
            } else null,
            terminos = if (!estadoActual.aceptaTerminos) {
                "Debe aceptar los términos para continuar"
            } else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.telefono,
            errores.direccion,
            errores.rutEmpresa,
            errores.tipoNegocio,
            errores.preferencias,
            errores.terminos
        ).isNotEmpty()

        _estado.update {
            it.copy(
                errores = errores,
                registroCompletado = !hayErrores,
                sesionActiva = if (!hayErrores) true else it.sesionActiva
            )
        }

        if (!hayErrores) {
            sincronizarUsuarioConBackend()
        }

        return !hayErrores
    }

    private fun cargarSesionDesdeDto(dto: UsuarioBackendDto) {
        val preferencias = dto.preferenciasContenido
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        _estado.value = UsuarioUiState(
            idUsuario = dto.id,
            tipoPerfil = dto.tipoPerfil,
            rol = RolUsuario.desdeCodigo(dto.rol).name,
            nombre = dto.nombre,
            correo = dto.correo,
            clave = "",
            telefono = dto.telefono,
            direccion = dto.direccion,
            rutEmpresa = dto.rutEmpresa,
            tipoNegocio = dto.tipoNegocio,
            tamanoNegocio = dto.tamanoNegocio,
            preferenciasContenido = preferencias,
            aceptaTerminos = dto.aceptaTerminos,
            registroCompletado = true,
            sesionActiva = true,
            mensajeBackend = "Sesión sincronizada con MySQL (ID #${dto.id})"
        )
    }

    private fun sincronizarUsuarioConBackend() {
        val actual = _estado.value
        viewModelScope.launch {
            try {
                val dto = UsuarioBackendDto(
                    id = actual.idUsuario,
                    tipoPerfil = actual.tipoPerfil,
                    nombre = actual.nombre.trim(),
                    correo = actual.correo.trim(),
                    telefono = actual.telefono.trim(),
                    direccion = actual.direccion.trim(),
                    rutEmpresa = actual.rutEmpresa.trim(),
                    tipoNegocio = actual.tipoNegocio,
                    tamanoNegocio = actual.tamanoNegocio,
                    preferenciasContenido = actual.preferenciasContenido.joinToString(", "),
                    aceptaTerminos = actual.aceptaTerminos,
                    rol = actual.rol,
                    clave = actual.clave.takeIf { it.length >= 6 }
                )

                val guardado = if (actual.idUsuario != null) {
                    usuarioRepository.actualizarUsuario(actual.idUsuario, dto)
                } else {
                    usuarioRepository.registrarUsuario(dto)
                }

                val accion = if (actual.idUsuario != null) "Perfil actualizado" else "Ficha guardada"
                _estado.update {
                    it.copy(
                        idUsuario = guardado.id ?: it.idUsuario,
                        rol = RolUsuario.desdeCodigo(guardado.rol).name,
                        sesionActiva = true,
                        mensajeBackend = "$accion en MySQL (ID #${guardado.id})"
                    )
                }
            } catch (e: HttpException) {
                val detalle = when (e.code()) {
                    409 -> "Ese correo ya está registrado en el servidor."
                    400 -> "Datos rechazados por validación del servidor."
                    else -> "Error HTTP ${e.code()} al sincronizar usuario."
                }
                _estado.update { it.copy(mensajeBackend = detalle) }
            } catch (e: SocketTimeoutException) {
                _estado.update {
                    it.copy(mensajeBackend = "Guardado local: tiempo de espera agotado con Spring Boot.")
                }
            } catch (e: IOException) {
                _estado.update {
                    it.copy(mensajeBackend = "Guardado en sesión local (backend sin conexión).")
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(mensajeBackend = "Guardado en sesión local (${e.localizedMessage ?: "error"}).")
                }
            }
        }
    }
}