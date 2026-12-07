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
    fun CA01_login_conCamposVacios_devuelveError() {
        assertEquals(R.string.login_error_correo_vacio, Validaciones.validarCorreoLogin(""))
        assertEquals(R.string.login_error_contrasena_vacia, Validaciones.validarContrasenaLogin(""))
    }

    @Test
    fun CA02_login_conCorreoInvalido_devuelveError() {
        assertEquals(R.string.login_error_correo_invalido, Validaciones.validarCorreoLogin("gabriel.sin.arroba"))
    }

    @Test
    fun CA03_login_conDatosValidos_devuelveNull() {
        assertNull(Validaciones.validarCorreoLogin("gabriel@gmail.com"))
        assertNull(Validaciones.validarContrasenaLogin("Clave123!"))
    }

    @Test
    fun CA04_esContrasenaValida_conTodasLasReglas_devuelveTrue() {
        assertTrue(Validaciones.esContrasenaValida("Clave123!"))
    }

    @Test
    fun CA05_esContrasenaValida_incumpliendoReglas_devuelveFalse() {
        assertFalse(Validaciones.esContrasenaValida("Ab1!"))       // menos de 8 caracteres
        assertFalse(Validaciones.esContrasenaValida("clave123!"))  // sin mayúscula
        assertFalse(Validaciones.esContrasenaValida("Claveabc!"))  // sin número
        assertFalse(Validaciones.esContrasenaValida("Clave123"))   // sin carácter especial
    }

    @Test
    fun CA06_esRutValido_validaFormatoCorrectamente() {
        assertTrue(Validaciones.esRutValido("15842371-5"))
        assertFalse(Validaciones.esRutValido("123"))
    }

    @Test
    fun CA07_registro_conDatosCompletos_devuelveNull() {
        val error = Validaciones.validarRegistro(
            nombre = "Gabriel", rut = "15842371-5", correo = "gabriel@gmail.com",
            contrasena = "Clave123!", confirmarContrasena = "Clave123!",
            preg1 = "P1", resp1 = "R1", preg2 = "P2", resp2 = "R2", preg3 = "P3", resp3 = "R3"
        )
        assertNull(error)
    }

    @Test
    fun CA08_registroYCambioClave_validanTodosLosErrores() {
        assertEquals("Completa todos los datos personales",
            Validaciones.validarRegistro("", "15842371-5", "a@b.cl", "Clave123!", "Clave123!", "P1", "R1", "P2", "R2", "P3", "R3"))
        assertEquals("Ingresa un RUT válido (ej. 15842371-5)",
            Validaciones.validarRegistro("Gabriel", "123", "a@b.cl", "Clave123!", "Clave123!", "P1", "R1", "P2", "R2", "P3", "R3"))
        assertEquals("Ingresa un correo electrónico válido",
            Validaciones.validarRegistro("Gabriel", "15842371-5", "invalido", "Clave123!", "Clave123!", "P1", "R1", "P2", "R2", "P3", "R3"))
        assertEquals("Las contraseñas no coinciden",
            Validaciones.validarRegistro("Gabriel", "15842371-5", "a@b.cl", "Clave123!", "Otra123!", "P1", "R1", "P2", "R2", "P3", "R3"))
        assertEquals("Debes seleccionar las 3 preguntas de seguridad",
            Validaciones.validarRegistro("Gabriel", "15842371-5", "a@b.cl", "Clave123!", "Clave123!", "", "R1", "P2", "R2", "P3", "R3"))
        assertEquals("Debes responder las 3 preguntas de seguridad",
            Validaciones.validarRegistro("Gabriel", "15842371-5", "a@b.cl", "Clave123!", "Clave123!", "P1", "", "P2", "R2", "P3", "R3"))
        assertEquals("La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial",
            Validaciones.validarRegistro("Gabriel", "15842371-5", "a@b.cl", "debil", "debil", "P1", "R1", "P2", "R2", "P3", "R3"))

        assertEquals("Completa todos los campos de contraseña", Validaciones.validarCambioContrasena("", "Nueva1!", "Nueva1!"))
        assertEquals("Las contraseñas nuevas no coinciden", Validaciones.validarCambioContrasena("Clave123!", "Nueva1!", "Otra1!"))
        assertEquals("La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial",
            Validaciones.validarCambioContrasena("Clave123!", "debil", "debil"))
        assertEquals("La nueva contraseña debe ser distinta a la actual",
            Validaciones.validarCambioContrasena("Clave123!", "Clave123!", "Clave123!"))
        assertNull(Validaciones.validarCambioContrasena("Clave123!", "NuevaClave1@", "NuevaClave1@"))
    }

    @Test
    fun CA09_siniestro_conDatosValidos_devuelveNull() {
        assertNull(Validaciones.validarNumeroSiniestro("SIN-26-008942"))
        assertNull(Validaciones.validarReporteSiniestro("Daño vehicular", "Choque trasero en autopista"))
    }

    @Test
    fun CA10_siniestroYUsuarioInterno_validanErrores() {
        assertEquals("Ingresa el número de siniestro", Validaciones.validarNumeroSiniestro(""))
        assertEquals("Formato inválido. Ejemplo: SIN-26-008942", Validaciones.validarNumeroSiniestro("ABC123"))
        assertEquals("Selecciona el tipo de siniestro.", Validaciones.validarReporteSiniestro("", "Descripción válida"))
        assertEquals("Ingresa una descripción más detallada (mínimo 10 caracteres).",
            Validaciones.validarReporteSiniestro("Robo", "Corto"))

        assertEquals("Completa nombre, apellido, RUT y correo personal",
            Validaciones.validarUsuarioInterno("", "Fernández", "11111111-1", "paulina@gmail.com"))
        assertEquals("Ingresa un RUT válido (ej. 16543210-8)",
            Validaciones.validarUsuarioInterno("Paulina", "Fernández", "123", "paulina@gmail.com"))
        assertEquals("Ingresa un correo personal válido",
            Validaciones.validarUsuarioInterno("Paulina", "Fernández", "11111111-1", "correo-malo"))
        assertNull(Validaciones.validarUsuarioInterno("Paulina", "Fernández", "11111111-1", "paulina@gmail.com"))
    }

    @Test
    fun CA11_viewModels_conCamposInvalidos_muestranErrores() {
        val loginVm = LoginViewModel()
        loginVm.onCorreoCambia("")
        loginVm.onIngresar()
        assertEquals(R.string.login_error_correo_vacio, loginVm.uiState.value.errorCorreo)

        val registroVm = RegistroViewModel()
        registroVm.registrar("", "15842371-5", "gabriel@gmail.com", "Clave123!", "Clave123!", "P1", "R1", "P2", "R2", "P3", "R3")
        assertEquals("Completa todos los datos personales", registroVm.mensajeError.value)

        val consultaVm = ConsultaSiniestroViewModel()
        consultaVm.onNumeroChange("INVALIDO")
        consultaVm.buscar()
        assertEquals("Formato inválido. Ejemplo: SIN-26-008942", consultaVm.ui.value.error)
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