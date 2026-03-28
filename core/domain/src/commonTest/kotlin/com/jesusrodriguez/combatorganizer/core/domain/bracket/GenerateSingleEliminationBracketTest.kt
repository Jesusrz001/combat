package com.jesusrodriguez.combatorganizer.core.domain.bracket

import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GenerateSingleEliminationBracketTest {

    private var idCounter = 0

    private fun createGenerator() = GenerateSingleEliminationBracket(
        idGenerator = { "m${++idCounter}" },
        clock = { 1000L }
    )

    private fun athletes(count: Int) = (1..count).map {
        SeededAthlete("a$it", seed = it, club = "Club${(it % 3) + 1}")
    }

    @Test
    fun generate_1athlete_returnsAutoChampion() {
        val result = createGenerator().generate("d1", athletes(1))
        assertIs<BracketGenerationResult.AutoChampion>(result)
        assertEquals("a1", result.athleteId)
    }

    @Test
    fun generate_2athletes_creates1Match() {
        val result = createGenerator().generate("d1", athletes(2))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        assertEquals(1, result.matches.size)
        assertEquals(1, result.roundCount)
        assertEquals(0, result.byeCount)
    }

    @Test
    fun generate_2athletes_matchIsReady() {
        val result = createGenerator().generate("d1", athletes(2))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        val match = result.matches.single()
        assertEquals(MatchState.READY, match.state)
        assertTrue(match.redAthleteId != null)
        assertTrue(match.blueAthleteId != null)
    }

    @Test
    fun generate_2athletes_finalHasNoNextMatch() {
        val result = createGenerator().generate("d1", athletes(2))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        val match = result.matches.single()
        assertEquals(null, match.nextMatchId)
        assertEquals(null, match.nextMatchSlot)
    }

    @Test
    fun generate_4athletes_creates3Matches() {
        val result = createGenerator().generate("d1", athletes(4))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        assertEquals(3, result.matches.size) // 4-1 = 3
        assertEquals(2, result.roundCount)
        assertEquals(0, result.byeCount)
    }

    @Test
    fun generate_4athletes_correctRoundStructure() {
        val result = createGenerator().generate("d1", athletes(4))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        val round1 = result.matches.filter { it.round == 1 }
        val round2 = result.matches.filter { it.round == 2 }

        assertEquals(2, round1.size)
        assertEquals(1, round2.size)
    }

    @Test
    fun generate_4athletes_round1MatchesLinkToFinal() {
        val result = createGenerator().generate("d1", athletes(4))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        val round1 = result.matches.filter { it.round == 1 }.sortedBy { it.matchNumber }
        val final = result.matches.single { it.round == 2 }

        assertEquals(final.id, round1[0].nextMatchId)
        assertEquals("RED", round1[0].nextMatchSlot)
        assertEquals(final.id, round1[1].nextMatchId)
        assertEquals("BLUE", round1[1].nextMatchSlot)
    }

    @Test
    fun generate_5athletes_creates7MatchesWith3Byes() {
        val result = createGenerator().generate("d1", athletes(5))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        // 8-slot bracket: 7 matches, 3 rounds
        assertEquals(7, result.matches.size)
        assertEquals(3, result.roundCount)
        assertEquals(3, result.byeCount)
    }

    @Test
    fun generate_5athletes_byeMatchesAutoResolved() {
        val result = createGenerator().generate("d1", athletes(5))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        val byeMatches = result.matches.filter { it.state == MatchState.BYE }
        // Each BYE match should have a winner
        byeMatches.filter { it.redAthleteId != null || it.blueAthleteId != null }.forEach {
            assertTrue(it.winnerId != null, "BYE match ${it.id} should have a winner")
        }
    }

    @Test
    fun generate_5athletes_byeWinnersAdvancedToRound2() {
        val result = createGenerator().generate("d1", athletes(5))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        val round2 = result.matches.filter { it.round == 2 }
        // At least some round 2 matches should have athletes filled in from BYE advancement
        val filledSlots = round2.sumOf {
            (if (it.redAthleteId != null) 1 else 0) + (if (it.blueAthleteId != null) 1 else 0) as Int
        }
        assertTrue(filledSlots > 0, "BYE winners should be advanced to round 2")
    }

    @Test
    fun generate_8athletes_creates7Matches() {
        val result = createGenerator().generate("d1", athletes(8))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        assertEquals(7, result.matches.size) // 8-1 = 7
        assertEquals(3, result.roundCount)
        assertEquals(0, result.byeCount)
    }

    @Test
    fun generate_16athletes_creates15Matches() {
        val result = createGenerator().generate("d1", athletes(16))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        assertEquals(15, result.matches.size)
        assertEquals(4, result.roundCount)
    }

    @Test
    fun generate_128athletes_creates127Matches() {
        val result = createGenerator().generate("d1", athletes(128))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        assertEquals(127, result.matches.size)
        assertEquals(7, result.roundCount)
    }

    @Test
    fun generate_3athletes_creates3MatchesWith1Bye() {
        val result = createGenerator().generate("d1", athletes(3))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        // 4-slot bracket: 3 matches, 2 rounds, 1 BYE
        assertEquals(3, result.matches.size)
        assertEquals(2, result.roundCount)
        assertEquals(1, result.byeCount)
    }

    @Test
    fun generate_rejectsEmpty() {
        assertFailsWith<IllegalArgumentException> {
            createGenerator().generate("d1", emptyList())
        }
    }

    @Test
    fun generate_rejectsOver128() {
        assertFailsWith<IllegalArgumentException> {
            createGenerator().generate("d1", athletes(129))
        }
    }

    @Test
    fun generate_allMatchesHaveDivisionId() {
        val result = createGenerator().generate("div-123", athletes(8))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        result.matches.forEach {
            assertEquals("div-123", it.divisionId)
        }
    }

    @Test
    fun generate_allMatchesHaveBracketPosition() {
        val result = createGenerator().generate("d1", athletes(8))
        assertIs<BracketGenerationResult.BracketGenerated>(result)
        result.matches.forEach {
            assertTrue(it.bracketPosition != null, "Match ${it.id} should have bracket position")
            assertTrue(it.bracketPosition!!.startsWith("W-"), "Bracket position should start with W-")
        }
    }

    @Test
    fun generate_matchNumbersSequentialPerRound() {
        val result = createGenerator().generate("d1", athletes(8))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        for (round in 1..3) {
            val matchNumbers = result.matches
                .filter { it.round == round }
                .map { it.matchNumber }
                .sorted()
            assertEquals((1..matchNumbers.size).toList(), matchNumbers)
        }
    }

    @Test
    fun generate_round1AllMatchesReadyOrBye() {
        val result = createGenerator().generate("d1", athletes(8))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        result.matches.filter { it.round == 1 }.forEach {
            assertTrue(
                it.state == MatchState.READY || it.state == MatchState.BYE,
                "Round 1 match should be READY or BYE, was ${it.state}"
            )
        }
    }

    @Test
    fun generate_laterRoundsArePending() {
        val result = createGenerator().generate("d1", athletes(8))
        assertIs<BracketGenerationResult.BracketGenerated>(result)

        result.matches.filter { it.round > 1 }.forEach {
            assertEquals(MatchState.PENDING, it.state,
                "Round ${it.round} match should be PENDING")
        }
    }

    @Test
    fun generate_performance_128athletes_under500ms() {
        val gen = createGenerator()
        val a = athletes(128)
        val start = kotlin.time.TimeSource.Monotonic.markNow()
        gen.generate("d1", a)
        val elapsed = start.elapsedNow()
        assertTrue(elapsed.inWholeMilliseconds < 500,
            "128-athlete bracket took ${elapsed.inWholeMilliseconds}ms, expected <500ms")
    }
}
