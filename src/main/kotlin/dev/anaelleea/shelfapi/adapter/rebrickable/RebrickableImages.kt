package dev.anaelleea.shelfapi.adapter.rebrickable

import dev.anaelleea.shelfapi.application.port.SetImageStore
import dev.anaelleea.shelfapi.domain.CatalogUnavailableException
import dev.anaelleea.shelfapi.domain.SetImage
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClientException

/** The set images, fetched from Rebrickable's CDN. */
@Component
class RebrickableImages(private val cdn: RebrickableCdn) : SetImageStore {

    override fun getSetImage(setNumber: String, file: String) = fetch { cdn.getSetImage(setNumber, file) }

    override fun getFlatSetImage(file: String) = fetch { cdn.getFlatSetImage(file) }

    override fun getSetThumbnail(setNumber: String, file: String) = fetch { cdn.getSetThumbnail(setNumber, file) }

    override fun getFlatSetThumbnail(file: String) = fetch { cdn.getFlatSetThumbnail(file) }

    private fun fetch(request: () -> ResponseEntity<ByteArray>): SetImage? {
        val response = try {
            request()
        } catch (_: HttpClientErrorException.NotFound) {
            return null
        } catch (e: RestClientException) {
            log.warn("Rebrickable image request failed: {}", e.message)
            throw CatalogUnavailableException(e)
        }
        val contentType = response.headers.contentType?.takeIf { it.type == "image" }
            ?: throw CatalogUnavailableException(IllegalStateException("Not an image: ${response.headers.contentType}"))

        // Thumbnails come as "image/jpeg; charset=utf-8", which means nothing for an image.
        return SetImage("${contentType.type}/${contentType.subtype}", response.body ?: ByteArray(0))
    }

    private companion object {
        val log: Logger = LoggerFactory.getLogger(RebrickableImages::class.java)
    }

}
