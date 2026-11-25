package com.taskalarm.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.taskalarm.app.data.repository.AlarmRepository

class HomeViewModelFactory(
    private val repository: AlarmRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return HomeViewModel(repository) as T
    }
}