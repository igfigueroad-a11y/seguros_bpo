package cl.duocuc.miregistro.utils

import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.viewmodel.ConsultaSiniestroViewModel
import cl.duocuc.miregistro.viewmodel.LoginViewModel
import cl.duocuc.miregistro.viewmodel.PanelLiquidadorViewModel
import cl.duocuc.miregistro.viewmodel.RegistroViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun validarNumeroSiniestro_conNumeroVacio_devuelveError() {
        val numero = ""

        val error = Validaciones.validarNumeroSiniestro(numero)

        assertEquals("Ingresa el número de siniestro", error)
    }

    @Test
    fun esContrasenaValida_conTodasLasReglas_devuelveTrue() {
        val contrasena = "Clave123!"

        val resultado = Validaciones.esContrasenaValida(contrasena)

        assertTrue(resultado)
    }

    @Test
    fun login_conCorreoVacio_muestraErrorCorreoVacio() {
        val viewModel = LoginViewModel()
        viewModel.onContrasenaCambia("Clave123@")

        viewModel.onIngresar()

        val estado = viewModel.uiState.value
        assertEquals(R.string.login_error_correo_vacio, estado.errorCorreo)
        assertNull(estado.errorContrasena)
    }

    @Test
    fun login_conCorreoValidoYContrasenaVacia_muestraErrorContrasenaVacia() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoCambia("gabriel@gmail.com")

        viewModel.onIngresar()

        val estado = viewModel.uiState.value
        assertEquals(R.string.login_error_contrasena_vacia, estado.errorContrasena)
        assertNull(estado.errorCorreo)
    }

    @Test
    fun registro_conContrasenaDebil_muestraMensajeError() {
        val viewModel = RegistroViewModel()

        viewModel.registrar(
            nombre = "Gabriel",
            rut = "262424065",
            correo = "gabriel@gmail.com",
            contrasena = "123",
            confirmarContrasena = "123",
            preg1 = "animal favorito?",
            resp1 = "coco",
            preg2 = "comida fav?",
            resp2 = "coco",
            preg3 = "peli favorita?",
            resp3 = "coco"
        )

        assertEquals(
            "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial",
            viewModel.mensajeError.value
        )
        assertFalse(viewModel.registroExitoso.value)
    }

    @Test
    fun registro_conNombreVacio_muestraMensajeError() {
        val viewModel = RegistroViewModel()

        viewModel.registrar(
            nombre = "",
            rut = "262424065",
            correo = "gabriel@gmail.com",
            contrasena = "Clave123!",
            confirmarContrasena = "Clave123!",
            preg1 = "animal favorito?",
            resp1 = "coco",
            preg2 = "comida fav?",
            resp2 = "coco",
            preg3 = "peli favorita?",
            resp3 = "coco"
        )

        assertEquals("Completa todos los datos personales", viewModel.mensajeError.value)
        assertFalse(viewModel.registroExitoso.value)
    }

    @Test
    fun consultaSiniestro_conNumeroEnBlanco_muestraError() {
        val viewModel = ConsultaSiniestroViewModel()
        viewModel.onNumeroChange("")

        viewModel.buscar()

        val estado = viewModel.ui.value
        assertEquals("Ingresa el número de siniestro", estado.error)
        assertNull(estado.siniestroEncontrado)
    }

    @Test
    fun validarContrasena_caracter_especial() {
        val contrasena = "Clave123"
        val error = Validaciones.esContrasenaValida(contrasena)
        assertFalse(error)
    }

    @Test
    fun valdiar_Contrasena_viewModel() {
        val viewModel = RegistroViewModel()

        viewModel.registrar(
            nombre = "ignacio",
            rut = "245456369",
            correo = "ig.figueroa@gmail.com",
            contrasena = "Clave123",
            confirmarContrasena = "Clave123",
            preg1 = "comida favorita?",
            resp1 = "coco",
            preg2 = "pelicula favorita?",
            resp2 = "coco",
            preg3 = "nombre de tu mascota?",
            resp3 = "coco"
        )

        assertFalse(viewModel.registroExitoso.value)
    }

    @Test
    fun consultaSiniestro_conFormatoInvalido_muestraErrorDeFormato() {
        val viewModel = ConsultaSiniestroViewModel()
        viewModel.onNumeroChange("ABC123")

        viewModel.buscar()

        val estado = viewModel.ui.value
        assertEquals("Formato inválido. Ejemplo: SIN-26-008942", estado.error)
        assertNull(estado.siniestroEncontrado)
    }

    @Test
    fun panelLiquidador_estadoInicial_tieneListaVaciaYSinSeleccionado() {
        val viewModel = PanelLiquidadorViewModel()

        val estado = viewModel.ui.value

        assertTrue(estado.siniestros.isEmpty())
        assertNull(estado.seleccionado)
        assertTrue(viewModel.solicitudesPendientes.value.isEmpty())
    }

    @Test
    fun panelLiquidador_guardarEstadoSinSiniestroSeleccionado_noModificaEstado() {
        val viewModel = PanelLiquidadorViewModel()

        viewModel.guardarEstado("Aprobado")

        val estado = viewModel.ui.value
        assertNull(estado.seleccionado)
        assertNull(estado.mensaje)
    }
}