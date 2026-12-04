package dev.anaelleea.shelfapi.domain

// The web adapter turns these into HTTP responses, see ProblemDetailsHandler.

class LegoSetNotFoundException(setNumber: String) : RuntimeException("LEGO set $setNumber not found")

class LegoSetAlreadyExistsException(setNumber: String) : RuntimeException("LEGO set $setNumber already exists")

class LegoSetNotOnWishlistException(setNumber: String) :
    RuntimeException("LEGO set $setNumber is not on the wishlist (it may already be gifted)")

class UnknownLegoSetException(setNumber: String) : RuntimeException("Rebrickable has no LEGO set $setNumber")
