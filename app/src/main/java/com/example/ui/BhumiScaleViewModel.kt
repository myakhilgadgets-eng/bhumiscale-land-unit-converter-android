package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.ConverterTab
import com.example.data.CustomUnitOverride
import com.example.data.LandUnitsData
import com.example.data.LocalStorageRepository
import com.example.data.SavedConversion
import com.example.utils.ReportExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ReloadRequest(
    val token: Long,
    val entry: SavedConversion
)

data class BhumiUiState(
    val activeTab: ConverterTab = ConverterTab.LAND,
    val isDarkTheme: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val stateId: String = "maharashtra",
    val precision: Int = 4,
    val savedEntries: List<SavedConversion> = emptyList(),
    val customOverrides: Map<String, CustomUnitOverride> = emptyMap(),
    val drawerOpen: Boolean = false,
    val customRatioOpen: Boolean = false,
    val showSplash: Boolean = true,
    val aboutOpen: Boolean = false,
    val reloadRequest: ReloadRequest? = null,
    val toastMessage: String? = null
)

class BhumiScaleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalStorageRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(BhumiUiState())
    val uiState: StateFlow<BhumiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.prefsFlow.collect { prefs ->
                _uiState.update { current ->
                    current.copy(
                        isDarkTheme = prefs.isDarkTheme,
                        language = prefs.language,
                        stateId = LandUnitsData.getStateById(prefs.lastStateId).id,
                        precision = prefs.precision
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.savedEntriesFlow.collect { entries ->
                _uiState.update { it.copy(savedEntries = entries) }
            }
        }
        viewModelScope.launch {
            repository.customOverridesFlow.collect { overrides ->
                _uiState.update { it.copy(customOverrides = overrides) }
            }
        }
    }

    fun selectTab(tab: ConverterTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleTheme() {
        val next = !_uiState.value.isDarkTheme
        _uiState.update { it.copy(isDarkTheme = next) }
        viewModelScope.launch {
            repository.setDarkTheme(next)
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        _uiState.update { it.copy(language = next) }
        viewModelScope.launch {
            repository.setLanguage(next)
        }
    }

    fun selectState(stateId: String) {
        val valid = LandUnitsData.getStateById(stateId).id
        _uiState.update { it.copy(stateId = valid) }
        viewModelScope.launch {
            repository.setLastStateId(valid)
        }
    }

    fun setPrecision(precision: Int) {
        if (precision !in listOf(2, 4, 6)) return
        _uiState.update { it.copy(precision = precision) }
        viewModelScope.launch {
            repository.setPrecision(precision)
        }
    }

    fun setDrawerOpen(open: Boolean) {
        _uiState.update { it.copy(drawerOpen = open) }
    }

    fun setCustomRatioOpen(open: Boolean) {
        _uiState.update { it.copy(customRatioOpen = open) }
    }

    fun setAboutOpen(open: Boolean) {
        _uiState.update { it.copy(aboutOpen = open) }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun reloadEntry(entry: SavedConversion, confirmationMessage: String) {
        val targetTab = ConverterTab.entries.find { it.id == entry.kind } ?: ConverterTab.LAND
        val nextStateId = if (targetTab == ConverterTab.LAND && !entry.stateId.isNullOrBlank()) {
            LandUnitsData.getStateById(entry.stateId).id
        } else {
            _uiState.value.stateId
        }
        _uiState.update {
            it.copy(
                activeTab = targetTab,
                stateId = nextStateId,
                drawerOpen = false,
                reloadRequest = ReloadRequest(
                    token = System.nanoTime(),
                    entry = entry
                ),
                toastMessage = confirmationMessage
            )
        }
        if (targetTab == ConverterTab.LAND && !entry.stateId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.setLastStateId(nextStateId)
            }
        }
    }

    fun consumeReloadRequest() {
        _uiState.update { it.copy(reloadRequest = null) }
    }

    fun clearToastMessage() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToastMessage(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun saveEntry(
        label: String,
        kind: String,
        stateId: String? = null,
        stateName: String? = null,
        inputValue: Double,
        fromUnitId: String,
        fromUnitLabel: String,
        toUnitId: String,
        toUnitLabel: String,
        outputValue: Double,
        ratePerFromUnit: Double? = null,
        totalPrice: Double? = null
    ) {
        val newEntry = SavedConversion(
            id = UUID.randomUUID().toString(),
            label = label,
            kind = kind,
            stateId = stateId,
            stateName = stateName,
            inputValue = inputValue,
            fromUnitId = fromUnitId,
            fromUnitLabel = fromUnitLabel,
            toUnitId = toUnitId,
            toUnitLabel = toUnitLabel,
            outputValue = outputValue,
            ratePerFromUnit = ratePerFromUnit,
            totalPrice = totalPrice,
            createdAtMillis = System.currentTimeMillis()
        )
        val updated = (listOf(newEntry) + _uiState.value.savedEntries).take(50)
        _uiState.update { it.copy(savedEntries = updated) }
        viewModelScope.launch {
            repository.saveEntries(updated)
        }
    }

    fun updateSavedEntry(id: String, newLabel: String, newRatePerFromUnit: Double?, confirmationMessage: String) {
        val updated = _uiState.value.savedEntries.map { entry ->
            if (entry.id != id) {
                entry
            } else {
                val recomputedTotal = if (newRatePerFromUnit != null && newRatePerFromUnit > 0.0) {
                    newRatePerFromUnit * entry.inputValue
                } else {
                    null
                }
                entry.copy(
                    label = newLabel,
                    ratePerFromUnit = newRatePerFromUnit,
                    totalPrice = recomputedTotal
                )
            }
        }
        _uiState.update { it.copy(savedEntries = updated, toastMessage = confirmationMessage) }
        viewModelScope.launch {
            repository.saveEntries(updated)
        }
    }

    fun saveCustomOverride(
        stateId: String,
        unitId: String,
        toSqFt: Double,
        districtNote: String,
        confirmationMessage: String
    ) {
        if (toSqFt <= 0.0 || !toSqFt.isFinite()) return
        val ov = CustomUnitOverride(
            stateId = stateId,
            unitId = unitId,
            toSqFt = toSqFt,
            districtNote = districtNote
        )
        val updated = _uiState.value.customOverrides + (ov.key to ov)
        _uiState.update { it.copy(customOverrides = updated, toastMessage = confirmationMessage) }
        viewModelScope.launch {
            repository.saveCustomOverrides(updated)
        }
    }

    fun removeCustomOverride(stateId: String, unitId: String) {
        val key = "$stateId:$unitId"
        val updated = _uiState.value.customOverrides - key
        _uiState.update { it.copy(customOverrides = updated) }
        viewModelScope.launch {
            repository.saveCustomOverrides(updated)
        }
    }

    fun resetStateOverrides(stateId: String) {
        val updated = _uiState.value.customOverrides.filterValues { it.stateId != stateId }
        _uiState.update { it.copy(customOverrides = updated) }
        viewModelScope.launch {
            repository.saveCustomOverrides(updated)
        }
    }

    fun deleteEntry(id: String) {
        val updated = _uiState.value.savedEntries.filterNot { it.id == id }
        _uiState.update { it.copy(savedEntries = updated) }
        viewModelScope.launch {
            repository.saveEntries(updated)
        }
    }

    fun clearAllEntries() {
        _uiState.update { it.copy(savedEntries = emptyList()) }
        viewModelScope.launch {
            repository.saveEntries(emptyList())
        }
    }

    fun exportEntriesToCsv(): Boolean {
        val entries = _uiState.value.savedEntries
        if (entries.isEmpty()) return false
        return repository.exportEntriesToCsvAndShare(entries)
    }

    fun exportEntriesToPdf(): Boolean {
        val entries = _uiState.value.savedEntries
        if (entries.isEmpty()) return false
        return ReportExporter.exportSavedEntriesPdf(getApplication(), entries)
    }
}
