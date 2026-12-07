package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.model.Documento
import cl.duocuc.miregistro.model.Siniestro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSiniestroScreen(
    siniestro: Siniestro,
    documentos: List<Documento> = emptyList(),
    onVolver: () -> Unit,
    onAdjuntarEvidencia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorFondo = MaterialTheme.colorScheme.background
    val colorTextPrincipal = MaterialTheme.colorScheme.onBackground
    val colorTextSecundario = MaterialTheme.colorScheme.onSurfaceVariant

    val colorActual = colorResource(id = R.color.estado_actual)
    val colorCompletado = colorResource(id = R.color.estado_completado)
    val colorPendiente = colorResource(id = R.color.estado_pendiente)
    val colorLinea = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detalle del siniestro",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colorTextPrincipal,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = colorTextPrincipal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                actions = {
                    Spacer(modifier = Modifier.width(48.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorFondo)
            )
        },
        containerColor = colorFondo
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Tarjeta resumen + Motivo declarado por el asegurado
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = siniestro.numero,
                            fontSize = 20.sp,
                            color = colorTextPrincipal,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorResource(id = R.color.insignia_evaluacion_fondo))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = siniestro.etapaNombre.uppercase(),
                                color = colorResource(id = R.color.insignia_evaluacion_texto),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cliente / Asegurado", fontSize = 11.sp, color = colorTextSecundario)
                            Text(
                                siniestro.aseguradoNombre,
                                fontSize = 14.sp,
                                color = colorTextPrincipal,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vehículo / Tipo", fontSize = 11.sp, color = colorTextSecundario)
                            Text(
                                siniestro.tipoSiniestro,
                                fontSize = 14.sp,
                                color = colorTextPrincipal,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = colorFondo)

                    Text(
                        text = "Última actualización · ${siniestro.fechaUltimaActualizacion}",
                        fontSize = 11.sp,
                        color = colorTextSecundario
                    )

                    if (siniestro.comentario.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Motivo del siniestro declarado:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = siniestro.comentario,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Comentarios y solicitudes del Liquidador / Equipo
            if (documentos.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Observaciones y documentos solicitados",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorTextPrincipal
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "${documentos.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        documentos.forEach { doc ->
                            val fondoEstado = if (doc.recibido) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                            val textoEstado = if (doc.recibido) Color(0xFF15803D) else Color(0xFFB45309)

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (doc.recibido) {
                                        Color(0xFFDCFCE7).copy(alpha = 0.30f)
                                    } else {
                                        Color(0xFFFEF3C7).copy(alpha = 0.35f)
                                    }
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (doc.recibido) Color(0xFF15803D).copy(alpha = 0.25f)
                                    else Color(0xFFD97706).copy(alpha = 0.35f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (doc.recibido) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = textoEstado,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = doc.nombre,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colorTextPrincipal
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = fondoEstado
                                        ) {
                                            Text(
                                                text = if (doc.recibido) "Recibido" else "Pendiente",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textoEstado,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    if (!doc.descripcion.isNullOrBlank()) {
                                        Text(
                                            text = "Comentario del liquidador: ${doc.descripcion}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (!doc.recibido) {
                                        OutlinedButton(
                                            onClick = onAdjuntarEvidencia,
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Subir archivo solicitado", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Línea de tiempo de seguimiento
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Seguimiento del caso", fontSize = 18.sp, color = colorTextPrincipal, fontWeight = FontWeight.Bold)
                Text("Consulta el avance de tu siniestro en tiempo real", fontSize = 12.sp, color = colorTextSecundario)

                Spacer(modifier = Modifier.height(16.dp))

                val etapas = listOf(
                    Pair("Recibido", "Reporte registrado correctamente"),
                    Pair("En evaluación", "Nuestro equipo está analizando tu caso"),
                    Pair("En liquidación", "Pendiente de revisión y aprobación"),
                    Pair("Cerrado", "Te notificaremos cuando el caso finalice")
                )

                etapas.forEachIndexed { index, etapa ->
                    val idEtapaFila = index + 1L
                    val estaCompletado = idEtapaFila < siniestro.idEtapa || (idEtapaFila == 4L && siniestro.idEtapa == 4L)
                    val esActual = idEtapaFila == siniestro.idEtapa && idEtapaFila != 4L

                    val colorPunto = when {
                        estaCompletado -> colorCompletado
                        esActual -> colorActual
                        else -> colorPendiente
                    }

                    val textoEstado = when {
                        estaCompletado -> siniestro.fechaUltimaActualizacion
                        esActual -> "Estado actual"
                        idEtapaFila == siniestro.idEtapa + 1 -> "Próximo hito"
                        else -> "Pendiente"
                    }

                    val textoDescripcion = if (idEtapaFila == 4L && siniestro.idEtapa == 4L) {
                        "El caso ha sido cerrado y resuelto exitosamente"
                    } else {
                        etapa.second
                    }

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colorPunto),
                                contentAlignment = Alignment.Center
                            ) {
                                if (estaCompletado) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else if (esActual) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                            if (index < etapas.size - 1) {
                                Box(modifier = Modifier.width(2.dp).weight(1f).background(colorLinea))
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f).padding(bottom = 28.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = etapa.first,
                                    fontSize = 14.sp,
                                    fontWeight = if (esActual || estaCompletado) FontWeight.Bold else FontWeight.Normal,
                                    color = if (esActual || estaCompletado) colorTextPrincipal else colorTextSecundario
                                )
                                Text(
                                    text = textoEstado,
                                    fontSize = 10.sp,
                                    color = colorPunto,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(text = textoDescripcion, fontSize = 12.sp, color = colorTextSecundario)
                        }
                    }
                }
            }

            // 4. Tarjeta inferior para adjuntar evidencia libre
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¿Tienes documentación adicional?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorTextPrincipal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Adjunta fotos o archivos para agilizar la evaluación.",
                            fontSize = 11.sp,
                            color = colorTextSecundario,
                            lineHeight = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onAdjuntarEvidencia,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Adjuntar\nevidencia", fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}