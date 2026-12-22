package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

data class SavedConversion(
    val id: String,
    val label: String,
    val kind: String,
    val stateId: String? = null,
    val stateName: String? = null,
    val inputValue: Double,
    val fromUnitId: String,
    val fromUnitLabel: String,
    val toUnitId: String,
    val toUnitLabel: String,
    val outputValue: Double,
    val ratePerFromUnit: Double? = null,
    val totalPrice: Double? = null,
    val createdAtMillis: Long
)

data class CustomUnitOverride(
    val stateId: String,
    val unitId: String,
    val toSqFt: Double,
    val districtNote: String = ""
) {
    val key: String get() = "$stateId:$unitId"
}

data class UserPrefs(
    val isDarkTheme: Boolean = false,
    val lastStateId: String = "maharashtra",
    val precision: Int = 4,
    val language: AppLanguage = AppLanguage.EN
)

private val Context.bhumiDataStore: DataStore<Preferences> by preferencesDataStore(name = "bhumiscale_prefs")

class LocalStorageRepository(private val context: Context) {

    private object Keys {
        val IS_DARK = booleanPreferencesKey("is_dark_theme")
        val LAST_STATE_ID = stringPreferencesKey("last_state_id")
        val PRECISION = intPreferencesKey("precision")
        val LANGUAGE = stringPreferencesKey("app_language")
        val SAVED_ENTRIES_JSON = stringPreferencesKey("saved_entries_json_v1")
        val CUSTOM_OVERRIDES_JSON = stringPreferencesKey("custom_unit_overrides_v1")
    }

    val prefsFlow: Flow<UserPrefs> = context.bhumiDataStore.data.map { prefs ->
        val rawPrecision = prefs[Keys.PRECISION] ?: 4
        val validPrecision = if (rawPrecision in listOf(2, 4, 6)) rawPrecision else 4
        UserPrefs(
            isDarkTheme = prefs[Keys.IS_DARK] ?: false,
            lastStateId = prefs[Keys.LAST_STATE_ID] ?: "maharashtra",
            precision = validPrecision,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        )
    }

    val savedEntriesFlow: Flow<List<SavedConversion>> = context.bhumiDataStore.data.map { prefs ->
        decodeEntries(prefs[Keys.SAVED_ENTRIES_JSON])
    }

    val customOverridesFlow: Flow<Map<String, CustomUnitOverride>> = context.bhumiDataStore.data.map { prefs ->
        decodeCustomOverrides(prefs[Keys.CUSTOM_OVERRIDES_JSON])
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.bhumiDataStore.edit { it[Keys.IS_DARK] = isDark }
    }

    suspend fun setLastStateId(stateId: String) {
        context.bhumiDataStore.edit { it[Keys.LAST_STATE_ID] = stateId }
    }

    suspend fun setPrecision(precision: Int) {
        context.bhumiDataStore.edit { it[Keys.PRECISION] = precision }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.bhumiDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveEntries(entries: List<SavedConversion>) {
        val limited = entries.take(50)
        val encoded = encodeEntries(limited)
        context.bhumiDataStore.edit { it[Keys.SAVED_ENTRIES_JSON] = encoded }
    }

    suspend fun saveCustomOverrides(overrides: Map<String, CustomUnitOverride>) {
        val encoded = encodeCustomOverrides(overrides)
        context.bhumiDataStore.edit { it[Keys.CUSTOM_OVERRIDES_JSON] = encoded }
    }

    fun exportEntriesToCsvAndShare(entries: List<SavedConversion>): Boolean {
        return try {
            val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.forLanguageTag("en-IN"))
            val fileDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val sb = StringBuilder()
            sb.appendLine("Date,Label,Category,State,Input,From Unit,Result,To Unit,Rate (INR),Total Value (INR)")
            for (e in entries) {
                val safeDate = csvEscape(dateFmt.format(Date(e.createdAtMillis)))
                val safeLabel = csvEscape(e.label)
                val safeState = csvEscape(e.stateName ?: "Standard")
                val safeFrom = csvEscape(e.fromUnitLabel)
                val safeTo = csvEscape(e.toUnitLabel)
                val resultStr = String.format(Locale.US, "%.6f", e.outputValue).trimEnd('0').trimEnd('.')
                val rateStr = e.ratePerFromUnit?.takeIf { it > 0.0 }?.toString() ?: ""
                val totalStr = e.totalPrice?.takeIf { it > 0.0 }?.roundToLong()?.toString() ?: ""
                sb.appendLine(
                    listOf(
                        safeDate,
                        safeLabel,
                        e.kind,
                        safeState,
                        e.inputValue.toString(),
                        safeFrom,
                        resultStr,
                        safeTo,
                        rateStr,
                        totalStr
                    ).joinToString(",")
                )
            }

            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val csvFile = File(exportsDir, "bhumiscale-saved-$fileDate.csv")
            csvFile.writeText(sb.toString(), Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "BhumiScale Saved Conversions ($fileDate)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export CSV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun csvEscape(value: String): String {
        return "\"${value.replace("\"", "\"\"")}\""
    }

    private fun encodeEntries(entries: List<SavedConversion>): String {
        val arr = JSONArray()
        for (e in entries) {
            val obj = JSONObject().apply {
                put("id", e.id)
                put("label", e.label)
                put("kind", e.kind)
                if (e.stateId != null) put("stateId", e.stateId)
                if (e.stateName != null) put("stateName", e.stateName)
                put("inputValue", e.inputValue)
                put("fromUnitId", e.fromUnitId)
                put("fromUnitLabel", e.fromUnitLabel)
                put("toUnitId", e.toUnitId)
                put("toUnitLabel", e.toUnitLabel)
                put("outputValue", e.outputValue)
                if (e.ratePerFromUnit != null) put("ratePerFromUnit", e.ratePerFromUnit)
                if (e.totalPrice != null) put("totalPrice", e.totalPrice)
                put("createdAtMillis", e.createdAtMillis)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeEntries(raw: String?): List<SavedConversion> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        SavedConversion(
                            id = obj.optString("id"),
                            label = obj.optString("label"),
                            kind = obj.optString("kind", "land"),
                            stateId = if (obj.has("stateId")) obj.optString("stateId") else null,
                            stateName = if (obj.has("stateName")) obj.optString("stateName") else null,
                            inputValue = obj.optDouble("inputValue", 0.0),
                            fromUnitId = obj.optString("fromUnitId"),
                            fromUnitLabel = obj.optString("fromUnitLabel"),
                            toUnitId = obj.optString("toUnitId"),
                            toUnitLabel = obj.optString("toUnitLabel"),
                            outputValue = obj.optDouble("outputValue", 0.0),
                            ratePerFromUnit = if (obj.has("ratePerFromUnit")) obj.optDouble("ratePerFromUnit") else null,
                            totalPrice = if (obj.has("totalPrice")) obj.optDouble("totalPrice") else null,
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeCustomOverrides(overrides: Map<String, CustomUnitOverride>): String {
        val arr = JSONArray()
        overrides.values.forEach { ov ->
            val obj = JSONObject().apply {
                put("stateId", ov.stateId)
                put("unitId", ov.unitId)
                put("toSqFt", ov.toSqFt)
                put("districtNote", ov.districtNote)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeCustomOverrides(raw: String?): Map<String, CustomUnitOverride> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val sId = obj.optString("stateId")
                    val uId = obj.optString("unitId")
                    val sqFt = obj.optDouble("toSqFt", 0.0)
                    if (sId.isNotBlank() && uId.isNotBlank() && sqFt > 0.0 && sqFt.isFinite()) {
                        val ov = CustomUnitOverride(
                            stateId = sId,
                            unitId = uId,
                            toSqFt = sqFt,
                            districtNote = obj.optString("districtNote", "")
                        )
                        put(ov.key, ov)
                    }
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
