package cl.duoc.mastermartini.model

data class LoginRequestDto(
    val correo: String,
    val clave: String
)

data class RecuperarClaveRequestDto(
    val correo: String,
    val rutEmpresa: String,
    val nuevaClave: String
)

data class MensajeApiResponse(
    val mensaje: String = ""
)