package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.theme.Exito
import kotlinx.coroutines.launch

@Composable
fun EditarPerfilScreen(
    idUsuario: Long,
    onVolver: () -> Unit,
    onVerMisSiniestros: () -> Unit,
    onConsultarSiniestro: () -> Unit = {},
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(context) }
    val authRepository = remember { AuthRepository() }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }

    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }

    LaunchedEffect(idUsuario, token) {
        if (token.isNotBlank()) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { cargado ->
                    usuario = cargado
                    sesionPrefs.guardarUsuario(cargado, token)
                }
        }
    }

    var claveActual by remember { mutableStateOf("") }
    var claveNueva by remember { mutableStateOf("") }
    var claveConfirmar by remember { mutableStateOf("") }
    var visibleActual by remember { mutableStateOf(false) }
    var visibleNueva by remember { mutableStateOf(false) }
    var visibleConfirmar by remember { mutableStateOf(false) }

    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }

    ContenedorConMenuLateral(
        idUsuario = idUsuario,
        titulo = "Mi perfil",
        rutaActual = "editar_perfil",
        onIrInicioAsegurado = onVerMisSiniestros,
        onConsultarSiniestro = onConsultarSiniestro,
        onCerrarSesion = onCerrarSesion
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos de la cuenta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = usuario?.rolNombre ?: "ASEGURADO",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Nombre: ${usuario?.nombre ?: "-"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "RUT: ${usuario?.rut ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Correo: ${usuario?.correo ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Cambiar contraseña",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    CampoContrasena(
                        valor = claveActual,
                        onValorCambia = {
                            claveActual = it
                            mensajeError = null
                            mensajeExito = null
                        },
                        etiqueta = "Contraseña actual",
                        visible = visibleActual,
                        onAlternarVisible = { visibleActual = !visibleActual }
                    )

                    CampoContrasena(
                        valor = claveNueva,
                        onValorCambia = {
                            claveNueva = it
                            mensajeError = null
                            mensajeExito = null
                        },
                        etiqueta = "Nueva contraseña",
                        visible = visibleNueva,
                        onAlternarVisible = { visibleNueva = !visibleNueva }
                    )

                    CampoContrasena(
                        valor = claveConfirmar,
                        onValorCambia = {
                            claveConfirmar = it
                            mensajeError = null
                            mensajeExito = null
                        },
                        etiqueta = "Confirmar nueva contraseña",
                        visible = visibleConfirmar,
                        onAlternarVisible = { visibleConfirmar = !visibleConfirmar }
                    )

                    mensajeError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    mensajeExito?.let {
                        Text(
                            text = it,
                            color = Exito,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    BotonPrincipal(
                        texto = "Actualizar contraseña",
                        habilitado = !cargando,
                        onClick = {
                            if (claveActual.isBlank()) {
                                mensajeError = "Ingresa tu contraseña actual"
                                return@BotonPrincipal
                            }

                            if (claveNueva != claveConfirmar) {
                                mensajeError = "Las contraseñas nuevas no coinciden"
                                return@BotonPrincipal
                            }

                            val esValida = claveNueva.length >= 8 &&
                                claveNueva.any { it.isUpperCase() } &&
                                claveNueva.any { it.isDigit() } &&
                                claveNueva.any { !it.isLetterOrDigit() }

                            if (!esValida) {
                                mensajeError = "La nueva contraseña debe tener 8 caracteres, 1 mayúscula, 1 número y 1 símbolo"
                                return@BotonPrincipal
                            }

                            cargando = true
                            scope.launch {
                                runCatching {
                                    authRepository.cambiarContrasena(token, claveActual, claveNueva)
                                }.onSuccess { msg ->
                                    cargando = false
                                    claveActual = ""
                                    claveNueva = ""
                                    claveConfirmar = ""
                                    mensajeError = null
                                    mensajeExito = msg.ifBlank { "Contraseña actualizada correctamente" }
                                }.onFailure { err ->
                                    cargando = false
                                    mensajeError = err.message ?: "No se pudo actualizar la contraseña"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (cargando) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }
        }
    }
}
