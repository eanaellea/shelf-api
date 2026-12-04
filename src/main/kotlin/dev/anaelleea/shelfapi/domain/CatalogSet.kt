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

/** A set found by a user's catalog search. */
data class CatalogSearchResult(
    val set: CatalogSet,
    /** Null when Rebrickable doesn't know the set's theme. */
    val themeName: String?,
    /** Whether the set is already on the user's shelf. */
    val owned: Boolean,
)
