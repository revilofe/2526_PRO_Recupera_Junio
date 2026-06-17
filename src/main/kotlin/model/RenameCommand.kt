package org.iesra.model

data class RenameCommand(
    val source: String,
    val target: String
) {
    fun toScriptLine(): String = "mv $source $target"
}
