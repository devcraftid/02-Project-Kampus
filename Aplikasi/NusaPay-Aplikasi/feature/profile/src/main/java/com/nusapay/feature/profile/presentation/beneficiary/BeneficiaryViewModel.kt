package com.nusapay.feature.profile.presentation.beneficiary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.core.database.BeneficiaryDao
import com.nusapay.core.database.BeneficiaryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BeneficiaryViewModel @Inject constructor(
    private val beneficiaryDao: BeneficiaryDao
) : ViewModel() {

    val beneficiaries: StateFlow<List<BeneficiaryEntity>> = beneficiaryDao.getAllBeneficiaries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addBeneficiary(name: String, phone: String) {
        viewModelScope.launch {
            beneficiaryDao.insertBeneficiary(BeneficiaryEntity(name = name, phone = phone))
        }
    }

    fun deleteBeneficiary(id: Int) {
        viewModelScope.launch {
            beneficiaryDao.deleteBeneficiary(id)
        }
    }
}
