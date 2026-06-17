package org.iesra.io

import java.nio.file.Path
import kotlin.io.path.readLines
import org.iesra.model.TripInput

class InputFileReader {

    fun read(inputPath: Path): TripInput {
        val lines = inputPath.readLines()

        require(lines.size == EXPECTED_LINES) {
            "El fichero debe tener exactamente tres líneas."
        }

        val place = lines[0].trim()
        require(place.isNotEmpty() && !place.contains(" ")) {
            "El lugar debe ser una palabra no vacía."
        }

        return TripInput(
            place = place,
            smartphoneFiles = splitPhotoLine(lines[1]),
            reflexFiles = splitPhotoLine(lines[2])
        )
    }

    private fun splitPhotoLine(line: String): List<String> =
        line.trim()
            .split(Regex("""\s+"""))
            .filter { it.isNotBlank() }

    companion object {
        private const val EXPECTED_LINES = 3
    }
}
