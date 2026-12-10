package com.cineverse.tv.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineverse.tv.data.repository.ProfileRepository
import com.cineverse.tv.domain.model.Profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: ProfileRepository
) : ViewModel() {

    /** null = still loading, empty list = no profiles yet. */
    val profiles: StateFlow<List<Profile>?> = repo.profiles
        .map<List<Profile>, List<Profile>?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun select(id: Long) = repo.select(id)

    fun create(name: String, avatarIndex: Int) {
        viewModelScope.launch { repo.create(name, avatarIndex) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repo.delete(id) }
    }
}
