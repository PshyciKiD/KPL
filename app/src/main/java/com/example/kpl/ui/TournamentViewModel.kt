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

            // 2. Adjust Team Standings (Simplified logic)
            // In a real app, you would fetch teams, update wins/losses/points and save back.
            // For now, we follow the user's provided snippet.
        }
    }
}
