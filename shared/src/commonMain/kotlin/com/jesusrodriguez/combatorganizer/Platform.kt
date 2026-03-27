package com.jesusrodriguez.combatorganizer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform