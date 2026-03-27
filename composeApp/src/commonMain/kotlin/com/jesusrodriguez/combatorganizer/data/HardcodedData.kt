package com.jesusrodriguez.combatorganizer.data

import com.jesusrodriguez.combatorganizer.model.*

object HardcodedData {

    val tournaments = listOf(
        Tournament(
            id = "spring-open-bjj",
            name = "Spring Open BJJ Championship",
            date = "March 28, 2026",
            venue = "Downtown Arena",
            athletes = 32,
            divisions = 4,
            status = TournamentStatus.IN_PROGRESS,
        ),
        Tournament(
            id = "regional-judo",
            name = "Regional Judo Cup",
            date = "April 5, 2026",
            venue = "Sports Complex",
            athletes = 16,
            divisions = 2,
            status = TournamentStatus.UPCOMING,
        ),
        Tournament(
            id = "kids-karate",
            name = "Kids Karate Invitational",
            date = "April 12, 2026",
            venue = "Community Center",
            athletes = 24,
            divisions = 6,
            status = TournamentStatus.UPCOMING,
        ),
    )

    val divisions = listOf(
        Division(
            id = "male-73kg-blue",
            name = "Male -73kg Blue",
            rounds = listOf(
                Round(
                    name = "Round 1",
                    matches = listOf(
                        Match(
                            id = 1,
                            redCorner = "Carlos Silva",
                            redGym = "Gracie Barra",
                            blueCorner = "James Park",
                            blueGym = "10th Planet",
                            status = MatchStatus.COMPLETED,
                            redScore = "7pts (3 adv)",
                            blueScore = "4pts (1 adv)",
                            winner = Corner.RED,
                        ),
                        Match(
                            id = 2,
                            redCorner = "Rafael Costa",
                            redGym = "Alliance",
                            blueCorner = "Tom Wilson",
                            blueGym = "Atos",
                            status = MatchStatus.COMPLETED,
                            redScore = "2pts",
                            blueScore = "2pts (1 adv)",
                            winner = Corner.BLUE,
                            note = "Won by advantages",
                        ),
                        Match(
                            id = 3,
                            redCorner = "Diego Fernandez",
                            redGym = "Checkmat",
                            blueCorner = "Mike Chen",
                            blueGym = "AOJ",
                            status = MatchStatus.IN_PROGRESS,
                            redScore = "3pts",
                            blueScore = "0pts",
                            timeRemaining = "02:15",
                        ),
                        Match(
                            id = 4,
                            redCorner = "BYE",
                            blueCorner = "Lucas Oliveira",
                            blueGym = "Cicero Costha",
                            status = MatchStatus.BYE,
                            note = "Auto-advance",
                        ),
                    ),
                ),
                Round(
                    name = "Semi Finals",
                    matches = listOf(
                        Match(
                            id = 5,
                            redCorner = "Carlos Silva",
                            redGym = "Gracie Barra",
                            blueCorner = "Tom Wilson",
                            blueGym = "Atos",
                            status = MatchStatus.PENDING,
                        ),
                        Match(
                            id = 6,
                            redCorner = "Winner Match 3",
                            blueCorner = "Lucas Oliveira",
                            blueGym = "Cicero Costha",
                            status = MatchStatus.WAITING,
                            note = "Awaiting Match 3",
                        ),
                    ),
                ),
                Round(
                    name = "Final",
                    matches = listOf(
                        Match(
                            id = 7,
                            redCorner = "Winner Match 5",
                            blueCorner = "Winner Match 6",
                            status = MatchStatus.WAITING,
                        ),
                    ),
                ),
            ),
        ),
        Division(
            id = "male-85kg-purple",
            name = "Male -85kg Purple",
            rounds = listOf(
                Round(name = "Round 1", matches = emptyList()),
            ),
        ),
        Division(
            id = "female-60kg-blue",
            name = "Female -60kg Blue",
            rounds = listOf(
                Round(name = "Round 1", matches = emptyList()),
            ),
        ),
        Division(
            id = "male-open-black",
            name = "Male Open Black",
            rounds = listOf(
                Round(name = "Round 1", matches = emptyList()),
            ),
        ),
    )

    val results = listOf(
        DivisionResult(place = 1, name = "Carlos Silva", club = "Gracie Barra", medal = Medal.GOLD),
        DivisionResult(place = 2, name = "Lucas Oliveira", club = "Cicero Costha", medal = Medal.SILVER),
        DivisionResult(place = 3, name = "Tom Wilson", club = "Atos", medal = Medal.BRONZE),
        DivisionResult(place = 4, name = "Diego Fernandez", club = "Checkmat"),
        DivisionResult(place = 5, name = "James Park", club = "10th Planet"),
        DivisionResult(place = 6, name = "Rafael Costa", club = "Alliance"),
        DivisionResult(place = 7, name = "Mike Chen", club = "AOJ"),
    )
}
