package com.jesusrodriguez.combatorganizer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.jesusrodriguez.combatorganizer.core.ui.design.CombatBracketTheme
import com.jesusrodriguez.combatorganizer.ui.audience.AudienceDisplayScreen
import com.jesusrodriguez.combatorganizer.ui.bracket.BracketViewScreen
import com.jesusrodriguez.combatorganizer.ui.navigation.TestNavigationScreen
import com.jesusrodriguez.combatorganizer.ui.referee.RefereePanelScreen
import com.jesusrodriguez.combatorganizer.ui.referee.RefereePanelViewModel
import com.jesusrodriguez.combatorganizer.ui.results.DivisionResultsScreen
import com.jesusrodriguez.combatorganizer.ui.tournament.TournamentSelectorScreen

@Composable
fun App(componentContext: DefaultComponentContext = DefaultComponentContext(LifecycleRegistry())) {
    val appState by AppViewModel.state.collectAsState()

    CombatBracketTheme {
        when (val screen = appState.currentScreen) {
            Screen.TestNavigation -> TestNavigationScreen(
                onTournamentSelector = { AppViewModel.navigateToTournamentList() },
                onBracketView = { AppViewModel.navigateToBracket("spring-open-bjj") },
                onRefereePanel = { AppViewModel.navigateToReferee(3) },
                onAudienceDisplay = { AppViewModel.navigateToAudience(3) },
                onDivisionResults = { AppViewModel.navigateToResults("male-73kg-blue") },
            )

            Screen.TournamentList -> TournamentSelectorScreen(
                onTournamentClick = { id -> AppViewModel.navigateToBracket(id) },
            )

            is Screen.Bracket -> BracketViewScreen(
                tournamentId = screen.tournamentId,
                onBack = { AppViewModel.navigateToTestNavigation() },
                onMatchClick = { matchId -> AppViewModel.navigateToReferee(matchId) },
                onAudienceClick = { matchId -> AppViewModel.navigateToAudience(matchId) },
                onResultsClick = { divisionId -> AppViewModel.navigateToResults(divisionId) },
            )

            is Screen.Referee -> {
                val refereeViewModel = remember(screen.matchId, componentContext) {
                    RefereePanelViewModel(componentContext)
                }
                RefereePanelScreen(
                    viewModel = refereeViewModel,
                    matchId = screen.matchId,
                    onBack = { AppViewModel.navigateToTestNavigation() },
                )
            }

            is Screen.Audience -> AudienceDisplayScreen(
                matchId = screen.matchId,
                onBack = { AppViewModel.navigateToTestNavigation() },
            )

            is Screen.Results -> DivisionResultsScreen(
                divisionId = screen.divisionId,
                onBack = { AppViewModel.navigateToTestNavigation() },
            )
        }
    }
}
