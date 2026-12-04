package dev.anaelleea.shelfapi.domain

/** An invited user, who owns one shelf. */
data class User(
    val id: Long,

    /** The Firebase Authentication UID: the subject of the user's ID tokens. */
    val firebaseUid: String,

    /** Chosen by the admin; used in public shelf URLs, e.g. /api/shelves/{handle}/lego-sets. */
    val handle: String,
)
