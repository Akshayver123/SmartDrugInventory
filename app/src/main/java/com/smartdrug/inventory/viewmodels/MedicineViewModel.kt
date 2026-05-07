package com.smartdrug.inventory.viewmodels

import androidx.lifecycle.*
import com.smartdrug.inventory.models.Medicine
import com.smartdrug.inventory.repository.DashboardStats
import com.smartdrug.inventory.repository.FirebaseRepository
import kotlinx.coroutines.launch

class MedicineViewModel : ViewModel() {

    private val repository = FirebaseRepository()

    // ── Live Inventory ────────────────────────────────────────────────────────
    val medicines: LiveData<List<Medicine>> =
        repository.getMedicinesFlow().asLiveData()

    val activeAlerts = repository.getActiveAlertsFlow().asLiveData()

    // ── Operation result (true = success) ─────────────────────────────────────
    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult

    // ── Dashboard Stats ────────────────────────────────────────────────────────
    private val _dashboardStats = MutableLiveData<DashboardStats>()
    val dashboardStats: LiveData<DashboardStats> = _dashboardStats

    // ── Analytics ─────────────────────────────────────────────────────────────
    private val _analyticsData = MutableLiveData<com.smartdrug.inventory.repository.AnalyticsData>()
    val analyticsData = _analyticsData

    // ── Search ─────────────────────────────────────────────────────────────────
    private val _searchResults = MutableLiveData<List<Medicine>>()
    val searchResults: LiveData<List<Medicine>> = _searchResults

    // ── Single medicine fetch ──────────────────────────────────────────────────
    private val _selectedMedicine = MutableLiveData<Medicine?>()

    fun getMedicineById(id: String): LiveData<Medicine?> {
        viewModelScope.launch {
            try {
                _selectedMedicine.value = repository.getMedicineById(id)
            } catch (e: Exception) {
                _selectedMedicine.value = null
            }
        }
        return _selectedMedicine
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────
    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch {
            try {
                repository.addMedicine(medicine)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            try {
                repository.updateMedicine(medicine)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun deleteMedicine(medicineId: String) {
        viewModelScope.launch {
            try {
                repository.deleteMedicine(medicineId)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun searchMedicines(query: String) {
        viewModelScope.launch {
            try {
                _searchResults.value = repository.searchMedicines(query)
            } catch (e: Exception) {
                _searchResults.value = emptyList()
            }
        }
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            try {
                _dashboardStats.value = repository.getDashboardStats()
            } catch (e: Exception) { /* handle */ }
        }
    }

    fun loadAnalyticsData() {
        viewModelScope.launch {
            try {
                _analyticsData.value = repository.getAnalyticsData()
            } catch (e: Exception) { /* handle */ }
        }
    }

    fun dismissAlert(alertId: String) {
        viewModelScope.launch {
            try {
                repository.dismissAlert(alertId)
            } catch (e: Exception) { /* handle */ }
        }
    }
}
