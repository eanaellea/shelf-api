package dev.anaelleea.shelfapi.adapter.rebrickable

import dev.anaelleea.shelfapi.application.port.THUMBNAIL_PIXELS
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange

/** Rebrickable's image CDN, which hosts the set images that [RebrickableSet.setImgUrl] links to. */
@HttpExchange(accept = ["image/*"])
interface RebrickableCdn {

    @GetExchange("/media/sets/{setNumber}/{file}")
    fun getSetImage(@PathVariable setNumber: String, @PathVariable file: String): ResponseEntity<ByteArray>

    /** Some sets, mostly older ones, have a single image named after the set, like `8880-1.jpg`. */
    @GetExchange("/media/sets/{file}")
    fun getFlatSetImage(@PathVariable file: String): ResponseEntity<ByteArray>

    /** The image at [getSetImage], at most [THUMBNAIL_SIZE] pixels: originals can be 2400 pixels wide and weigh megabytes. */
    @GetExchange("/media/thumbs/sets/{setNumber}/{file}/$THUMBNAIL_SIZE.jpg")
    fun getSetThumbnail(@PathVariable setNumber: String, @PathVariable file: String): ResponseEntity<ByteArray>

    /** The image at [getFlatSetImage], at most [THUMBNAIL_SIZE] pixels. */
    @GetExchange("/media/thumbs/sets/{file}/$THUMBNAIL_SIZE.jpg")
    fun getFlatSetThumbnail(@PathVariable file: String): ResponseEntity<ByteArray>

}

/** Rebrickable's name for an image at most [THUMBNAIL_PIXELS] wide and high. */
const val THUMBNAIL_SIZE = "${THUMBNAIL_PIXELS}x${THUMBNAIL_PIXELS}p"
