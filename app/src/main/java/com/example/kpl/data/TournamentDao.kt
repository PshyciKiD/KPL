package com.example.kpl.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    // Teams
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: Team)

    @Query("SELECT * FROM teams ORDER BY points DESC, wins DESC")
    fun getAllTeams(): Flow<List<Team>>

    @Query("SELECT * FROM teams WHERE id = :id")
    suspend fun getTeamById(id: Int): Team?

    @Update
    suspend fun updateTeam(team: Team)

    // Matches
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: Match)

    @Query("SELECT * FROM matches")
    fun getAllMatches(): Flow<List<Match>>

    @Update
    suspend fun updateMatch(match: Match)
}
