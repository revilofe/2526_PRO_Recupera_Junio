package org.iesra.io

import java.nio.file.Path
import kotlin.io.path.writeText
import org.iesra.model.RenameCommand

class ScriptWriter {

    fun write(inputPath: Path, place: String, commands: List<RenameCommand>): Path {
        val outputDirectory = inputPath.parent ?: Path.of(".")
        val outputPath = outputDirectory.resolve("$place.sh")
        val content = commands.joinToString(separator = "\n") { it.toScriptLine() } + "\n"

        outputPath.writeText(content)

        return outputPath
    }
}
