package com.cineverse.tv.data.repository

import com.cineverse.tv.data.local.dao.ProfileDao
import com.cineverse.tv.data.local.entity.ProfileEntity
import com.cineverse.tv.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val dao: ProfileDao,
    private val active: ActiveProfile
) {
    val profiles: Flow<List<Profile>> =
        dao.observeAll().map { list -> list.map { Profile(it.id, it.name, it.avatarIndex) } }

    suspend fun create(name: String, avatarIndex: Int = 0): Long =
        dao.insert(ProfileEntity(name = name.trim(), avatarIndex = avatarIndex))

    suspend fun update(id: Long, name: String, avatarIndex: Int) =
        dao.update(id, name.trim(), avatarIndex)

    suspend fun delete(id: Long) {
        dao.deleteById(id)                       // watchlist + progress cascade
        if (active.id.value == id) active.set(null)
    }

    fun select(profileId: Long) = active.set(profileId)
    fun clearSelection() = active.set(null)
}
