package com.teamtintin.tournamentapp

import com.google.gson.annotations.SerializedName

data class TournamentDto(
    val id: Long,
    val name: String,
    val sport: String,
    val format: String,
    val status: String, // "Ouvert", "Complet", "Terminé"
    @SerializedName("participants_count")
    val participantsCount: Int = 0,
    val date: String = "15 Juin 2025",
    val price: String = "50.000 Ar",
    val description: String = "Rejoignez le tournoi le plus attendu de l'année !"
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
    val date: String,
    val status: String, // "À venir", "En direct", "Terminé"
    @SerializedName("home_team")
    val homeTeam: String,
    @SerializedName("away_team")
    val awayTeam: String,
    @SerializedName("home_score")
    val homeScore: String,
    @SerializedName("away_score")
    val awayScore: String,
    val venue: String,
    val photos: List<String> = emptyList()
)

data class PlayerDto(
    val id: Long,
    val name: String,
    val position: String,
    val number: String,
    val goals: Int = 0,
    val yellowCards: Int = 0,
    val matchesPlayed: Int = 0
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
    val role: String, // "admin", "joueur", "equipe"
    val city: String,
    val location: String,
    val country: String,
    val phoneNumber: String,
    val favoriteSport: String,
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
    val role: String, // "admin", "joueur", "equipe"
    val city: String? = null,
    val location: String? = null,
    val country: String? = null,
    val profileImageUri: String? = null,
    val phoneNumber: String? = null,
    val favoriteSport: String? = null
)
