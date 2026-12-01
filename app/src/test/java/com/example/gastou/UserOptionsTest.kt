package com.example.gastou

import com.example.gastou.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class UserOptionsTest {
    @Test fun aceptaRepartosCompletosConCeros() {
        assertTrue(validAllocation(defaultAllocation))
        assertTrue(validAllocation(listOf(0, 100, 0, 0, 0)))
    }

    @Test fun rechazaGruposFaltantesTotalesIncorrectosYValoresFueraDeRango() {
        assertFalse(validAllocation(listOf(100)))
        assertFalse(validAllocation(listOf(20, 20, 20, 20, 19)))
        assertFalse(validAllocation(listOf(101, -1, 0, 0, 0)))
    }

    @Test fun rechazaNombresVaciosYDuplicados() {
        val names = listOf("Café")
        assertNotNull(catalogNameError("  ", names))
        assertNotNull(catalogNameError(" CAFÉ ", names))
        assertNull(catalogNameError("Transporte escolar", names))
    }

    @Test fun respetaElLimiteDeLaApi() {
        assertNull(catalogNameError("a".repeat(60), emptyList()))
        assertNotNull(catalogNameError("a".repeat(61), emptyList()))
    }
}
