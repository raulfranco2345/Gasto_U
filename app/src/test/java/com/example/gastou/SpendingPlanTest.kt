package com.example.gastou

import com.example.gastou.domain.model.spendingPlan
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class SpendingPlanTest {
    private val today = LocalDate.of(2024, 2, 27)
    private val month = YearMonth.from(today)

    @Test fun descuentaGastosIncluyeHoyYRedondeaHaciaAbajo() {
        val plan = spendingPlan(200.0, 100.0, month, today)
        assertEquals(3, plan.days)
        assertEquals("33.33", plan.daily.toPlainString())
    }

    @Test fun usaDiasRealesParaMesFuturoYCierraMesPasado() {
        assertEquals(31, spendingPlan(310.0, 0.0, month.plusMonths(1), today).days)
        assertEquals(0, spendingPlan(310.0, 0.0, month.minusMonths(1), today).days)
    }

    @Test fun conservaExcesoSinRecomendarGastoNegativo() {
        val plan = spendingPlan(100.0, 125.50, month, today)
        assertEquals("-25.50", plan.balance.toPlainString())
        assertEquals(0, plan.daily.signum())
        assertEquals(0, spendingPlan(100.0, 100.0, month, today).daily.signum())
    }

    @Test fun ultimoDiaUsaElSaldoCompleto() {
        val plan = spendingPlan(100.0, 90.01, month, month.atEndOfMonth())
        assertEquals(1, plan.days)
        assertEquals("9.99", plan.daily.toPlainString())
    }
}
