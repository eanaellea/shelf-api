package dev.anaelleea.shelfapi.adapter.web

import dev.anaelleea.shelfapi.application.SetImageService
import dev.anaelleea.shelfapi.application.port.THUMBNAIL_PIXELS
import dev.anaelleea.shelfapi.domain.SetImage
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Duration

/**
 * Serves Rebrickable set images with this API's CORS headers. Rebrickable's CDN sends none,
 * so the Flutter web app can't draw its images itself.
 * Only set image paths are accepted, so this can't be used to fetch anything else.
 */
@RestController
@RequestMapping("/api/images")
@Tag(name = "Images", description = "Set images, served so that the web app can draw them")
class ImageController(
    private val images: SetImageService,
) {

    @GetMapping("/rebrickable/sets/{setNumber:[\\w-]+}/{file:$IMAGE_FILE}")
    @Operation(summary = "Get a set image from Rebrickable's CDN (cdn.rebrickable.com/media/sets/{set}/{file})")
    fun rebrickableSetImage(@PathVariable setNumber: String, @PathVariable file: String) =
        serve(images.getSetImage(setNumber, file))

    @GetMapping("/rebrickable/sets/{file:$IMAGE_FILE}")
    @Operation(summary = "Get a set image from Rebrickable's CDN (cdn.rebrickable.com/media/sets/{file})")
    fun rebrickableFlatSetImage(@PathVariable file: String) = serve(images.getFlatSetImage(file))

    @GetMapping("/rebrickable/thumbs/sets/{setNumber:[\\w-]+}/{file:$IMAGE_FILE}")
    @Operation(summary = "Get a set image from Rebrickable's CDN, at most $THUMBNAIL_PIXELS pixels")
    fun rebrickableSetThumbnail(@PathVariable setNumber: String, @PathVariable file: String) =
        serve(images.getSetThumbnail(setNumber, file))

    @GetMapping("/rebrickable/thumbs/sets/{file:$IMAGE_FILE}")
    @Operation(summary = "Get a set image named after the set from Rebrickable's CDN, at most $THUMBNAIL_PIXELS pixels")
    fun rebrickableFlatSetThumbnail(@PathVariable file: String) = serve(images.getFlatSetThumbnail(file))

    private fun serve(image: SetImage): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(image.contentType))
            // Rebrickable gives each image version its own URL, so it never changes.
            .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic().immutable())
            .body(image.bytes)

    private companion object {
        const val IMAGE_FILE = "[\\w-]+\\.(?:jpg|jpeg|png)"
    }

}
