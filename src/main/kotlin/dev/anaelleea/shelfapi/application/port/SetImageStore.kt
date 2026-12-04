package dev.anaelleea.shelfapi.application.port

import dev.anaelleea.shelfapi.domain.SetImage

/**
 * Where the set images are hosted. Each method returns null when there is no such image,
 * and throws CatalogUnavailableException when the images can't be fetched.
 */
interface SetImageStore {

    fun getSetImage(setNumber: String, file: String): SetImage?

    /** Some sets, mostly older ones, have a single image named after the set, like `8880-1.jpg`. */
    fun getFlatSetImage(file: String): SetImage?

    /** The image at [getSetImage], at most [THUMBNAIL_PIXELS] wide and high: originals can be 2400 pixels wide and weigh megabytes. */
    fun getSetThumbnail(setNumber: String, file: String): SetImage?

    /** The image at [getFlatSetImage], at most [THUMBNAIL_PIXELS] wide and high. */
    fun getFlatSetThumbnail(file: String): SetImage?

}

/** Big enough for the app's largest set image (160 logical pixels) on a 3x screen. */
const val THUMBNAIL_PIXELS = 500
