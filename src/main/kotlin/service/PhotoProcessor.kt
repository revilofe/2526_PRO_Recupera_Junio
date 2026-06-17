package org.iesra.service

import org.iesra.model.PhotoError
import org.iesra.model.PhotoFile
import org.iesra.model.PhotoFormatException
import org.iesra.model.PhotoTypeStats
import org.iesra.model.ProcessingResult
import org.iesra.model.ReflexPhotoFile
import org.iesra.model.RenameCommand
import org.iesra.model.SmartphonePhotoFile
import org.iesra.model.TripInput

class PhotoProcessor {

    fun process(input: TripInput): ProcessingResult {
        val errors = mutableListOf<PhotoError>()

        val smartphonePhotos = buildValidSmartphonePhotos(input.smartphoneFiles, errors)
        val reflexPhotos = buildValidReflexPhotos(input.reflexFiles, errors)

        val commands = (smartphonePhotos + reflexPhotos)
            .sortedBy { it.orderKey }
            .mapIndexed { index, photo ->
                RenameCommand(
                    source = photo.originalName,
                    target = "${input.place}_${index.toString().padStart(3, '0')}.jpg"
                )
            }

        return ProcessingResult(
            commands = commands,
            reflexStats = PhotoTypeStats(
                read = input.reflexFiles.size,
                correct = reflexPhotos.size,
                errors = input.reflexFiles.size - reflexPhotos.size
            ),
            smartphoneStats = PhotoTypeStats(
                read = input.smartphoneFiles.size,
                correct = smartphonePhotos.size,
                errors = input.smartphoneFiles.size - smartphonePhotos.size
            ),
            errors = errors
        )
    }

    private fun buildValidSmartphonePhotos(
        names: List<String>,
        errors: MutableList<PhotoError>
    ): List<PhotoFile> =
        names.mapNotNull { name -> createSmartphonePhotoOrNull(name, errors) }

    private fun buildValidReflexPhotos(
        names: List<String>,
        errors: MutableList<PhotoError>
    ): List<PhotoFile> =
        names.mapNotNull { name -> createReflexPhotoOrNull(name, errors) }

    private fun createSmartphonePhotoOrNull(
        name: String,
        errors: MutableList<PhotoError>
    ): PhotoFile? =
        try {
            SmartphonePhotoFile(name)
        } catch (exception: PhotoFormatException) {
            errors += PhotoError("Smartphone", name, exception.message.orEmpty())
            null
        }

    private fun createReflexPhotoOrNull(
        name: String,
        errors: MutableList<PhotoError>
    ): PhotoFile? =
        try {
            ReflexPhotoFile(name)
        } catch (exception: PhotoFormatException) {
            errors += PhotoError("Reflex", name, exception.message.orEmpty())
            null
        }
}
