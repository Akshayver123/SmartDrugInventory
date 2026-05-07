package com.smartdrug.inventory.viewmodels

import androidx.lifecycle.*
import com.google.firebase.auth.FirebaseAuth
import com.smartdrug.inventory.models.Medicine
import com.smartdrug.inventory.models.UserProfile
import com.smartdrug.inventory.repository.FirebaseRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _profile = MutableLiveData<UserProfile?>()
    val profile: LiveData<UserProfile?> = _profile

    private val _saveResult = MutableLiveData<Boolean>()
    val saveResult: LiveData<Boolean> = _saveResult

    fun loadProfile() {
        viewModelScope.launch {
            try {
                _profile.value = repository.getUserProfile()
            } catch (e: Exception) {
                _profile.value = null
            }
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            try {
                repository.saveUserProfile(profile)
                _saveResult.value = true
                _profile.value = profile
            } catch (e: Exception) {
                _saveResult.value = false
            }
        }
    }

    fun updateNotificationSettings(
        expiryDays: Int,
        lowStock: Boolean,
        outOfStock: Boolean,
        pushNotifications: Boolean,
        vendorOrders: Boolean,
        orderDelays: Boolean,
        dailyDigest: Boolean,
        weeklyReport: Boolean
    ) {
        viewModelScope.launch {
            try {
                repository.updateNotificationSettings(
                    expiryDays = expiryDays,
                    lowStock = lowStock,
                    outOfStock = outOfStock,
                    pushNotifications = pushNotifications,
                    vendorOrders = vendorOrders,
                    orderDelays = orderDelays,
                    dailyDigest = dailyDigest,
                    weeklyReport = weeklyReport
                )
                
                // Reload profile to reflect changes
                loadProfile()
            } catch (e: Exception) { /* handle */ }
        }
    }

    suspend fun getMedicinesForExport(): List<Medicine> {
        return try {
            repository.searchMedicines("") // Get all medicines
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun logout() {
        auth.signOut()
    }

    fun getCurrentUserEmail() = auth.currentUser?.email ?: ""
    fun getCurrentUserId() = auth.currentUser?.uid ?: ""
}
