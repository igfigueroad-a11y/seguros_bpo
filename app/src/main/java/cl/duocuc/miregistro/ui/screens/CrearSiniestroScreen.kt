package cl.duocuc.miregistro.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Exito
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val TIPOS_SINIESTRO = listOf(
    "Daño vehicular",
    "Robo total",
    "Robo parcial",
    "Daño a propiedad",
    "Responsabilidad civil",
    "Otro"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearSiniestroScreen(
    idUsuario: Long,
    onVolver: () -> Unit,
    onSiniestroCreado: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(context) }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }
    val liquidadorRepository = remember { LiquidadorRepository() }

    val formatoFecha = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    var tipo by remember { mutableStateOf(TIPOS_SINIESTRO.first()) }
    var menuTipoExpandido by remember { mutableStateOf(false) }
    var fechaSiniestro by remember { mutableStateOf(formatoFecha.format(Date())) }
    var patenteOReferencia by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var numeroSiniestroCreado by remember { mutableStateOf<String?>(null) }

    fun abrirSelectorFecha() {
        val cal = Calendar.getInstance()
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                cal.set(year, month, dayOfMonth)
                fechaSiniestro = formatoFecha.format(cal.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Reportar siniestro", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
                ) {
                    Text(
                        text = "Nuevo reporte de siniestro",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tu solicitud quedará en estado Pendiente hasta que un analista revise los antecedentes y asigne un liquidador.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ExposedDropdownMenuBox(
                        expanded = menuTipoExpandido,
                        onExpandedChange = { menuTipoExpandido = !menuTipoExpandido }
                    ) {
                        OutlinedTextField(
                            value = tipo,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de siniestro") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipoExpandido)
                            },
                            shape = RoundedCornerShape(Dimens.radioCampo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = menuTipoExpandido,
                            onDismissRequest = { menuTipoExpandido = false }
                        ) {
                            TIPOS_SINIESTRO.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {
                                        tipo = opcion
                                        menuTipoExpandido = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fechaSiniestro,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha de ocurrencia") },
                        trailingIcon = {
                            IconButton(onClick = { abrirSelectorFecha() }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Seleccionar fecha")
                            }
                        },
                        shape = RoundedCornerShape(Dimens.radioCampo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { abrirSelectorFecha() }
                    )

                    OutlinedTextField(
                        value = patenteOReferencia,
                        onValueChange = { patenteOReferencia = it.uppercase() },
                        label = { Text("Patente o referencia (opcional)") },
                        placeholder = { Text("Ej: ABCD12") },
                        singleLine = true,
                        shape = RoundedCornerShape(Dimens.radioCampo),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = {
                            descripcion = it
                            if (mensajeError != null) mensajeError = null
                        },
                        label = { Text("Descripción de lo ocurrido") },
                        placeholder = { Text("Indica qué sucedió, lugar aproximado y daños visibles...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(Dimens.radioCampo),
                        modifier = Modifier.fillMaxWidth()
                    )

                    mensajeError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            val descLimpia = descripcion.trim()
                            when {
                                token.isBlank() -> {
                                    mensajeError = "No se pudo validar tu sesión. Vuelve a iniciar sesión."
                                }
                                tipo.isBlank() -> {
                                    mensajeError = "Selecciona el tipo de siniestro."
                                }
                                descLimpia.length < 10 -> {
                                    mensajeError = "Ingresa una descripción más detallada (mínimo 10 caracteres)."
                                }
                                else -> {
                                    mensajeError = null
                                    enviando = true
                                    val detalleFinal = if (patenteOReferencia.isNotBlank()) {
                                        "[Ref: ${patenteOReferencia.trim()}] $descLimpia"
                                    } else {
                                        descLimpia
                                    }
                                    scope.launch {
                                        runCatching {
                                            liquidadorRepository.crearSiniestroAsegurado(
                                                token = token,
                                                tipo = tipo,
                                                descripcion = detalleFinal,
                                                fechaSiniestro = fechaSiniestro
                                            )
                                        }.onSuccess { creado ->
                                            enviando = false
                                            numeroSiniestroCreado = creado.numero
                                        }.onFailure { err ->
                                            enviando = false
                                            mensajeError = err.message ?: "No se pudo enviar la solicitud de siniestro."
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !enviando,
                        shape = RoundedCornerShape(Dimens.radioBoton),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.alturaBoton)
                    ) {
                        if (enviando) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Enviando solicitud...")
                        } else {
                            Icon(Icons.Default.ReportProblem, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enviar solicitud de siniestro", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }

    numeroSiniestroCreado?.let { numero ->
        AlertDialog(
            onDismissRequest = {
                numeroSiniestroCreado = null
                onSiniestroCreado(numero)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Exito,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text("Solicitud enviada", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tu reporte quedó en estado Pendiente. Debes esperar a que un analista revise y confirme los datos para asignar un liquidador."
                    )
                    Text(
                        text = "Código de seguimiento: $numero",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        numeroSiniestroCreado = null
                        onSiniestroCreado(numero)
                    }
                ) {
                    Text("Ver seguimiento", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        numeroSiniestroCreado = null
                        onVolver()
                    }
                ) {
                    Text("Volver")
                }
            }
        )
    }
}
