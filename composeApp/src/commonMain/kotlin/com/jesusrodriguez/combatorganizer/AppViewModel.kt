package com.jesusrodriguez.combatorganizer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed class Screen {
    object TestNavigation : Screen()
    object TournamentList : Screen()
    data class Bracket(val tournamentId: String) : Screen()
    data class Referee(val matchId: Int) : Screen()
    data class Audience(val matchId: Int) : Screen()
    data class Results(val divisionId: String) : Screen()
}

data class AppUiState(
    val currentScreen: Screen = Screen.TestNavigation
)

object AppViewModel {

    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    fun navigateToTournamentList() {
        _state.update { it.copy(currentScreen = Screen.TournamentList) }
    }

    fun navigateToBracket(tournamentId: String) {
        _state.update { it.copy(currentScreen = Screen.Bracket(tournamentId)) }
    }

    fun navigateToReferee(matchId: Int) {
        _state.update { it.copy(currentScreen = Screen.Referee(matchId)) }
    }

    fun navigateToAudience(matchId: Int) {
        _state.update { it.copy(currentScreen = Screen.Audience(matchId)) }
    }

    fun navigateToResults(divisionId: String) {
        _state.update { it.copy(currentScreen = Screen.Results(divisionId)) }
    }

    fun navigateToTestNavigation() {
        _state.update { it.copy(currentScreen = Screen.TestNavigation) }
    }
}
