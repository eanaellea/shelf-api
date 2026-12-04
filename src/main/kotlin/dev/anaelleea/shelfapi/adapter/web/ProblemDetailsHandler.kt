package dev.anaelleea.shelfapi.adapter.web

import dev.anaelleea.shelfapi.domain.CatalogUnavailableException
import dev.anaelleea.shelfapi.domain.HandleTakenException
import dev.anaelleea.shelfapi.domain.ImageNotFoundException
import dev.anaelleea.shelfapi.domain.LegoSetAlreadyExistsException
import dev.anaelleea.shelfapi.domain.LegoSetNotFoundException
import dev.anaelleea.shelfapi.domain.LegoSetNotOnWishlistException
import dev.anaelleea.shelfapi.domain.ShelfNotFoundException
import dev.anaelleea.shelfapi.domain.UnknownLegoSetException
import dev.anaelleea.shelfapi.domain.UserAlreadyExistsException
import dev.anaelleea.shelfapi.domain.UserNotInvitedException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * Turns the domain exceptions into HTTP responses.
 * A returned ProblemDetail is rendered as problem details (application/problem+json) by Spring MVC.
 */
@RestControllerAdvice
class ProblemDetailsHandler {

    @ExceptionHandler(UserNotInvitedException::class)
    fun forbidden(e: RuntimeException) = problem(HttpStatus.FORBIDDEN, e)

    @ExceptionHandler(LegoSetNotFoundException::class, ShelfNotFoundException::class, ImageNotFoundException::class)
    fun notFound(e: RuntimeException) = problem(HttpStatus.NOT_FOUND, e)

    @ExceptionHandler(
        LegoSetAlreadyExistsException::class,
        LegoSetNotOnWishlistException::class,
        UserAlreadyExistsException::class,
        HandleTakenException::class,
    )
    fun conflict(e: RuntimeException) = problem(HttpStatus.CONFLICT, e)

    @ExceptionHandler(UnknownLegoSetException::class)
    fun unprocessable(e: RuntimeException) = problem(HttpStatus.UNPROCESSABLE_CONTENT, e)

    @ExceptionHandler(CatalogUnavailableException::class)
    fun badGateway(e: RuntimeException) = problem(HttpStatus.BAD_GATEWAY, e)

    private fun problem(status: HttpStatus, e: RuntimeException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(status, e.message)

}
