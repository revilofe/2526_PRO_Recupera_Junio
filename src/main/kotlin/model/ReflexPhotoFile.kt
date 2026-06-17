package org.iesra.model

import java.time.LocalDateTime

class ReflexPhotoFile(originalName: String) : PhotoFile(originalName) {

    override val orderKey: String = buildOrderKey(originalName)

    private fun buildOrderKey(name: String): String {
        val result = REGEX.matchEntire(name)
            ?: throw PhotoFormatException("formato incorrecto.")

        val day = result.groupValues[1]
        val month = result.groupValues[2]
        val year = "20${result.groupValues[3]}"
        val hour = result.groupValues[4]
        val minute = result.groupValues[5]
        val second = result.groupValues[6]

        validateDate(year.toInt(), month.toInt(), day.toInt())
        validateTime(hour.toInt(), minute.toInt(), second.toInt())

        return "$year$month$day$hour$minute$second"
    }

    private fun validateDate(year: Int, month: Int, day: Int) {
        try {
            LocalDateTime.of(year, month, day, 0, 0, 0)
        } catch (_: RuntimeException) {
            throw PhotoFormatException("fecha inválida.")
        }
    }

    private fun validateTime(hour: Int, minute: Int, second: Int) {
        try {
            LocalDateTime.of(2000, 1, 1, hour, minute, second)
        } catch (_: RuntimeException) {
            throw PhotoFormatException("hora inválida.")
        }
    }

    companion object {
        private val REGEX = Regex("""P(\d{2})(\d{2})(\d{2})_(\d{2})(\d{2})(\d{2})\.jpg""")
    }
}
