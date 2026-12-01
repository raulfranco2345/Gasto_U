package com.example.gastou.presentation.budget

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastou.core.ui.theme.*
import com.example.gastou.domain.model.spendingPlan
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@Composable
internal fun SpendingSuggestionCard(budget: Double, spent: Double, month: YearMonth) {
    val today = LocalDate.now()
    val plan = spendingPlan(budget, spent, month, today)
    val pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
    val balance = pesos.format(plan.balance.abs())
    val headline = when {
        plan.balance.signum() < 0 -> "Excediste el presupuesto por $balance"
        plan.days == 0 -> "Cerraste el mes con $balance disponibles"
        plan.balance.signum() == 0 -> "Ya usaste todo tu presupuesto"
        else -> "${pesos.format(plan.daily)} al día"
    }
    val explanation = when {
        plan.days == 0 -> "El mes ya terminó. Usa este saldo como referencia al planear el siguiente."
        plan.balance.signum() < 0 -> "Revisa en Historial cuáles fueron los gastos más altos antes de planear otra compra."
        plan.balance.signum() == 0 -> "Para mantener tu límite, deja las compras opcionales para el siguiente mes."
        plan.days == 1 -> "Hoy es el último día del mes. Este es el saldo que puedes usar hoy."
        else -> {
            val period = if (month == YearMonth.from(today)) "días que quedan, contando hoy" else "días del mes"
            "Dividimos los $balance disponibles entre los ${plan.days} $period. Si hoy gastas menos, quedará más para después."
        }
    }
    Surface(color = GastoUBackgroundLight, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tu guía de gasto", color = GastoUTextDark, fontWeight = FontWeight.SemiBold)
            Text(headline, fontSize = 20.sp, lineHeight = 26.sp, color = GastoUTextDark, fontWeight = FontWeight.Bold)
            Text("Presupuesto: ${pesos.format(budget)} · Gastos registrados: ${pesos.format(spent)}",
                color = GastoUTextDark, fontSize = 14.sp, lineHeight = 20.sp)
            Text(explanation, color = GastoUTextDark, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}
