package com.example.gastou.data.local.preferences

import com.example.gastou.domain.model.catalogNameError
import com.example.gastou.domain.model.defaultAllocation
import com.example.gastou.domain.model.validAllocation
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gastou.domain.model.User
import com.example.gastou.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.combine
import java.time.YearMonth
import java.io.IOException

// Una sola instancia de DataStore para toda la app
private val Context.gastoUDataStore: DataStore<Preferences> by preferencesDataStore(name = "gastou_preferences")

/**
 * DataStore guarda datos pequeños de tipo clave-valor: la sesión (token y datos del usuario)
 * y preferencias como la biometría. Room se reserva para los registros (gastos, metas, presupuestos).
 */
private val Context.userOptions by preferencesDataStore(name = "gastou_user_options")

class PreferencesDataSource(context: Context) {
    private val options = context.applicationContext.userOptions
    private val optionData = options.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    fun names(kind: String): Flow<List<String>> = combine(session, optionData) { account, prefs ->
        account?.let { prefs[stringSetPreferencesKey("${it.user.id}:$kind")] }.orEmpty().sorted()
    }

    suspend fun addName(kind: String, value: String) {
        val id = session.first()?.user?.id ?: throw IOException("Sesión no disponible")
        val key = stringSetPreferencesKey("$id:$kind")
        options.edit { prefs ->
            val names = prefs[key].orEmpty()
            val name = value.trim()
            require(catalogNameError(name, names) == null)
            prefs[key] = names + name
        }
    }

    fun allocation(month: YearMonth): Flow<List<Int>> = combine(session, optionData) { account, prefs ->
        val raw = account?.let { prefs[stringPreferencesKey("${it.user.id}:budget:$month")] }
        raw?.split(",")?.mapNotNull { it.toIntOrNull() }?.takeIf(::validAllocation) ?: defaultAllocation
    }

    suspend fun setAllocation(month: YearMonth, values: List<Int>) {
        require(validAllocation(values))
        val id = session.first()?.user?.id ?: throw IOException("Sesión no disponible")
        options.edit { it[stringPreferencesKey("$id:budget:$month")] = values.joinToString(",") }
    }


    private val dataStore = context.applicationContext.gastoUDataStore

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val NOMBRE = stringPreferencesKey("nombre")
        val EMAIL = stringPreferencesKey("email")
        val UNIVERSIDAD = stringPreferencesKey("universidad")
        val CREATED_AT = stringPreferencesKey("created_at")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val LAST_SYNC = longPreferencesKey("last_sync")
    }

    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val session: Flow<UserSession?> = safeData.map { prefs ->
        val token = prefs[Keys.TOKEN] ?: return@map null
        UserSession(
            token = token,
            user = User(
                id = prefs[Keys.USER_ID].orEmpty(),
                nombre = prefs[Keys.NOMBRE].orEmpty(),
                email = prefs[Keys.EMAIL].orEmpty(),
                universidad = prefs[Keys.UNIVERSIDAD].orEmpty(),
                createdAt = prefs[Keys.CREATED_AT].orEmpty()
            )
        )
    }

    val biometricEnabled: Flow<Boolean> = safeData.map { it[Keys.BIOMETRIC_ENABLED] ?: false }

    val lastSync: Flow<Long?> = safeData.map { it[Keys.LAST_SYNC] }

    suspend fun currentToken(): String? = session.first()?.token

    suspend fun saveSession(session: UserSession) {
        dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = session.token
            writeUser(prefs, session.user)
        }
    }

    suspend fun updateUser(user: User) {
        dataStore.edit { prefs -> writeUser(prefs, user) }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setLastSync(timestamp: Long) {
        dataStore.edit { it[Keys.LAST_SYNC] = timestamp }
    }

    /** Borra la sesión y las preferencias del usuario al cerrar sesión. */
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private fun writeUser(prefs: androidx.datastore.preferences.core.MutablePreferences, user: User) {
        prefs[Keys.USER_ID] = user.id
        prefs[Keys.NOMBRE] = user.nombre
        prefs[Keys.EMAIL] = user.email
        prefs[Keys.UNIVERSIDAD] = user.universidad
        prefs[Keys.CREATED_AT] = user.createdAt
    }
}
