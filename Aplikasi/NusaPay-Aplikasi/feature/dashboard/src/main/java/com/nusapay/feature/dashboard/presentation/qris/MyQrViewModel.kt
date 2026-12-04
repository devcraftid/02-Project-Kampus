package com.nusapay.feature.dashboard.presentation.qris

import androidx.lifecycle.ViewModel
import com.nusapay.core.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MyQrViewModel @Inject constructor(
    val userPreferences: UserPreferences
) : ViewModel()
