package org.iesra.cli

import java.nio.file.Files
import java.nio.file.Path

class ArgumentParser {

    fun parse(args: Array<String>): Path {
        require(args.size == 1) {
            "Uso: ./gradlew run --args=\"<fichero-entrada.in>\""
        }

        val inputPath = Path.of(args[0])

        require(Files.exists(inputPath)) {
            "El fichero de entrada no existe: $inputPath"
        }

        require(Files.isRegularFile(inputPath)) {
            "La ruta indicada no es un fichero: $inputPath"
        }

        return inputPath
    }
}
