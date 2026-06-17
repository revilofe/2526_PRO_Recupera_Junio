package org.iesra.model

data class PhotoError(
    val type: String,
    val fileName: String,
    val message: String
) {
    fun toConsoleLine(): String = "- $type: $fileName -> $message"
}
