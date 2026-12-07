package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import cl.duocuc.miregistro.data.remote.aSiniestroAsegurado
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.AlertaDocumento
import cl.duocuc.miregistro.model.FiltroSiniestro
import cl.duocuc.miregistro.model.ResumenAsegurado
import cl.duocuc.miregistro.model.SiniestroAsegurado
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.components.HojaAlertasLiquidador
import cl.duocuc.miregistro.ui.components.TarjetaResumen
import cl.duocuc.miregistro.ui.theme.Acento
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Exito

@Composable
fun InicioAseguradoScreen(
    idUsuario: Long,
    onConsultarSiniestro: () -> Unit,
    onAdjuntarDocumento: (String) -> Unit,
    onVerDetalle: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    onCrearSiniestro: () -> Unit = {},
    onEditarPerfil: () -> Unit = {}
) {
    val contexto = LocalContext.current
    val sesionPrefs = remember { SesionPreferencias(contexto) }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }
    val liquidadorRepository = remember { LiquidadorRepository() }
    val authRepository = remember { AuthRepository() }

    var recarga by remember { mutableIntStateOf(0) }
    var cargando by remember { mutableStateOf(true) }
    var filtro by remember { mutableStateOf(FiltroSiniestro.TODOS) }
    var mostrarAlertas by remember { mutableStateOf(false) }

    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }
    var todosSiniestros by remember { mutableStateOf<List<SiniestroAsegurado>>(emptyList()) }
    var alertas by remember { mutableStateOf<List<AlertaDocumento>>(emptyList()) }

    LaunchedEffect(idUsuario, token, recarga) {
        if (token.isBlank()) {
            cargando = false
            return@LaunchedEffect
        }
        cargando = true
        if (usuario == null) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { usuario = it }
        }
        runCatching { liquidadorRepository.listarSiniestrosAsegurado(token) }
            .onSuccess { lista ->
                todosSiniestros = lista.map { it.aSiniestroAsegurado() }

                val alertasEncontradas = mutableListOf<AlertaDocumento>()
                lista.filter {
                    !it.estado.equals("Cerrado", ignoreCase = true) &&
                    !it.estado.equals("Rechazado", ignoreCase = true)
                }.forEach { s ->
                    runCatching { liquidadorRepository.detalleSiniestroAsegurado(token, s.numero) }
                        .onSuccess { det ->
                            det.documentos.filter { !it.recibido }.forEach { doc ->
                                alertasEncontradas.add(AlertaDocumento(det.numero, doc.nombre))
                            }
                        }
                }
                alertas = alertasEncontradas
            }
        cargando = false
    }

    val resumen = remember(todosSiniestros) {
        val cerrados = todosSiniestros.count {
            it.estado.equals("Cerrado", ignoreCase = true) ||
            it.estado.equals("Rechazado", ignoreCase = true)
        }
        ResumenAsegurado(
            total = todosSiniestros.size,
            enProceso = todosSiniestros.size - cerrados,
            completados = cerrados
        )
    }

    val lista = remember(todosSiniestros, filtro) {
        when (filtro) {
            FiltroSiniestro.TODOS -> todosSiniestros
            FiltroSiniestro.EN_PROCESO -> todosSiniestros.filter {
                !it.estado.equals("Cerrado", ignoreCase = true) &&
                !it.estado.equals("Rechazado", ignoreCase = true)
            }
            FiltroSiniestro.COMPLETADOS -> todosSiniestros.filter {
                it.estado.equals("Cerrado", ignoreCase = true) ||
                it.estado.equals("Rechazado", ignoreCase = true)
            }
        }
    }

    val nombre = usuario?.nombre ?: "Usuario"
    val primerNombre = nombre.trim().split(" ").firstOrNull() ?: nombre

    val cerrarSesionLimpio = {
        mostrarAlertas = false
        onCerrarSesion()
    }

    ContenedorConMenuLateral(
        idUsuario = idUsuario,
        titulo = "Mi panel",
        rutaActual = "inicio",
        onCrearSiniestro = onCrearSiniestro,
        onConsultarSiniestro = onConsultarSiniestro,
        onEditarPerfil = onEditarPerfil,
        onCerrarSesion = cerrarSesionLimpio,
        modifier = modifier,
        accionesExtra = {
            IconButton(onClick = { mostrarAlertas = true }) {
                BadgedBox(
                    badge = { if (alertas.isNotEmpty()) Badge { Text(alertas.size.toString()) } }
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Alertas")
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.espacioPantalla, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonPrincipal(
                    texto = "Reportar nuevo siniestro",
                    onClick = onCrearSiniestro,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onConsultarSiniestro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Consultar estado de un siniestro")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            Spacer(modifier = Modifier.height(Dimens.espacioChico))
            Text("Hola, $primerNombre", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Este es el resumen de tus siniestros", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (alertas.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (alertas.size == 1) "Tienes 1 documento pendiente" else "Tienes ${alertas.size} documentos pendientes",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { mostrarAlertas = true }) { Text("Ver") }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaResumen(
                    numero = resumen.total,
                    etiqueta = "Total",
                    color = MaterialTheme.colorScheme.onSurface,
                    seleccionada = filtro == FiltroSiniestro.TODOS,
                    onClick = { filtro = FiltroSiniestro.TODOS },
                    modifier = Modifier.weight(1f)
                )
                TarjetaResumen(
                    numero = resumen.enProceso,
                    etiqueta = "En proceso",
                    color = Acento,
                    seleccionada = filtro == FiltroSiniestro.EN_PROCESO,
                    onClick = { filtro = FiltroSiniestro.EN_PROCESO },
                    modifier = Modifier.weight(1f)
                )
                TarjetaResumen(
                    numero = resumen.completados,
                    etiqueta = "Completados",
                    color = Exito,
                    seleccionada = filtro == FiltroSiniestro.COMPLETADOS,
                    onClick = { filtro = FiltroSiniestro.COMPLETADOS },
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = when (filtro) {
                    FiltroSiniestro.TODOS -> "Todos mis siniestros"
                    FiltroSiniestro.EN_PROCESO -> "Siniestros en proceso"
                    FiltroSiniestro.COMPLETADOS -> "Siniestros completados"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (cargando) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (lista.isEmpty()) {
                Text(
                    text = when (filtro) {
                        FiltroSiniestro.COMPLETADOS -> "Aún no tienes siniestros completados"
                        FiltroSiniestro.EN_PROCESO -> "No tienes siniestros en proceso"
                        FiltroSiniestro.TODOS -> "Aún no tienes siniestros registrados"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                lista.forEach { s ->
                    Card(
                        onClick = { onVerDetalle(s.numero) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            val cerrado = s.estado.equals("Cerrado", ignoreCase = true) ||
                                s.estado.equals("Rechazado", ignoreCase = true)
                            Icon(
                                imageVector = if (cerrado) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (cerrado) Exito else Acento
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.numero, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "${s.descripcion.ifBlank { s.tipo }} · ${s.fecha}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                s.estado,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (cerrado) Exito else Acento
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.espacioChico))
        }
    }

    if (mostrarAlertas) {
        HojaAlertasLiquidador(
            alertas = alertas,
            onDismiss = { mostrarAlertas = false },
            onAdjuntarDocumento = onAdjuntarDocumento
        )
    }
}
