package cl.duoc.mastermartini.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.mastermartini.ui.screens.ContenidoDetalleScreen
import cl.duoc.mastermartini.ui.screens.ContenidoFormularioScreen
import cl.duoc.mastermartini.ui.screens.ContenidoListaScreen
import cl.duoc.mastermartini.ui.screens.DirectorioClientesScreen
import cl.duoc.mastermartini.ui.screens.HomeScreen
import cl.duoc.mastermartini.ui.screens.LoginScreen
import cl.duoc.mastermartini.ui.screens.PerfilScreen
import cl.duoc.mastermartini.ui.screens.PostScreen
import cl.duoc.mastermartini.ui.screens.RecuperarClaveScreen
import cl.duoc.mastermartini.ui.screens.RegistroScreen
import cl.duoc.mastermartini.ui.screens.ResumenRegistroScreen
import cl.duoc.mastermartini.ui.screens.SettingsScreen
import cl.duoc.mastermartini.viewmodel.ContenidoViewModel
import cl.duoc.mastermartini.viewmodel.EstadoViewModel
import cl.duoc.mastermartini.viewmodel.MainViewModel
import cl.duoc.mastermartini.viewmodel.PostViewModel
import cl.duoc.mastermartini.viewmodel.UsuarioViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppNavigation(
    estadoViewModel: EstadoViewModel,
    mainViewModel: MainViewModel = viewModel(),
    usuarioViewModel: UsuarioViewModel = viewModel(),
    contenidoViewModel: ContenidoViewModel = viewModel(
        factory = ContenidoViewModel.provideFactory(LocalContext.current)
    ),
    postViewModel: PostViewModel = viewModel()
) {
    val navController = rememberNavController()
    val estadoUsuario by usuarioViewModel.estado.collectAsState()
    val rolActivo = estadoUsuario.rolEnum

    LaunchedEffect(key1 = Unit) {
        mainViewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    val destinoRuta = when (val target = event.route) {
                        is Screen.Detail -> target.buildRoute()
                        is Screen.EditarContenido -> target.buildRoute()
                        else -> target.route
                    }
                    navController.navigate(route = destinoRuta) {
                        event.popUpToRoute?.let { popRoute ->
                            popUpTo(route = popRoute.route) {
                                inclusive = event.inclusive
                            }
                        }
                        launchSingleTop = event.singleTop
                        restoreState = event.popUpToRoute == null
                    }
                }
                is NavigationEvent.PopBackStack -> navController.popBackStack()
                is NavigationEvent.NavigateUp -> navController.navigateUp()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        enterTransition = { fadeIn(animationSpec = tween(350)) },
        exitTransition = { fadeOut(animationSpec = tween(350)) }
    ) {
        composable(route = Screen.Login.route) {
            LoginScreen(
                mainViewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel
            )
        }

        composable(route = Screen.RecuperarClave.route) {
            RecuperarClaveScreen(
                mainViewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel
            )
        }

        composable(route = Screen.Home.route) {
            HomeScreen(
                viewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel,
                contenidoViewModel = contenidoViewModel
            )
        }

        composable(route = Screen.DirectorioClientes.route) {
            DirectorioClientesScreen(
                mainViewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel
            )
        }

        composable(route = Screen.Profile.route) {
            PerfilScreen(
                viewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel
            )
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen(
                viewModel = mainViewModel,
                estadoViewModel = estadoViewModel,
                rolUsuario = rolActivo
            )
        }

        composable(route = Screen.Registro.route) {
            RegistroScreen(
                mainViewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel
            )
        }

        composable(route = Screen.ResumenRegistro.route) {
            ResumenRegistroScreen(
                mainViewModel = mainViewModel,
                usuarioViewModel = usuarioViewModel
            )
        }

        composable(route = Screen.Catalogo.route) {
            ContenidoListaScreen(
                mainViewModel = mainViewModel,
                contenidoViewModel = contenidoViewModel,
                rolUsuario = rolActivo
            )
        }

        composable(route = Screen.FormularioContenido.route) {
            ContenidoFormularioScreen(
                mainViewModel = mainViewModel,
                contenidoViewModel = contenidoViewModel,
                contenidoIdEdicion = null,
                rolUsuario = rolActivo
            )
        }

        composable(
            route = "detail_page/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("itemId")?.toIntOrNull() ?: 0
            ContenidoDetalleScreen(
                contenidoId = id,
                mainViewModel = mainViewModel,
                contenidoViewModel = contenidoViewModel,
                rolUsuario = rolActivo
            )
        }

        composable(
            route = "editar_contenido_page/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("itemId")?.toIntOrNull()
            ContenidoFormularioScreen(
                mainViewModel = mainViewModel,
                contenidoViewModel = contenidoViewModel,
                contenidoIdEdicion = id,
                rolUsuario = rolActivo
            )
        }

        composable(route = Screen.ComunidadApi.route) {
            PostScreen(
                viewModel = postViewModel,
                onBackClick = { mainViewModel.navigateBack() },
                onNavigate = { destino -> mainViewModel.navigateTo(destino) },
                rolUsuario = rolActivo
            )
        }
    }
}