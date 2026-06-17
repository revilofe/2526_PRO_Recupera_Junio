package org.iesra.app

import java.nio.file.Path
import org.iesra.io.InputFileReader
import org.iesra.io.ScriptWriter
import org.iesra.model.PhotoTypeStats
import org.iesra.model.ProcessingResult
import org.iesra.service.PhotoProcessor

class PhotoRenamerApp {

    private val inputFileReader = InputFileReader()
    private val photoProcessor = PhotoProcessor()
    private val scriptWriter = ScriptWriter()

    fun run(inputPath: Path) {
        val input = inputFileReader.read(inputPath)
        val result = photoProcessor.process(input)
        val scriptPath = scriptWriter.write(inputPath, input.place, result.commands)

        printSummary(
            place = input.place,
            scriptName = scriptPath.fileName.toString(),
            result = result
        )
    }

    private fun printSummary(
        place: String,
        scriptName: String,
        result: ProcessingResult
    ) {
        println("Procesadas las fotos de $place:")

        if (result.errors.isEmpty()) {
            println("No se han detectado errores de formato.")
        } else {
            println("Errores de formato detectados:")
            result.errors.forEach { error -> println(error.toConsoleLine()) }
        }

        printStats("Réflex", result.reflexStats)
        printStats("Smartphone", result.smartphoneStats)

        println("Generado el script $scriptName con ${result.totalCorrectPhotos} comandos mv.")
    }

    private fun printStats(title: String, stats: PhotoTypeStats) {
        println(title + ":")
        println("=".repeat(title.length + 1))
        println("Fotos leídas: ${stats.read}")
        println("Correctas:    ${stats.correct}")
        println("Errores:      ${stats.errors}")
    }
}
