package dev.anaelleea.shelfapi.domain

// The web adapter turns these into HTTP responses, see ProblemDetailsHandler.

/** The Rebrickable catalog couldn't be reached, or sent something unexpected. */
class CatalogUnavailableException(cause: Throwable) : RuntimeException("Rebrickable request failed", cause)

class ImageNotFoundException : RuntimeException("Image not found")
