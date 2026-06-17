package org.iesra.model

abstract class PhotoFile(
    val originalName: String
) {
    abstract val orderKey: String
}
