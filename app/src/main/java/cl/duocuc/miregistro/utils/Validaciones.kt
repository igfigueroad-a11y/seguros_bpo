package cl.duocuc.miregistro.utils

import cl.duocuc.miregistro.R

object Validaciones {

    private val patronSiniestro = Regex("^SIN-\\d{2}-\\d{6}$")
    private val patronCorreo = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val patronRut = Regex("^\\d{7,8}-[0-9kK]$")

    // --- LOGIN ---
    fun esCorreoValido(correo: String): Boolean =
        patronCorreo.matches(correo.trim())

    fun validarCorreoLogin(correo: String): Int? = when {
        correo.isBlank() -> R.string.login_error_correo_vacio
        !esCorreoValido(correo) -> R.string.login_error_correo_invalido
        else -> null
    }

    fun validarContrasenaLogin(contrasena: String): Int? =
        if (contrasena.isEmpty()) R.string.login_error_contrasena_vacia else null

    // --- CONTRASEÑAS ---
    fun esContrasenaValida(password: String): Boolean {
        val longitudValida = password.length >= 8
        val tieneMayuscula = password.any { it.isUpperCase() }
        val tieneNumero = password.any { it.isDigit() }
        val tieneEspecial = password.any { !it.isLetterOrDigit() }
        return longitudValida && tieneMayuscula && tieneNumero && tieneEspecial
    }

    fun validarCambioContrasena(actual: String, nueva: String, confirmar: String): String? = when {
        actual.isBlank() || nueva.isBlank() || confirmar.isBlank() ->
            "Completa todos los campos de contraseña"
        nueva != confirmar ->
            "Las contraseñas nuevas no coinciden"
        !esContrasenaValida(nueva) ->
            "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial"
        actual == nueva ->
            "La nueva contraseña debe ser distinta a la actual"
        else -> null
    }

    // --- REGISTRO Y USUARIOS ---
    fun esRutValido(rut: String): Boolean {
        val limpio = rut.trim().replace(".", "")
        return patronRut.matches(limpio)
    }

    fun validarRegistro(
        nombre: String,
        rut: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String,
        preg1: String,
        resp1: String,
        preg2: String,
        resp2: String,
        preg3: String,
        resp3: String
    ): String? = when {
        nombre.isBlank() || rut.isBlank() || correo.isBlank() ||
            contrasena.isBlank() || confirmarContrasena.isBlank() ->
            "Completa todos los datos personales"
        !esRutValido(rut) ->
            "Ingresa un RUT válido (ej. 15842371-5)"
        !esCorreoValido(correo) ->
            "Ingresa un correo electrónico válido"
        contrasena != confirmarContrasena ->
            "Las contraseñas no coinciden"
        preg1.isBlank() || preg2.isBlank() || preg3.isBlank() ->
            "Debes seleccionar las 3 preguntas de seguridad"
        resp1.isBlank() || resp2.isBlank() || resp3.isBlank() ->
            "Debes responder las 3 preguntas de seguridad"
        !esContrasenaValida(contrasena) ->
            "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial"
        else -> null
    }

    fun validarUsuarioInterno(
        nombre: String,
        apellido: String,
        rut: String,
        correoPersonal: String
    ): String? = when {
        nombre.isBlank() || apellido.isBlank() || rut.isBlank() || correoPersonal.isBlank() ->
            "Completa nombre, apellido, RUT y correo personal"
        !esRutValido(rut) ->
            "Ingresa un RUT válido (ej. 16543210-8)"
        !esCorreoValido(correoPersonal) ->
            "Ingresa un correo personal válido"
        else -> null
    }

    // --- SINIESTROS ---
    fun validarNumeroSiniestro(numero: String): String? = when {
        numero.isBlank() -> "Ingresa el número de siniestro"
        !patronSiniestro.matches(numero.trim().uppercase()) ->
            "Formato inválido. Ejemplo: SIN-26-008942"
        else -> null
    }

    fun validarReporteSiniestro(tipo: String, descripcion: String): String? = when {
        tipo.isBlank() -> "Selecciona el tipo de siniestro."
        descripcion.trim().length < 10 ->
            "Ingresa una descripción más detallada (mínimo 10 caracteres)."
        else -> null
    }
}
