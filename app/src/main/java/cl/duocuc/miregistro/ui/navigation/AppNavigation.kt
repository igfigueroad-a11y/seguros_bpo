package cl.duocuc.miregistro.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.remote.aSiniestro
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.DetalleSiniestro
import cl.duocuc.miregistro.ui.screens.AdjuntarEvidenciaScreen
import cl.duocuc.miregistro.ui.screens.CambiarClaveTemporalScreen
import cl.duocuc.miregistro.ui.screens.ConsultaSiniestroScreen
import cl.duocuc.miregistro.ui.screens.CrearSiniestroScreen
import cl.duocuc.miregistro.ui.screens.DetalleSiniestroScreen
import cl.duocuc.miregistro.ui.screens.EditarPerfilScreen
import cl.duocuc.miregistro.ui.screens.EditarPerfilStaffScreen
import cl.duocuc.miregistro.ui.screens.InicioAseguradoScreen
import cl.duocuc.miregistro.ui.screens.LoginScreen
import cl.duocuc.miregistro.ui.screens.NuevaContrasenaScreen
import cl.duocuc.miregistro.ui.screens.PanelAdminScreen
import cl.duocuc.miregistro.ui.screens.PanelAnalistaScreen
import cl.duocuc.miregistro.ui.screens.PanelLiquidadorScreen
import cl.duocuc.miregistro.ui.screens.RecuperarClaveScreen
import cl.duocuc.miregistro.ui.screens.RegistroScreen
import cl.duocuc.miregistro.ui.screens.SiniestroCerradoScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var bienvenidaMostrada by rememberSaveable { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {

        composable("registro") {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate("login") {
                        popUpTo("registro") { inclusive = true }
                    }
                },
                onNavegarLogin = { navController.navigate("login") }
            )
        }

        composable("login") {
            LoginScreen(
                onLoginExitoso = { usuario ->
                    bienvenidaMostrada = false
                    val destino = when {
                        usuario.claveTemporal -> "cambiar_clave_temporal"
                        usuario.rolNombre == "ADMIN" -> "admin"
                        usuario.rolNombre == "LIQUIDADOR" -> "panel/${usuario.id}"
                        usuario.rolNombre == "ANALISTA" -> "analista/${usuario.id}"
                        usuario.rolNombre == "ASEGURADO" -> "consulta/${usuario.id}"
                        else -> "home_temporal"
                    }
                    navController.navigate(destino) {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavegarRecuperar = { navController.navigate("recuperar_clave") },
                onNavegarRegistro = { navController.navigate("registro") }
            )
        }

        composable("cambiar_clave_temporal") {
            CambiarClaveTemporalScreen(
                onClaveActualizada = {
                    val usuario = SesionUsuario.usuarioActual
                    val destino = when (usuario?.rolNombre) {
                        "ADMIN" -> "admin"
                        "LIQUIDADOR" -> "panel/${usuario.id}"
                        "ANALISTA" -> "analista/${usuario.id}"
                        "ASEGURADO" -> "consulta/${usuario.id}"
                        else -> "login"
                    }
                    navController.navigate(destino) {
                        popUpTo("cambiar_clave_temporal") { inclusive = true }
                    }
                }
            )
        }

        composable("admin") {
            PanelAdminScreen(
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("recuperar_clave") {
            RecuperarClaveScreen(
                onVolver = { navController.popBackStack() },
                onRecuperarExitoso = { resetToken ->
                    val tokenCodificado = Uri.encode(resetToken)
                    navController.navigate("nueva_contrasena/$tokenCodificado") {
                        popUpTo("recuperar_clave") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "nueva_contrasena/{resetToken}",
            arguments = listOf(navArgument("resetToken") { type = NavType.StringType })
        ) { entry ->
            val resetToken = Uri.decode(entry.arguments?.getString("resetToken") ?: "")
            NuevaContrasenaScreen(
                resetToken = resetToken,
                onContrasenaActualizada = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "panel/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            PanelLiquidadorScreen(
                idLiquidador = id,
                onEditarPerfil = { idUsuario ->
                    navController.navigate("editar_perfil_staff/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "analista/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            PanelAnalistaScreen(
                idAnalista = id,
                onEditarPerfil = { idUsuario ->
                    navController.navigate("editar_perfil_staff/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "editar_perfil_staff/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            EditarPerfilStaffScreen(
                idUsuario = idUsuario,
                onVolver = { navController.popBackStack() },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "consulta/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            ConsultaSiniestroScreen(
                idUsuario = idUsuario,
                mostrarBienvenida = !bienvenidaMostrada,
                onBienvenidaMostrada = { bienvenidaMostrada = true },
                onSiniestroEncontrado = { numero ->
                    navController.navigate("estado/$numero/$idUsuario")
                },
                onVerMisSiniestros = {
                    navController.navigate("inicio/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCrearSiniestro = {
                    navController.navigate("crear_siniestro/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onEditarPerfil = {
                    navController.navigate("editar_perfil/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "crear_siniestro/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            CrearSiniestroScreen(
                idUsuario = idUsuario,
                onVolver = { navController.popBackStack() },
                onSiniestroCreado = { numero ->
                    navController.navigate("estado/$numero/$idUsuario") {
                        popUpTo("crear_siniestro/$idUsuario") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "editar_perfil/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            EditarPerfilScreen(
                idUsuario = idUsuario,
                onVolver = { navController.popBackStack() },
                onVerMisSiniestros = {
                    navController.navigate("inicio/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onConsultarSiniestro = {
                    navController.navigate("consulta/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "inicio/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            InicioAseguradoScreen(
                idUsuario = id,
                onCrearSiniestro = {
                    navController.navigate("crear_siniestro/$id") {
                        launchSingleTop = true
                    }
                },
                onConsultarSiniestro = {
                    navController.navigate("consulta/$id") {
                        launchSingleTop = true
                    }
                },
                onEditarPerfil = {
                    navController.navigate("editar_perfil/$id") {
                        launchSingleTop = true
                    }
                },
                onAdjuntarDocumento = { numero ->
                    navController.navigate("evidencia/$numero")
                },
                onVerDetalle = { numero ->
                    navController.navigate("estado/$numero/$id")
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "estado/{numero}/{id}",
            arguments = listOf(
                navArgument("numero") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val numeroIngresado = entry.arguments?.getString("numero") ?: ""
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            val contexto = LocalContext.current
            val token = remember {
                SesionPreferencias(contexto).leerToken().ifBlank { SesionUsuario.token }
            }
            val repository = remember { LiquidadorRepository() }

            var cargando by remember { mutableStateOf(true) }
            var detalleReal by remember { mutableStateOf<DetalleSiniestro?>(null) }

            LaunchedEffect(numeroIngresado, idUsuario, token) {
                cargando = true
                runCatching { repository.detalleSiniestroAsegurado(token, numeroIngresado) }
                    .onSuccess { det ->
                        detalleReal = if (det.idAsegurado == 0L || det.idAsegurado == idUsuario) {
                            det
                        } else {
                            null
                        }
                    }
                    .onFailure {
                        detalleReal = null
                    }
                cargando = false
            }

            val siniestroReal = remember(detalleReal) { detalleReal?.aSiniestro() }

            when {
                cargando -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                siniestroReal != null -> {
                    if (
                        siniestroReal.etapaNombre.equals("Cerrado", ignoreCase = true) ||
                        siniestroReal.etapaNombre.equals("Rechazado", ignoreCase = true)
                    ) {
                        SiniestroCerradoScreen(
                            siniestro = siniestroReal,
                            onVolver = { navController.popBackStack() }
                        )
                    } else {
                        DetalleSiniestroScreen(
                            siniestro = siniestroReal,
                            documentos = detalleReal?.documentos.orEmpty(),
                            onVolver = { navController.popBackStack() },
                            onAdjuntarEvidencia = {
                                navController.navigate("evidencia/${siniestroReal.numero}")
                            }
                        )
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Siniestro no encontrado o acceso denegado", fontWeight = FontWeight.Bold)
                            TextButton(onClick = { navController.popBackStack() }) {
                                Text("Volver al buscador")
                            }
                        }
                    }
                }
            }
        }

        composable("evidencia/{numero}") { entry ->
            val numero = entry.arguments?.getString("numero") ?: ""
            AdjuntarEvidenciaScreen(
                numeroSiniestro = numero,
                onVolver = { navController.popBackStack() }
            )
        }

        composable("home_temporal") {
            PlaceholderPantalla("Rol no reconocido") {}
        }
    }
}

@Composable
fun PlaceholderPantalla(titulo: String, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClick) { Text(text = titulo) }
    }
}