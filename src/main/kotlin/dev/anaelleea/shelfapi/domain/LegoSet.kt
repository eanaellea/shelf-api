package dev.anaelleea.shelfapi.domain

import java.time.Instant

/** A set on a user's shelf. */
data class LegoSet(
    val setNumber: String,
    val name: String,
    val theme: LegoTheme,
    val releaseYear: Short,
    val pieceCount: Int,
    /** Rebrickable CDN URL, or null when Rebrickable has no image. */
    val imageUrl: String?,
    val status: LegoSetStatus,
    /** Set when the set is saved. */
    val addedAt: Instant? = null,
    /** Set when the set is saved. */
    val updatedAt: Instant? = null,
)
