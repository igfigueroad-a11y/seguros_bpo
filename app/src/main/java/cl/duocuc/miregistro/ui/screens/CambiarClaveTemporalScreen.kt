package cl.duocuc.miregistro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun CambiarClaveTemporalScreen(
    onClaveActualizada: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { AuthRepository() }
    val token = remember {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }

    var claveTemporal by remember { mutableStateOf("") }
    var nuevaClave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var visActual by remember { mutableStateOf(false) }
    var visNueva by remember { mutableStateOf(false) }
    var visConfirmar by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Actualiza tu contraseña temporal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Por seguridad, debes definir una contraseña definitiva antes de ingresar a tu panel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    CampoContrasena(
                        valor = claveTemporal,
                        onValorCambia = {
                            claveTemporal = it
                            error = null
                        },
                        etiqueta = "Contraseña temporal actual",
                        visible = visActual,
                        onAlternarVisible = { visActual = !visActual }
                    )

                    CampoContrasena(
                        valor = nuevaClave,
                        onValorCambia = {
                            nuevaClave = it
                            error = null
                        },
                        etiqueta = "Nueva contraseña",
                        visible = visNueva,
                        onAlternarVisible = { visNueva = !visNueva }
                    )

                    CampoContrasena(
                        valor = confirmarClave,
                        onValorCambia = {
                            confirmarClave = it
                            error = null
                        },
                        etiqueta = "Confirmar nueva contraseña",
                        visible = visConfirmar,
                        onAlternarVisible = { visConfirmar = !visConfirmar }
                    )

                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    BotonPrincipal(
                        texto = "Guardar contraseña",
                        habilitado = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (claveTemporal.isBlank() || nuevaClave.isBlank() || confirmarClave.isBlank()) {
                                error = "Completa todos los campos"
                                return@BotonPrincipal
                            }
                            if (nuevaClave != confirmarClave) {
                                error = "Las contraseñas nuevas no coinciden"
                                return@BotonPrincipal
                            }
                            cargando = true
                            scope.launch {
                                runCatching {
                                    repo.cambiarContrasena(token, claveTemporal, nuevaClave)
                                }.onSuccess {
                                    cargando = false
                                    SesionUsuario.usuarioActual = SesionUsuario.usuarioActual?.copy(claveTemporal = false)
                                    Toast.makeText(context, "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show()
                                    onClaveActualizada()
                                }.onFailure { err ->
                                    cargando = false
                                    error = err.message ?: "No se pudo actualizar la contraseña"
                                }
                            }
                        }
                    )

                    if (cargando) {
                        CircularProgressIndicator(modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}
