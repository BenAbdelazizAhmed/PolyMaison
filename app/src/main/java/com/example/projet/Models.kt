package com.example.polyhome

data class UserCredentials(
    val login: String,
    val password: String
)

data class AuthResponse(
    val token: String
)

data class House(
    val houseId: Int,
    val owner: Boolean
)

data class Device(
    val id: String,
    val type: String,
    val availableCommands: List<String>,
    val opening: Int? = null,
    val power: Int? = null
)

data class DevicesResponse(
    val devices: List<Device>
)

data class CommandRequest(
    val command: String
)

data class UserAccessRequest(
    val userLogin: String
)
