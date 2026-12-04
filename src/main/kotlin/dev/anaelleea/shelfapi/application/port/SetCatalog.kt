package dev.anaelleea.shelfapi.application.port

import dev.anaelleea.shelfapi.domain.CatalogSet
import dev.anaelleea.shelfapi.domain.LegoTheme

/** The catalog of all LEGO sets. Each method throws CatalogUnavailableException when the catalog can't be reached. */
interface SetCatalog {

    /** The sets matching [query], newest first. */
    fun search(query: String): List<CatalogSet>

    /** Null when the catalog has no set with this number. */
    fun findSet(setNumber: String): CatalogSet?

    /** Null when the catalog has no theme with this id. */
    fun findTheme(id: Int): LegoTheme?

    fun findAllThemes(): List<LegoTheme>

}
