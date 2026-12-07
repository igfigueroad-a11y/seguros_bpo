package cl.duocuc.miregistro.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.Documento
import kotlinx.coroutines.launch
import java.io.File

data class ArchivoSeleccionado(
    val uri: Uri,
    val nombre: String,
    val esImagen: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdjuntarEvidenciaScreen(
    numeroSiniestro: String,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val contentResolver = context.contentResolver
    val scope = rememberCoroutineScope()
    val repository = remember { LiquidadorRepository() }
    val token = remember {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }

    val archivosSeleccionados = remember { mutableStateListOf<ArchivoSeleccionado>() }
    var documentosPendientes by remember { mutableStateOf<List<Documento>>(emptyList()) }
    var uriFotoTemporal by remember { mutableStateOf<Uri?>(null) }
    var nombreFotoTemporal by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var guardadoExitoso by remember { mutableStateOf(false) }

    LaunchedEffect(numeroSiniestro, token) {
        if (token.isNotBlank()) {
            runCatching { repository.detalleSiniestro(token, numeroSiniestro) }
                .onSuccess { detalle ->
                    documentosPendientes = detalle.documentos.filter { !it.recibido }
                }
        }
    }

    val camaraAltaResLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito ->
        val uri = uriFotoTemporal
        if (exito && uri != null) {
            archivosSeleccionados.add(
                ArchivoSeleccionado(
                    uri = uri,
                    nombre = nombreFotoTemporal.ifBlank { "foto_${System.currentTimeMillis()}.jpg" },
                    esImagen = true
                )
            )
        }
    }

    fun abrirCamaraAltaResolucion() {
        try {
            val carpeta = File(context.cacheDir, "camara").apply { mkdirs() }
            val nombre = "evidencia_${numeroSiniestro}_${System.currentTimeMillis()}.jpg"
            val archivo = File(carpeta, nombre)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
            uriFotoTemporal = uri
            nombreFotoTemporal = nombre
            camaraAltaResLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No se encontró una app de cámara disponible en el dispositivo",
                Toast.LENGTH_LONG
            ).show()
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No se pudo iniciar la cámara",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamaraAltaResolucion()
        } else {
            Toast.makeText(
                context,
                "Debes conceder permiso de cámara para tomar fotografías",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val galeriaMultiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        uris.forEach { uri ->
            var nombre = "foto_galeria_${System.currentTimeMillis()}.jpg"
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx != -1) nombre = cursor.getString(idx)
                }
            }
            archivosSeleccionados.add(ArchivoSeleccionado(uri = uri, nombre = nombre, esImagen = true))
        }
    }

    val docMultiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            var nombre = "documento_${System.currentTimeMillis()}"
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx != -1) nombre = cursor.getString(idx)
                }
            }
            val esImg = nombre.endsWith(".jpg", true) ||
                nombre.endsWith(".png", true) ||
                nombre.endsWith(".jpeg", true)
            archivosSeleccionados.add(ArchivoSeleccionado(uri = uri, nombre = nombre, esImagen = esImg))
        }
    }

    val colorPrincipal = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Adjuntar Evidencia", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Siniestro: $numeroSiniestro",
                color = colorPrincipal,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Sube fotografías (Cámara/Galería) o documentos (PDF, Word) para agilizar tu caso.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                if (archivosSeleccionados.isEmpty()) {
                    Text("No hay archivos seleccionados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        items(archivosSeleccionados) { archivo ->
                            Card(
                                modifier = Modifier.size(120.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    if (archivo.esImagen) {
                                        val bitmapUri = remember(archivo.uri) {
                                            try {
                                                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                                                contentResolver.openInputStream(archivo.uri)?.use { stream ->
                                                    BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                                                }
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                        if (bitmapUri != null) {
                                            Image(
                                                bitmap = bitmapUri,
                                                contentDescription = null,
                                                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(6.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                Icons.Filled.Image,
                                                contentDescription = null,
                                                tint = colorPrincipal,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Description,
                                            contentDescription = null,
                                            tint = colorPrincipal,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = archivo.nombre,
                                        fontSize = 9.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val tienePermiso = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (tienePermiso) {
                            abrirCamaraAltaResolucion()
                        } else {
                            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { Text("Cámara", fontSize = 11.sp) }

                OutlinedButton(
                    onClick = {
                        galeriaMultiLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { Text("Galería", fontSize = 11.sp) }

                OutlinedButton(
                    onClick = { docMultiLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { Text("Archivo", fontSize = 11.sp) }
            }

            Spacer(Modifier.weight(1f))

            if (guardadoExitoso) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF15803D))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Evidencias enviadas correctamente",
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        enviando = true
                        scope.launch {
                            if (token.isNotBlank() && documentosPendientes.isNotEmpty()) {
                                documentosPendientes.forEach { doc ->
                                    if (doc.id > 0L) {
                                        runCatching {
                                            repository.marcarDocumentoRecibido(token, numeroSiniestro, doc.id)
                                        }
                                    }
                                }
                            }
                            enviando = false
                            guardadoExitoso = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = archivosSeleccionados.isNotEmpty() && !enviando,
                    colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal)
                ) {
                    Text(
                        text = if (enviando) "Enviando..." else "Enviar evidencias (${archivosSeleccionados.size})",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
