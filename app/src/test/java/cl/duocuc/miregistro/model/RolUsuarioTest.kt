package cl.duocuc.miregistro.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RolUsuarioTest {

    @Test
    fun CA12_desdeId_devuelveRolCorrespondiente() {
        assertEquals(RolUsuario.ASEGURADO, RolUsuario.desdeId(1L))
        assertEquals(RolUsuario.LIQUIDADOR, RolUsuario.desdeId(2L))
        assertEquals(RolUsuario.ANALISTA, RolUsuario.desdeId(3L))
        assertEquals(RolUsuario.ADMIN, RolUsuario.desdeId(4L))
        assertNull(RolUsuario.desdeId(99L))
    }
}
