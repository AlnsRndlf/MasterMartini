package cl.duoc.mastermartini.model

data class UsuarioUiState(
    val idUsuario: Int? = null,
    val tipoPerfil: String = "Cliente",
    val rol: String = RolUsuario.CLIENTE.name,
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val rutEmpresa: String = "",
    val tipoNegocio: String = "Pastelería",
    val tamanoNegocio: String = "Pyme (2 a 10 personas)",
    val preferenciasContenido: List<String> = emptyList(),
    val aceptaTerminos: Boolean = false,
    val registroCompletado: Boolean = false,
    val sesionActiva: Boolean = false,
    val mensajeBackend: String? = null,
    val errores: UsuarioErrores = UsuarioErrores()
) {
    val rolEnum: RolUsuario
        get() = RolUsuario.desdeCodigo(rol)
}