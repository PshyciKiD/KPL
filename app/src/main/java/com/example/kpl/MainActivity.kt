package com.example.kpl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

@Composable
fun MatchesScreen(viewModel: TournamentViewModel) {
    val matches by viewModel.matches.collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Create Match", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Fixtures & Results", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(matches) { match ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(match.homeTeamName)
                        if (match.isCompleted) {
                            Text("${match.homeScore} - ${match.awayScore}")
                        } else {
                            Text("vs")
                        }
                        Text(match.awayTeamName)
                    }
                }
            }
        }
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
