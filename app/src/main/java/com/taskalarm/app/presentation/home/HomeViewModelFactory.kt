package com.taskalarm.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.taskalarm.app.data.remote.AlarmRealtimeManager
import com.taskalarm.app.data.repository.AlarmRepository

// Factory for instantiating HomeViewModel with repository dependencies
class HomeViewModelFactory(
    private val repository: AlarmRepository,
    private val realtimeManager: AlarmRealtimeManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(repository, realtimeManager) as T
    }
}
