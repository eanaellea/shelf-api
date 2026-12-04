package dev.anaelleea.shelfapi.domain

/** A picture of a set. */
class SetImage(
    /** The media type, like "image/jpeg". */
    val contentType: String,
    val bytes: ByteArray,
)
