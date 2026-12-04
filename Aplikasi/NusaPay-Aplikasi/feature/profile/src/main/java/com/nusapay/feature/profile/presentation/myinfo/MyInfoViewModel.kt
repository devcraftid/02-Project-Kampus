package com.nusapay.feature.profile.presentation.myinfo

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MyInfoViewModel @Inject constructor() : ViewModel() {

    // Financial States (Kosong)
    private val _mutasiRekening = MutableStateFlow<List<Any>>(emptyList())
    val mutasiRekening: StateFlow<List<Any>> = _mutasiRekening.asStateFlow()

    private val _statementAkun = MutableStateFlow<List<Any>>(emptyList())
    val statementAkun: StateFlow<List<Any>> = _statementAkun.asStateFlow()

    // Security States (Kosong)
    private val _riwayatLogin = MutableStateFlow<List<Any>>(emptyList())
    val riwayatLogin: StateFlow<List<Any>> = _riwayatLogin.asStateFlow()

    private val _riwayatPerangkat = MutableStateFlow<List<Any>>(emptyList())
    val riwayatPerangkat: StateFlow<List<Any>> = _riwayatPerangkat.asStateFlow()

    private val _riwayatKeamanan = MutableStateFlow<List<Any>>(emptyList())
    val riwayatKeamanan: StateFlow<List<Any>> = _riwayatKeamanan.asStateFlow()

    // Account Status States (Kosong)
    private val _riwayatKyc = MutableStateFlow<List<Any>>(emptyList())
    val riwayatKyc: StateFlow<List<Any>> = _riwayatKyc.asStateFlow()

    private val _riwayatReferral = MutableStateFlow<List<Any>>(emptyList())
    val riwayatReferral: StateFlow<List<Any>> = _riwayatReferral.asStateFlow()

    private val _riwayatReward = MutableStateFlow<List<Any>>(emptyList())
    val riwayatReward: StateFlow<List<Any>> = _riwayatReward.asStateFlow()

}
