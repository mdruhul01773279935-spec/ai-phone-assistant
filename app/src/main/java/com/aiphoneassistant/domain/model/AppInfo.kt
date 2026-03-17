package com.aiphoneassistant.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AppInfo(
    val name: String,
    val packageName: String,
    val aliases: List<String> = emptyList(),
    val isSystemApp: Boolean = false
)

@Serializable
data class AppRegistryEntry(
    val package: String,
    val aliases: List<String>
)