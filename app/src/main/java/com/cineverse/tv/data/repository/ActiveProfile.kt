package com.cineverse.tv.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Holds the profile chosen on the profile screen. Not persisted: selection happens on every launch. */
@Singleton
class ActiveProfile @Inject constructor() {
    private val _id = MutableStateFlow<Long?>(null)
    val id: StateFlow<Long?> = _id
    fun set(profileId: Long?) { _id.value = profileId }
}
