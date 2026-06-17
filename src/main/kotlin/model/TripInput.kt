package org.iesra.model

data class TripInput(
    val place: String,
    val smartphoneFiles: List<String>,
    val reflexFiles: List<String>
)
