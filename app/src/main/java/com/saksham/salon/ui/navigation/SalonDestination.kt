package com.saksham.salon.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface SalonDestination {
    @Serializable
    data object Home : SalonDestination

    @Serializable
    data object Services : SalonDestination

    @Serializable
    data object About : SalonDestination

    @Serializable
    data object Gallery : SalonDestination

    @Serializable
    data class Booking(val preselectedService: String? = null) : SalonDestination

    @Serializable
    data object Contact : SalonDestination
}
