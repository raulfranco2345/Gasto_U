package com.example.gastou.domain.model

val defaultAllocation = listOf(35, 20, 20, 15, 10)

fun validAllocation(values: List<Int>): Boolean =
    values.size == defaultAllocation.size && values.all { it in 0..100 } && values.sum() == 100
