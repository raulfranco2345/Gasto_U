package com.example.gastou.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

data class SpendingPlan(val balance: BigDecimal, val days: Int, val daily: BigDecimal)

fun spendingPlan(budget: Double, spent: Double, month: YearMonth, today: LocalDate): SpendingPlan {
    val balance = BigDecimal.valueOf(budget).subtract(BigDecimal.valueOf(spent))
        .setScale(2, RoundingMode.HALF_UP)
    val days = when {
        month < YearMonth.from(today) -> 0
        month > YearMonth.from(today) -> month.lengthOfMonth()
        else -> month.lengthOfMonth() - today.dayOfMonth + 1
    }
    val daily = if (days > 0 && balance.signum() > 0)
        balance.divide(BigDecimal.valueOf(days.toLong()), 2, RoundingMode.DOWN)
    else BigDecimal.ZERO
    return SpendingPlan(balance, days, daily)
}
