package com.example.gastou.domain.repository

import kotlinx.coroutines.flow.Flow

/** Preferencias del usuario guardadas en DataStore. */
interface SettingsRepository {
    fun names(kind: String): Flow<List<String>>
    suspend fun addName(kind: String, value: String)
    fun allocation(month: java.time.YearMonth): Flow<List<Int>>
    suspend fun setAllocation(month: java.time.YearMonth, values: List<Int>)
    val biometricEnabled: Flow<Boolean>
    suspend fun setBiometricEnabled(enabled: Boolean)
}
