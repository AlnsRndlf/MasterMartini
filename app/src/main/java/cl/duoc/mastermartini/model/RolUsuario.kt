package cl.duoc.mastermartini.model

enum class RolUsuario(
    val etiqueta: String,
    val descripcion: String,
    val puedeCrearContenido: Boolean,
    val puedeEditarContenido: Boolean,
    val puedeEliminarContenido: Boolean,
    val puedeVerDirectorioClientes: Boolean
) {
    CLIENTE(
        etiqueta = "Cliente / Prospecto",
        descripcion = "Consulta catálogo técnico, guarda recetario, participa en comunidad y edita su ficha comercial.",
        puedeCrearContenido = false,
        puedeEditarContenido = false,
        puedeEliminarContenido = false,
        puedeVerDirectorioClientes = false
    ),
    CHEF(
        etiqueta = "Chef Técnico",
        descripcion = "Publica y edita recetas, cursos y videos técnicos con insumos Master Martini.",
        puedeCrearContenido = true,
        puedeEditarContenido = true,
        puedeEliminarContenido = false,
        puedeVerDirectorioClientes = false
    ),
    MARKETING(
        etiqueta = "Equipo de Marketing",
        descripcion = "Control total (CRUD) sobre contenidos técnicos y acceso al directorio segmentado de clientes.",
        puedeCrearContenido = true,
        puedeEditarContenido = true,
        puedeEliminarContenido = true,
        puedeVerDirectorioClientes = true
    ),
    VENTAS(
        etiqueta = "Equipo de Ventas",
        descripcion = "Consulta catálogo técnico y accede al directorio segmentado para difusión e invitaciones.",
        puedeCrearContenido = false,
        puedeEditarContenido = false,
        puedeEliminarContenido = false,
        puedeVerDirectorioClientes = true
    );

    companion object {
        fun desdeCodigo(codigo: String?): RolUsuario {
            return entries.firstOrNull {
                it.name.equals(codigo?.trim(), ignoreCase = true)
            } ?: CLIENTE
        }
    }
}