package com.example.kpl.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kpl.data.KplDatabase
import com.example.kpl.data.Match
import com.example.kpl.data.Team
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TournamentViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KplDatabase.getDatabase(application).tournamentDao()

    val teams: Flow<List<Team>> = dao.getAllTeams()
    val matches: Flow<List<Match>> = dao.getAllMatches()

    fun addTeam(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                dao.insertTeam(Team(name = name))
            }
        }
    }

    fun addMatch(homeTeam: Team, awayTeam: Team) {
        viewModelScope.launch {
            dao.insertMatch(
                Match(
                    homeTeamId = homeTeam.id,
                    awayTeamId = awayTeam.id,
                    homeTeamName = homeTeam.name,
                    awayTeamName = awayTeam.name
                )
            )
        }
    }

    fun updateMatchResult(match: Match, homeScore: Int, awayScore: Int) {
        viewModelScope.launch {
            // 1. Update Match status
            val updatedMatch = match.copy(homeScore = homeScore, awayScore = awayScore, isCompleted = true)
            dao.updateMatch(updatedMatch)

            // 2. Adjust Team Standings
            val homeTeam = dao.getTeamById(match.homeTeamId)
            val awayTeam = dao.getTeamById(match.awayTeamId)

            if (homeTeam != null && awayTeam != null) {
                var hWins = homeTeam.wins
                var hDraws = homeTeam.draws
                var hLosses = homeTeam.losses
                var hPoints = homeTeam.points

                var aWins = awayTeam.wins
                var aDraws = awayTeam.draws
                var aLosses = awayTeam.losses
                var aPoints = awayTeam.points

                if (homeScore > awayScore) {
                    hWins++
                    hPoints += 3
                    aLosses++
                } else if (homeScore < awayScore) {
                    aWins++
                    aPoints += 3
                    hLosses++
                } else {
                    hDraws++
                    hPoints += 1
                    aDraws++
                    aPoints += 1
                }

                val updatedHome = homeTeam.copy(
                    matchesPlayed = homeTeam.matchesPlayed + 1,
                    wins = hWins, draws = hDraws, losses = hLosses, points = hPoints
                )
                val updatedAway = awayTeam.copy(
                    matchesPlayed = awayTeam.matchesPlayed + 1,
                    wins = aWins, draws = aDraws, losses = aLosses, points = aPoints
                )

                dao.updateTeam(updatedHome)
                dao.updateTeam(updatedAway)
            }
        }
    }
}
