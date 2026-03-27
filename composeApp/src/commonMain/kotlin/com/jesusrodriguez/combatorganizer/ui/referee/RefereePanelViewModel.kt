package com.jesusrodriguez.combatorganizer.ui.referee

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.jesusrodriguez.combatorganizer.core.Presenter
import com.jesusrodriguez.combatorganizer.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RefereePanelUiState(
    val matchInfo: String = "Male -73kg Blue | Semi Final | Mat 2",
    val roundInfo: String = "Semi Final — Match 6",
    val redName: String = "Diego Fernandez",
    val redGym: String = "Checkmat",
    val blueName: String = "Mike Chen",
    val blueGym: String = "AOJ",
    val redScore: Score = Score(3, 1, 0),
    val blueScore: Score = Score(0, 0, 0),
    val timeRemaining: Int = 135,
    val configuredDuration: Int = 135,
    val matchState: MatchState = MatchState.RUNNING,
    val history: List<HistoryEntry> = emptyList(),
    val connectedDisplays: Int = 2,
    val matchConfig: MatchConfig = MatchConfig(duration = 135),
    // Dialog visibility
    val showEndMatchDialog: Boolean = false,
    val showSubmissionDialog: Boolean = false,
    val submissionCorner: Corner = Corner.RED,
    val showPreMatchConfig: Boolean = false,
    val showDQDialog: Boolean = false,
) {
    val isRunning: Boolean get() = matchState == MatchState.RUNNING
}

class RefereePanelViewModel(
    componentContext: DefaultComponentContext,
) : Presenter<RefereePanelUiState>(), ComponentContext by componentContext {

    private val viewModelScope = coroutineScope()

    private val _state = MutableStateFlow(RefereePanelUiState())
    override val state: StateFlow<RefereePanelUiState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun addScore(corner: Corner, action: String, points: Int) {
        _state.update { current ->
            val entry = HistoryEntry(
                corner = corner,
                type = if (action == "Advantage") ScoreType.ADVANTAGE else ScoreType.POINTS,
                action = action,
                value = points,
            )
            when (corner) {
                Corner.RED -> {
                    val newScore = if (action == "Advantage") {
                        current.redScore.copy(advantages = current.redScore.advantages + 1)
                    } else {
                        current.redScore.copy(points = current.redScore.points + points)
                    }
                    current.copy(redScore = newScore, history = current.history + entry)
                }
                Corner.BLUE -> {
                    val newScore = if (action == "Advantage") {
                        current.blueScore.copy(advantages = current.blueScore.advantages + 1)
                    } else {
                        current.blueScore.copy(points = current.blueScore.points + points)
                    }
                    current.copy(blueScore = newScore, history = current.history + entry)
                }
            }
        }
    }

    fun addPenalty(corner: Corner) {
        _state.update { current ->
            val entry = HistoryEntry(corner, ScoreType.PENALTY, "Penalty", 0)
            when (corner) {
                Corner.RED -> current.copy(
                    redScore = current.redScore.copy(penalties = current.redScore.penalties + 1),
                    history = current.history + entry,
                )
                Corner.BLUE -> current.copy(
                    blueScore = current.blueScore.copy(penalties = current.blueScore.penalties + 1),
                    history = current.history + entry,
                )
            }
        }
    }

    fun openSubmissionDialog(corner: Corner) {
        _state.update { it.copy(
            matchState = MatchState.PAUSED,
            showSubmissionDialog = true,
            submissionCorner = corner,
        ) }
        timerJob?.cancel()
    }

    fun confirmSubmission() {
        _state.update { it.copy(
            showSubmissionDialog = false,
            matchState = MatchState.PAUSED,
        ) }
    }

    fun dismissSubmissionDialog() {
        _state.update { it.copy(showSubmissionDialog = false) }
    }

    fun openEndMatchDialog() {
        timerJob?.cancel()
        _state.update { it.copy(matchState = MatchState.PAUSED, showEndMatchDialog = true) }
    }

    fun dismissEndMatchDialog() {
        _state.update { it.copy(showEndMatchDialog = false) }
    }

    fun openPreMatchConfig() {
        _state.update { it.copy(showPreMatchConfig = true) }
    }

    fun dismissPreMatchConfig() {
        _state.update { it.copy(showPreMatchConfig = false) }
    }

    fun applyMatchConfig(config: MatchConfig) {
        _state.update { it.copy(
            timeRemaining = config.duration,
            configuredDuration = config.duration,
            matchConfig = config,
            showPreMatchConfig = false,
        ) }
    }

    fun openDQDialog() {
        timerJob?.cancel()
        _state.update { it.copy(matchState = MatchState.PAUSED, showDQDialog = true) }
    }

    fun dismissDQDialog() {
        _state.update { it.copy(showDQDialog = false) }
    }

    fun confirmDQ(corner: Corner) {
        timerJob?.cancel()
        _state.update { it.copy(
            showDQDialog = false,
            matchState = MatchState.PAUSED,
        ) }
    }

    fun confirmEndMatch(winner: Corner, method: WinMethod) {
        timerJob?.cancel()
        _state.update { it.copy(
            showEndMatchDialog = false,
            matchState = MatchState.PAUSED,
        ) }
    }

    fun undo() {
        _state.update { current ->
            val lastEntry = current.history.lastOrNull() ?: return@update current
            val newHistory = current.history.dropLast(1)
            when (lastEntry.corner) {
                Corner.RED -> {
                    val newScore = when (lastEntry.type) {
                        ScoreType.POINTS -> current.redScore.copy(
                            points = (current.redScore.points - lastEntry.value).coerceAtLeast(0)
                        )
                        ScoreType.ADVANTAGE -> current.redScore.copy(
                            advantages = (current.redScore.advantages - 1).coerceAtLeast(0)
                        )
                        ScoreType.PENALTY -> current.redScore.copy(
                            penalties = (current.redScore.penalties - 1).coerceAtLeast(0)
                        )
                    }
                    current.copy(redScore = newScore, history = newHistory)
                }
                Corner.BLUE -> {
                    val newScore = when (lastEntry.type) {
                        ScoreType.POINTS -> current.blueScore.copy(
                            points = (current.blueScore.points - lastEntry.value).coerceAtLeast(0)
                        )
                        ScoreType.ADVANTAGE -> current.blueScore.copy(
                            advantages = (current.blueScore.advantages - 1).coerceAtLeast(0)
                        )
                        ScoreType.PENALTY -> current.blueScore.copy(
                            penalties = (current.blueScore.penalties - 1).coerceAtLeast(0)
                        )
                    }
                    current.copy(blueScore = newScore, history = newHistory)
                }
            }
        }
    }

    fun toggleTimer() {
        val current = _state.value
        if (current.matchState == MatchState.RUNNING) {
            timerJob?.cancel()
            _state.update { it.copy(matchState = MatchState.PAUSED) }
        } else {
            _state.update { it.copy(matchState = MatchState.RUNNING) }
            timerJob = viewModelScope.launch {
                while (_state.value.matchState == MatchState.RUNNING && _state.value.timeRemaining > 0) {
                    delay(1000)
                    _state.update { s ->
                        if (s.matchState == MatchState.RUNNING && s.timeRemaining > 0) {
                            s.copy(timeRemaining = s.timeRemaining - 1)
                        } else {
                            s.copy(matchState = MatchState.PAUSED)
                        }
                    }
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _state.update { it.copy(timeRemaining = it.configuredDuration, matchState = MatchState.PENDING) }
    }

    fun getUndoText(): String {
        val last = _state.value.history.lastOrNull() ?: return "No actions to undo"
        val cornerName = if (last.corner == Corner.RED) "Red" else "Blue"
        val valueText = if (last.value > 0) "+${last.value}" else ""
        return "Last: ${last.action} $valueText $cornerName"
    }
}
