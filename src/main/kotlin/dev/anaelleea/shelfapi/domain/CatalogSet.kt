package dev.anaelleea.shelfapi.domain

/** A set from the Rebrickable catalog. */
data class CatalogSet(
    val setNumber: String,
    val name: String,
    val themeId: Int,
    val releaseYear: Int,
    val pieceCount: Int,
    /** Rebrickable CDN URL, or null when Rebrickable has no image. */
    val imageUrl: String?,
)
