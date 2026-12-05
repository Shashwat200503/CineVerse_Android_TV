package com.cineverse.tv.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "watchlist",
    primaryKeys = ["profileId", "tmdbId", "mediaType"],
    foreignKeys = [ForeignKey(
        entity = ProfileEntity::class,
        parentColumns = ["id"], childColumns = ["profileId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("profileId")]
)
data class WatchlistEntity(
    val profileId: Long,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val overview: String = "",
    val posterPath: String?,
    val backdropPath: String?,
    val rating: Double = 0.0,
    val releaseDate: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "progress",
    primaryKeys = ["profileId", "tmdbId", "mediaType", "season", "episode"],
    foreignKeys = [ForeignKey(
        entity = ProfileEntity::class,
        parentColumns = ["id"], childColumns = ["profileId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("profileId")]
)
data class ProgressEntity(
    val profileId: Long,
    val tmdbId: Int,
    val mediaType: String,
    val season: Int = 0,
    val episode: Int = 0,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis()
)
