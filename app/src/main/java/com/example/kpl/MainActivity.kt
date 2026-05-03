package com.example.kpl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kpl.data.Team
import com.example.kpl.ui.TournamentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KplApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KplApp(viewModel: TournamentViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Standings", "Matches")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("KPL Tournament Manager") })
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> StandingsScreen(viewModel)
                1 -> MatchesScreen(viewModel)
            }
        }
    }
}

@Composable
fun StandingsScreen(viewModel: TournamentViewModel) {
    val teams by viewModel.teams.collectAsState(initial = emptyList())
    StandingsScreenContent(
        teams = teams,
        onAddTeam = { viewModel.addTeam(it) }
    )
}

@Composable
fun StandingsScreenContent(
    teams: List<Team>,
    onAddTeam: (String) -> Unit = {}
) {
    var teamName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Add Team Input
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = teamName,
                onValueChange = { teamName = it },
                label = { Text("Team Name") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    onAddTeam(teamName)
                    teamName = ""
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Table Header
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text("Team", modifier = Modifier.weight(2f), style = MaterialTheme.typography.titleMedium)
            Text("P", modifier = Modifier.weight(0.5f), style = MaterialTheme.typography.titleMedium)
            Text("W", modifier = Modifier.weight(0.5f), style = MaterialTheme.typography.titleMedium)
            Text("D", modifier = Modifier.weight(0.5f), style = MaterialTheme.typography.titleMedium)
            Text("L", modifier = Modifier.weight(0.5f), style = MaterialTheme.typography.titleMedium)
            Text("Pts", modifier = Modifier.weight(0.7f), style = MaterialTheme.typography.titleMedium)
        }

        HorizontalDivider()

        // Table Data
        LazyColumn {
            items(teams) { team ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Text(team.name, modifier = Modifier.weight(2f))
                    Text(team.matchesPlayed.toString(), modifier = Modifier.weight(0.5f))
                    Text(team.wins.toString(), modifier = Modifier.weight(0.5f))
                    Text(team.draws.toString(), modifier = Modifier.weight(0.5f))
                    Text(team.losses.toString(), modifier = Modifier.weight(0.5f))
                    Text(team.points.toString(), modifier = Modifier.weight(0.7f))
                }
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(viewModel: TournamentViewModel) {
    val matches by viewModel.matches.collectAsState(initial = emptyList())
    val teams by viewModel.teams.collectAsState(initial = emptyList())

    var homeTeamExpanded by remember { mutableStateOf(false) }
    var awayTeamExpanded by remember { mutableStateOf(false) }
    var selectedHomeTeam by remember { mutableStateOf<Team?>(null) }
    var selectedAwayTeam by remember { mutableStateOf<Team?>(null) }
    
    var matchToScore by remember { mutableStateOf<com.example.kpl.data.Match?>(null) }
    var homeScoreInput by remember { mutableStateOf("") }
    var awayScoreInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Create Match", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            // Home Team Dropdown
            ExposedDropdownMenuBox(
                expanded = homeTeamExpanded,
                onExpandedChange = { homeTeamExpanded = it },
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            ) {
                OutlinedTextField(
                    value = selectedHomeTeam?.name ?: "Home Team",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = homeTeamExpanded) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(expanded = homeTeamExpanded, onDismissRequest = { homeTeamExpanded = false }) {
                    teams.forEach { team ->
                        DropdownMenuItem(
                            text = { Text(team.name) },
                            onClick = { selectedHomeTeam = team; homeTeamExpanded = false }
                        )
                    }
                }
            }
            
            // Away Team Dropdown
            ExposedDropdownMenuBox(
                expanded = awayTeamExpanded,
                onExpandedChange = { awayTeamExpanded = it },
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            ) {
                OutlinedTextField(
                    value = selectedAwayTeam?.name ?: "Away Team",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = awayTeamExpanded) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(expanded = awayTeamExpanded, onDismissRequest = { awayTeamExpanded = false }) {
                    teams.forEach { team ->
                        DropdownMenuItem(
                            text = { Text(team.name) },
                            onClick = { selectedAwayTeam = team; awayTeamExpanded = false }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                if (selectedHomeTeam != null && selectedAwayTeam != null && selectedHomeTeam != selectedAwayTeam) {
                    viewModel.addMatch(selectedHomeTeam!!, selectedAwayTeam!!)
                    selectedHomeTeam = null
                    selectedAwayTeam = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Match")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Fixtures & Results", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(matches) { match ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { if (!match.isCompleted) matchToScore = match }
                ) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(match.homeTeamName)
                        if (match.isCompleted) {
                            Text("${match.homeScore} - ${match.awayScore}")
                        } else {
                            Text("vs (Tap to score)")
                        }
                        Text(match.awayTeamName)
                    }
                }
            }
        }
    }

    // Score Entry Dialog
    if (matchToScore != null) {
        AlertDialog(
            onDismissRequest = { matchToScore = null },
            title = { Text("Enter Score") },
            text = {
                Column {
                    Text("${matchToScore!!.homeTeamName} vs ${matchToScore!!.awayTeamName}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        OutlinedTextField(
                            value = homeScoreInput,
                            onValueChange = { homeScoreInput = it },
                            label = { Text("Home") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = awayScoreInput,
                            onValueChange = { awayScoreInput = it },
                            label = { Text("Away") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val hScore = homeScoreInput.toIntOrNull()
                    val aScore = awayScoreInput.toIntOrNull()
                    if (hScore != null && aScore != null) {
                        viewModel.updateMatchResult(matchToScore!!, hScore, aScore)
                        matchToScore = null
                        homeScoreInput = ""
                        awayScoreInput = ""
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { matchToScore = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StandingsPreview() {
    val mockTeams = listOf(
        Team(id = 1, name = "Team A", matchesPlayed = 3, wins = 2, draws = 1, losses = 0, points = 7),
        Team(id = 2, name = "Team B", matchesPlayed = 3, wins = 1, draws = 1, losses = 1, points = 4)
    )
    MaterialTheme {
        Surface {
            StandingsScreenContent(teams = mockTeams)
        }
    }
}
