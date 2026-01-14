package com.financetracker.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val currency: String = "USD",
    val locale: String = "en_US",
    val biometricEnabled: Boolean = false,
    val darkModeEnabled: Boolean? = null, // null = system default
    val notificationsEnabled: Boolean = true,
    val cloudSyncEnabled: Boolean = true
)
