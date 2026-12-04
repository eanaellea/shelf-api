package dev.anaelleea.shelfapi.application

import dev.anaelleea.shelfapi.adapter.persistence.LegoSetRepository
import dev.anaelleea.shelfapi.adapter.persistence.LegoThemeRepository
import dev.anaelleea.shelfapi.adapter.web.CatalogSetResponse
import dev.anaelleea.shelfapi.application.port.SetCatalog
import dev.anaelleea.shelfapi.domain.User
import org.springframework.stereotype.Service

// Not transactional: Rebrickable calls shouldn't hold a database connection open.
@Service
class CatalogService(
    private val catalog: SetCatalog,
    private val legoSets: LegoSetRepository,
    private val themes: LegoThemeRepository,
) {

    /** Searches Rebrickable, flagging the sets already on [user]'s shelf. */
    fun search(user: User, query: String): List<CatalogSetResponse> {
        if (query.isBlank()) return emptyList()

        val results = catalog.search(query.trim())
        val themeNames = themeNames(results.map { it.themeId }.toSet())
        val owned = legoSets.findSetNumbersIn(user, results.map { it.setNumber }).toSet()

        return results.map {
            CatalogSetResponse(
                setNumber = it.setNumber,
                name = it.name,
                theme = themeNames[it.themeId],
                releaseYear = it.releaseYear,
                pieceCount = it.pieceCount,
                imageUrl = it.imageUrl,
                owned = it.setNumber in owned,
            )
        }
    }

    /**
     * Theme names by id, from the local cache. When one is missing, all the catalog's themes are fetched
     * and the new ones cached: one request instead of one per theme.
     */
    private fun themeNames(ids: Set<Int>): Map<Int, String> {
        val cached = themes.findAllById(ids).associate { it.id to it.name }
        if (cached.keys.containsAll(ids)) return cached

        val all = catalog.findAllThemes()
        val known = themes.findAll().map { it.id }.toSet()
        themes.saveAll(all.filter { it.id !in known })
        return all.associate { it.id to it.name }
    }

}
