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
import androidx.compose.ui.text.style.TextAlign
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import kotlinx.coroutines.launch

private fun esContrasenaValida(password: String): Boolean {
    val longitudValida = password.length >= 8
    val tieneMayuscula = password.any { it.isUpperCase() }
    val tieneNumero = password.any { it.isDigit() }
    val tieneEspecial = password.any { !it.isLetterOrDigit() }
    return longitudValida && tieneMayuscula && tieneNumero && tieneEspecial
}

@Composable
fun NuevaContrasenaScreen(
    resetToken: String,
    onContrasenaActualizada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    var nuevaContrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa()

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla),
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
                    text = "Identidad validada",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ingresa tu nueva contraseña para completar la recuperación de acceso",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                CampoContrasena(
                    valor = nuevaContrasena,
                    onValorCambia = {
                        nuevaContrasena = it
                        mensajeError = null
                    },
                    etiqueta = "Nueva contraseña",
                    visible = contrasenaVisible,
                    onAlternarVisible = { contrasenaVisible = !contrasenaVisible }
                )

                CampoContrasena(
                    valor = confirmarContrasena,
                    onValorCambia = {
                        confirmarContrasena = it
                        mensajeError = null
                    },
                    etiqueta = "Confirmar contraseña",
                    visible = confirmarVisible,
                    onAlternarVisible = { confirmarVisible = !confirmarVisible }
                )

                mensajeError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }

                BotonPrincipal(
                    texto = "Actualizar contraseña",
                    habilitado = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (nuevaContrasena.isBlank() || confirmarContrasena.isBlank()) {
                            mensajeError = "Ambos campos son obligatorios"
                        } else if (nuevaContrasena != confirmarContrasena) {
                            mensajeError = "Las contraseñas no coinciden"
                        } else if (!esContrasenaValida(nuevaContrasena)) {
                            mensajeError = "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial"
                        } else {
                            cargando = true
                            mensajeError = null
                            scope.launch {
                                runCatching {
                                    authRepository.nuevaContrasena(resetToken, nuevaContrasena)
                                }.onSuccess { msg ->
                                    cargando = false
                                    Toast.makeText(
                                        context,
                                        msg.ifBlank { "Contraseña actualizada con éxito" },
                                        Toast.LENGTH_LONG
                                    ).show()
                                    onContrasenaActualizada()
                                }.onFailure { err ->
                                    cargando = false
                                    mensajeError = err.message ?: "Error al actualizar la contraseña"
                                }
                            }
                        }
                    }
                )

                if (cargando) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
