package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.R
import cl.duoc.mastermartini.model.RolUsuario
import cl.duoc.mastermartini.ui.theme.MasterMartiniTheme

@Composable
fun HomeScreenCompacta(
    rolUsuario: RolUsuario = RolUsuario.CLIENTE,
    nombreUsuario: String = "",
    onIrACatalogo: () -> Unit = {},
    onIrARegistro: () -> Unit = {},
    onIrASubirContenido: () -> Unit = {},
    onIrADirectorio: () -> Unit = {},
    onIrAComunidad: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo Master Martini",
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 125.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = if (nombreUsuario.isNotBlank()) "¡Bienvenido, $nombreUsuario!"
            else "¡Bienvenido, Emprendedor Gastronómico!",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        AssistChip(
            onClick = {},
            label = { Text("Perfil activo: ${rolUsuario.etiqueta}") }
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Áreas Técnicas",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Accesos de tu Rol",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = rolUsuario.descripcion,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Button(
            onClick = onIrACatalogo,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = "Catálogo")
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Explorar Recetas y Cursos", style = MaterialTheme.typography.labelLarge)
        }

        if (rolUsuario.puedeCrearContenido) {
            Button(
                onClick = onIrASubirContenido,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Restaurant, contentDescription = "Nuevo Contenido")
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Publicar Receta / Curso", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (rolUsuario.puedeVerDirectorioClientes) {
            Button(
                onClick = onIrADirectorio,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Groups, contentDescription = "Directorio")
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Directorio de Clientes", style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedButton(
            onClick = onIrAComunidad,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
        ) {
            Icon(Icons.Default.Public, contentDescription = "Comunidad")
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Comunidad Gastronómica (API)", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onIrARegistro,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = "Mi Ficha")
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Mi Ficha Comercial y Preferencias", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(name = "Compact", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
fun PreviewCompact() {
    MasterMartiniTheme {
        HomeScreenCompacta()
    }
}