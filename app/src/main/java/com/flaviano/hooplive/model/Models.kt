package com.flaviano.hooplive.model

data class UserProfile(val uid:String="", val displayName:String="", val email:String="", val photoURL:String="", val role:String="viewer", val followedTeamIds:Map<String,Boolean> = emptyMap())
data class Tournament(val id:String="", val name:String="", val logoUrl:String="", val startDate:String="", val endDate:String="", val venue:String="", val format:String="round_robin", val divisions:List<String> = emptyList())
data class Team(val id:String="", val tournamentId:String="", val name:String="", val logoUrl:String="", val coachName:String="", val division:String="", val wins:Int=0, val losses:Int=0, val pointsFor:Int=0, val pointsAgainst:Int=0)
data class Player(val id:String="", val tournamentId:String="", val teamId:String="", val name:String="", val jerseyNumber:Int=0, val position:String="", val heightCm:Int=0, val birthdate:String="", val photoUrl:String="", val stats:PlayerStats=PlayerStats())
data class PlayerStats(val points:Int=0, val rebounds:Int=0, val assists:Int=0, val steals:Int=0, val blocks:Int=0, val turnovers:Int=0, val fouls:Int=0, val gamesPlayed:Int=0)
data class GameSummary(val id:String="", val tournamentId:String="", val teamAId:String="", val teamAName:String="", val teamBId:String="", val teamBName:String="", val date:String="", val time:String="", val venue:String="", val round:String="", val status:String="scheduled")
data class LiveGame(val status:String="scheduled", val quarter:Int=1, val clockSeconds:Int=600, val clockRunning:Boolean=false, val teamAScore:Int=0, val teamBScore:Int=0, val teamAFouls:Int=0, val teamBFouls:Int=0, val teamATimeouts:Int=3, val teamBTimeouts:Int=3, val lastUpdate:Long=0, val lastUpdatedBy:String="")
data class GameEvent(val id:String="", val type:String="score", val teamId:String="", val playerId:String="", val playerName:String="", val points:Int=0, val text:String="", val quarter:Int=1, val clockSeconds:Int=0, val createdAt:Long=0, val createdBy:String="")
