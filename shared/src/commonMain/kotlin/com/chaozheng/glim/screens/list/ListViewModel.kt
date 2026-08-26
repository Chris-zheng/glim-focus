package com.chaozheng.glim.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chaozheng.glim.data.MuseumObject
import com.chaozheng.glim.data.MuseumRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ListViewModel(museumRepository: MuseumRepository) : ViewModel() {
    val objects: StateFlow<List<MuseumObject>> =
        museumRepository.getObjects()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
