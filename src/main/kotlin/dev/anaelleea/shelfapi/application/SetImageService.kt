package dev.anaelleea.shelfapi.application

import dev.anaelleea.shelfapi.application.port.SetImageStore
import dev.anaelleea.shelfapi.domain.ImageNotFoundException
import dev.anaelleea.shelfapi.domain.SetImage
import org.springframework.stereotype.Service

/** Set images, for the web app to draw. Each method throws ImageNotFoundException when there is no such image. */
@Service
class SetImageService(private val images: SetImageStore) {

    fun getSetImage(setNumber: String, file: String): SetImage =
        images.getSetImage(setNumber, file) ?: throw ImageNotFoundException()

    fun getFlatSetImage(file: String): SetImage =
        images.getFlatSetImage(file) ?: throw ImageNotFoundException()

    fun getSetThumbnail(setNumber: String, file: String): SetImage =
        images.getSetThumbnail(setNumber, file) ?: throw ImageNotFoundException()

    fun getFlatSetThumbnail(file: String): SetImage =
        images.getFlatSetThumbnail(file) ?: throw ImageNotFoundException()

}
