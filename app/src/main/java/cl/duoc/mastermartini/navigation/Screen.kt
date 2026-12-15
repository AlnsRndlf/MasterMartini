package cl.duoc.mastermartini.navigation

sealed class Screen(val route: String, val title: String) {

    // Rutas de autenticación
    data object Login : Screen(route = "login_page", title = "Iniciar Sesión")
    data object RecuperarClave : Screen(route = "recuperar_clave_page", title = "Recuperar Contraseña")

    // Rutas principales sin argumentos
    data object Home : Screen(route = "home_page", title = "Inicio")
    data object Catalogo : Screen(route = "catalogo_page", title = "Catálogo Técnico")
    data object FormularioContenido : Screen(route = "formulario_contenido_page", title = "Subir Receta")
    data object DirectorioClientes : Screen(route = "directorio_clientes_page", title = "Directorio Clientes")
    data object Registro : Screen(route = "registro_page", title = "Registro Cliente")
    data object ResumenRegistro : Screen(route = "resumen_registro_page", title = "Resumen Registro")
    data object Profile : Screen(route = "profile_page", title = "Mi Perfil")
    data object Settings : Screen(route = "settings_page", title = "Accesibilidad")
    data object ComunidadApi : Screen(route = "comunidad_api_page", title = "Comunidad (API)")

    // Ruta con argumentos para ver detalle
    data class Detail(val itemId: String) : Screen(
        route = "detail_page/{itemId}",
        title = "Detalle del Contenido"
    ) {
        fun buildRoute(): String {
            return route.replace(oldValue = "{itemId}", newValue = itemId)
        }
    }

    // Ruta con argumentos para editar un contenido existente en el CRUD
    data class EditarContenido(val itemId: String) : Screen(
        route = "editar_contenido_page/{itemId}",
        title = "Editar Contenido"
    ) {
        fun buildRoute(): String {
            return route.replace(oldValue = "{itemId}", newValue = itemId)
        }
    }
}