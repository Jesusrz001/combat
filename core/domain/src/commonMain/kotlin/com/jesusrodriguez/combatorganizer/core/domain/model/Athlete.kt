package com.jesusrodriguez.combatorganizer.core.domain.model

data class Athlete(
    val id: String,
    val firstName: String,
    val lastName: String,
    val club: String = "",
    val weightKg: Double? = null,
    val beltRank: BeltRank = BeltRank.WHITE,
    val birthDate: String? = null,
    val gender: Gender = Gender.MALE,
    val createdAt: Long,
    val updatedAt: Long
) {
    val fullName: String get() = "$firstName $lastName"
}
