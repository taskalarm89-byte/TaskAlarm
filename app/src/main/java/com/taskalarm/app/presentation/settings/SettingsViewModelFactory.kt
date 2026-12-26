package com.taskalarm.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.taskalarm.app.data.repository.AlarmRepository

// Factory for SettingsViewModel instantiation
class SettingsViewModelFactory(
    private val repository: AlarmRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(repository) as T
    }
}
