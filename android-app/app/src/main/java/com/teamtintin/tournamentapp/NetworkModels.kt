package com.teamtintin.tournamentapp

import com.google.gson.annotations.SerializedName

data class TournamentDto(
    val id: Long,
    val name: String,
    val sport: String,
    val format: String,
    val status: String,
    @SerializedName("participants_count")
    val participantsCount: Int = 0,
    val date: String = "15 Juin 2025",
    val price: String = "50€"
)

data class TeamStanding(
    val rank: Int,
    val name: String,
    val points: Int,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int
)

data class MatchDto(
    val id: Long,
    @SerializedName("home_score")
    val homeScore: Int,
    @SerializedName("away_score")
    val awayScore: Int,
    val status: String
)

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("device_name")
    val deviceName: String = "android_device"
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    @SerializedName("device_name")
    val deviceName: String = "android_device"
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val role: String // "joueur", "organisateur", "arbitre"
)
