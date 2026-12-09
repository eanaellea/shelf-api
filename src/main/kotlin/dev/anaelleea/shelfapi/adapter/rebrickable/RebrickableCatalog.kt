package dev.anaelleea.shelfapi.adapter.rebrickable

import dev.anaelleea.shelfapi.application.port.SetCatalog
import dev.anaelleea.shelfapi.domain.CatalogSet
import dev.anaelleea.shelfapi.domain.CatalogUnavailableException
import dev.anaelleea.shelfapi.domain.LegoTheme
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClientException

/** The set catalog, read from the Rebrickable API. */
@Component
class RebrickableCatalog(private val api: RebrickableApi) : SetCatalog {

    override fun search(query: String): List<CatalogSet> {
        try {
            val page = api.searchSets(query, ordering = "-year", pageSize = SEARCH_PAGE_SIZE)
            return page.results.map { it.toCatalogSet() }
        } catch (e: RestClientException) {
            log.warn("Rebrickable catalog request failed: {}", e.message)
            throw CatalogUnavailableException(e)
        }
    }

    override fun findSet(setNumber: String): CatalogSet? {
        try {
            return api.getSet(setNumber).toCatalogSet()
        } catch (e: HttpClientErrorException.NotFound) {
            return null
        } catch (e: RestClientException) {
            log.warn("Rebrickable catalog request failed: {}", e.message)
            throw CatalogUnavailableException(e)
        }
    }

    override fun findTheme(id: Int): LegoTheme? {
        try {
            val theme = api.getTheme(id)
            return LegoTheme(theme.id, theme.name)
        } catch (e: HttpClientErrorException.NotFound) {
            return null
        } catch (e: RestClientException) {
            log.warn("Rebrickable catalog request failed: {}", e.message)
            throw CatalogUnavailableException(e)
        }
    }

    override fun findAllThemes(): List<LegoTheme> {
        try {
            val page = api.getThemes(pageSize = THEMES_PAGE_SIZE)
            return page.results.map { LegoTheme(it.id, it.name) }
        } catch (e: RestClientException) {
            log.warn("Rebrickable catalog request failed: {}", e.message)
            throw CatalogUnavailableException(e)
        }
    }

    private fun RebrickableSet.toCatalogSet() = CatalogSet(
        setNumber = setNum,
        name = name,
        themeId = themeId,
        releaseYear = year,
        pieceCount = numParts,
        imageUrl = setImgUrl,
    )

    private companion object {
        const val SEARCH_PAGE_SIZE = 20
        const val THEMES_PAGE_SIZE = 1000 // Rebrickable has under 1000 themes
        val log: Logger = LoggerFactory.getLogger(RebrickableCatalog::class.java)
    }

}
