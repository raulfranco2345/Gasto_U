package com.example.gastou.data.repository

import com.example.gastou.data.local.preferences.PreferencesDataSource
import com.example.gastou.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val preferences: PreferencesDataSource
) : SettingsRepository {

    override fun names(kind: String) = preferences.names(kind)
    override suspend fun addName(kind: String, value: String) = preferences.addName(kind, value)
    override fun allocation(month: java.time.YearMonth) = preferences.allocation(month)
    override suspend fun setAllocation(month: java.time.YearMonth, values: List<Int>) =
        preferences.setAllocation(month, values)

    override val biometricEnabled: Flow<Boolean> = preferences.biometricEnabled

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        preferences.setBiometricEnabled(enabled)
    }
}
