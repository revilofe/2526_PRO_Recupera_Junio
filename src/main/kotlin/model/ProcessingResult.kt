package org.iesra.model

data class ProcessingResult(
    val commands: List<RenameCommand>,
    val reflexStats: PhotoTypeStats,
    val smartphoneStats: PhotoTypeStats,
    val errors: List<PhotoError>
) {
    val totalCorrectPhotos: Int
        get() = reflexStats.correct + smartphoneStats.correct
}
