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

    override fun search(query: String) =
        call { api.searchSets(query, ordering = "-year", pageSize = SEARCH_PAGE_SIZE) }.results.map { it.toCatalogSet() }

    override fun findSet(setNumber: String) = callOrNull { api.getSet(setNumber) }?.toCatalogSet()

    override fun findTheme(id: Int) = callOrNull { api.getTheme(id) }?.let { LegoTheme(it.id, it.name) }

    override fun findAllThemes() = call { api.getThemes(pageSize = THEMES_PAGE_SIZE) }.results.map { LegoTheme(it.id, it.name) }

    private fun <T> call(request: () -> T): T =
        try {
            request()
        } catch (e: RestClientException) {
            throw unavailable(e)
        }

    /** Like [call], but returns null when Rebrickable answers 404 Not Found. */
    private fun <T> callOrNull(request: () -> T): T? =
        try {
            request()
        } catch (_: HttpClientErrorException.NotFound) {
            null
        } catch (e: RestClientException) {
            throw unavailable(e)
        }

    private fun unavailable(e: RestClientException): CatalogUnavailableException {
        log.warn("Rebrickable catalog request failed: {}", e.message)
        return CatalogUnavailableException(e)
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
