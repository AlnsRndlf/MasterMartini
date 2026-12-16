package cl.duoc.mastermartini

import android.net.Uri
import cl.duoc.mastermartini.data.remote.MasterMartiniApiService
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import cl.duoc.mastermartini.model.LoginRequestDto
import cl.duoc.mastermartini.model.MensajeApiResponse
import cl.duoc.mastermartini.model.RecuperarClaveRequestDto
import cl.duoc.mastermartini.model.RolUsuario
import cl.duoc.mastermartini.model.UsuarioBackendDto
import cl.duoc.mastermartini.viewmodel.UsuarioViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest : StringSpec({

    val testDispatcher = StandardTestDispatcher()

    val dtoDemo = UsuarioBackendDto(
        id = 10,
        tipoPerfil = "Cliente",
        nombre = "Rosa Morales",
        correo = "cliente@mastermartini.cl",
        telefono = "+56987654321",
        direccion = "Av. Irarrázaval 2450",
        rutEmpresa = "76.123.456-0",
        tipoNegocio = "Pastelería",
        tamanoNegocio = "Pyme (2 a 10 personas)",
        preferenciasContenido = "Chocolatería, Bollería",
        aceptaTerminos = true,
        rol = "MARKETING"
    )

    beforeEach {
        Dispatchers.setMain(testDispatcher)
    }

    afterEach {
        Dispatchers.resetMain()
    }

    "RolUsuario debe definir privilegios diferenciados para los 4 roles del caso" {
        RolUsuario.CLIENTE.puedeCrearContenido.shouldBeFalse()
        RolUsuario.CLIENTE.puedeVerDirectorioClientes.shouldBeFalse()

        RolUsuario.CHEF.puedeCrearContenido.shouldBeTrue()
        RolUsuario.CHEF.puedeEditarContenido.shouldBeTrue()
        RolUsuario.CHEF.puedeEliminarContenido.shouldBeFalse()
        RolUsuario.CHEF.puedeVerDirectorioClientes.shouldBeFalse()

        RolUsuario.MARKETING.puedeCrearContenido.shouldBeTrue()
        RolUsuario.MARKETING.puedeEliminarContenido.shouldBeTrue()
        RolUsuario.MARKETING.puedeVerDirectorioClientes.shouldBeTrue()

        RolUsuario.VENTAS.puedeCrearContenido.shouldBeFalse()
        RolUsuario.VENTAS.puedeVerDirectorioClientes.shouldBeTrue()

        RolUsuario.desdeCodigo("chef") shouldBe RolUsuario.CHEF
        RolUsuario.desdeCodigo("desconocido") shouldBe RolUsuario.CLIENTE
    }

    "validarFormulario() debe retornar false y poblar errores cuando los datos son inválidos" {
        val mockRepo = mockk<UsuarioRepository>()
        val vm = UsuarioViewModel(mockRepo)

        vm.validarFormulario().shouldBeFalse()
        val errores = vm.estado.value.errores
        errores.nombre.shouldNotBeNull()
        errores.correo.shouldNotBeNull()
        errores.clave.shouldNotBeNull()
        errores.telefono.shouldNotBeNull()
        errores.direccion.shouldNotBeNull()
        errores.rutEmpresa.shouldNotBeNull()
        errores.preferencias.shouldNotBeNull()
        errores.terminos.shouldNotBeNull()
    }

    "validarFormulario() nuevo debe ejecutar POST y al editar perfil existente debe ejecutar PUT" {
        val mockRepo = mockk<UsuarioRepository>()
        coEvery { mockRepo.registrarUsuario(any()) } returns dtoDemo
        coEvery { mockRepo.actualizarUsuario(10, any()) } returns dtoDemo.copy(nombre = "Rosa Editada")

        runTest(testDispatcher) {
            val vm = UsuarioViewModel(mockRepo)
            vm.onTipoPerfilChange("Prospecto")
            vm.onRolChange("MARKETING")
            vm.onNombreChange("Rosa Morales")
            vm.onCorreoChange("cliente@mastermartini.cl")
            vm.onClaveChange("123456")
            vm.onTelefonoChange("+56987654321")
            vm.onDireccionChange("Av. Irarrázaval 2450")
            vm.onRutEmpresaChange("76.123.456-0")
            vm.onTipoNegocioChange("Pastelería")
            vm.onTamanoNegocioChange("Pyme (2 a 10 personas)")
            vm.onTogglePreferencia("Chocolatería")
            vm.onAceptarTerminosChange(true)

            // 1. Registro nuevo -> POST
            vm.validarFormulario().shouldBeTrue()
            advanceUntilIdle()
            vm.estado.value.idUsuario shouldBe 10
            vm.estado.value.mensajeBackend!! shouldContain "Ficha guardada"
            coVerify(exactly = 1) { mockRepo.registrarUsuario(any()) }

            // 2. Edición de perfil existente (clave opcional en blanco) -> PUT
            vm.onClaveChange("")
            vm.onNombreChange("Rosa Editada")
            vm.validarFormulario().shouldBeTrue()
            advanceUntilIdle()
            vm.estado.value.mensajeBackend!! shouldContain "Perfil actualizado"
            coVerify(exactly = 1) { mockRepo.actualizarUsuario(10, any()) }
        }
    }

    "iniciarSesion() debe cargar sesión y manejar errores de validación, HTTP 401 e IOException" {
        val mockRepo = mockk<UsuarioRepository>()
        coEvery { mockRepo.iniciarSesion("cliente@mastermartini.cl", "123456") } returns dtoDemo

        runTest(testDispatcher) {
            val vm = UsuarioViewModel(mockRepo)

            // Validación previa
            vm.iniciarSesion("correo_malo", "123")
            vm.errorAuth.value!! shouldContain "correo electrónico válido"

            // Login exitoso
            var navego = false
            vm.iniciarSesion("cliente@mastermartini.cl", "123456") { navego = true }
            advanceUntilIdle()
            navego.shouldBeTrue()
            vm.estado.value.sesionActiva.shouldBeTrue()
            vm.estado.value.rolEnum shouldBe RolUsuario.MARKETING

            // Error HTTP 401
            val http401 = mockk<HttpException>()
            every { http401.code() } returns 401
            coEvery { mockRepo.iniciarSesion(any(), any()) } throws http401
            vm.iniciarSesion("cliente@mastermartini.cl", "erronea")
            advanceUntilIdle()
            vm.errorAuth.value!! shouldContain "incorrectos"

            // Error sin conexión
            coEvery { mockRepo.iniciarSesion(any(), any()) } throws IOException("Sin red")
            vm.iniciarSesion("cliente@mastermartini.cl", "123456")
            advanceUntilIdle()
            vm.errorAuth.value!! shouldContain "No se pudo conectar"

            // Cierre de sesión
            vm.cerrarSesion()
            vm.estado.value.sesionActiva.shouldBeFalse()
            vm.estado.value.idUsuario.shouldBeNull()
        }
    }

    "recuperarClave() y cargarDirectorioUsuarios() deben gestionar respuestas y errores" {
        val mockRepo = mockk<UsuarioRepository>()
        coEvery {
            mockRepo.recuperarClave("cliente@mastermartini.cl", "76.123.456-0", "nueva123")
        } returns MensajeApiResponse("Contraseña actualizada exitosamente.")
        coEvery { mockRepo.obtenerUsuarios() } returns listOf(dtoDemo)

        runTest(testDispatcher) {
            val vm = UsuarioViewModel(mockRepo)

            // RUT inválido
            vm.recuperarClave("cliente@mastermartini.cl", "11.111.111-9", "nueva123")
            vm.errorAuth.value!! shouldContain "RUT chileno válido"

            // Recuperación exitosa
            vm.recuperarClave("cliente@mastermartini.cl", "76.123.456-0", "nueva123")
            advanceUntilIdle()
            vm.mensajeAuth.value!! shouldContain "actualizada exitosamente"

            // Directorio de clientes
            vm.cargarDirectorioUsuarios()
            advanceUntilIdle()
            vm.directorioUsuarios.value shouldHaveSize 1
            vm.errorDirectorio.value.shouldBeNull()

            // Fallo de red en directorio
            coEvery { mockRepo.obtenerUsuarios() } throws IOException("Offline")
            vm.cargarDirectorioUsuarios()
            advanceUntilIdle()
            vm.errorDirectorio.value!! shouldContain "Sin conexión"
        }
    }

    "onTogglePreferencia y actualización de imagen cámara/galería deben actualizar los StateFlow" {
        val mockRepo = mockk<UsuarioRepository>()
        val vm = UsuarioViewModel(mockRepo)
        val mockUriGaleria = mockk<Uri>()
        val mockUriCamara = mockk<Uri>()

        vm.onTogglePreferencia("Heladería")
        vm.estado.value.preferenciasContenido shouldContain "Heladería"
        vm.onTogglePreferencia("Heladería")
        vm.estado.value.preferenciasContenido.shouldBeEmpty()

        vm.actualizarImagenGaleria(mockUriGaleria)
        vm.imagenPerfilUri.value shouldBe mockUriGaleria

        vm.actualizarImagenCamara(mockUriCamara)
        vm.imagenPerfilUri.value shouldBe mockUriCamara
    }

    "UsuarioRepository debe delegar CRUD, login y recuperación de clave al ApiService" {
        val mockApi = mockk<MasterMartiniApiService>()
        val loginReq = LoginRequestDto("cliente@mastermartini.cl", "123456")
        val recReq = RecuperarClaveRequestDto("cliente@mastermartini.cl", "76.123.456-0", "nueva123")
        val msgResp = MensajeApiResponse("OK")

        coEvery { mockApi.registrarUsuario(dtoDemo) } returns dtoDemo
        coEvery { mockApi.actualizarUsuario(10, dtoDemo) } returns dtoDemo
        coEvery { mockApi.iniciarSesion(loginReq) } returns dtoDemo
        coEvery { mockApi.recuperarClave(recReq) } returns msgResp
        coEvery { mockApi.obtenerUsuarios() } returns listOf(dtoDemo)

        val repo = UsuarioRepository(mockApi)

        runTest {
            repo.registrarUsuario(dtoDemo) shouldBe dtoDemo
            repo.actualizarUsuario(10, dtoDemo) shouldBe dtoDemo
            repo.iniciarSesion("cliente@mastermartini.cl", "123456") shouldBe dtoDemo
            repo.recuperarClave("cliente@mastermartini.cl", "76.123.456-0", "nueva123") shouldBe msgResp
            repo.obtenerUsuarios() shouldBe listOf(dtoDemo)
        }
    }
})