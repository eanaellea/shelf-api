package dev.anaelleea.shelfapi.domain

// The web adapter turns these into HTTP responses, see ProblemDetailsHandler.

/** The request has a valid Firebase token, but the admin hasn't invited that account. */
class UserNotInvitedException : RuntimeException("This account hasn't been invited")

class ShelfNotFoundException(handle: String) : RuntimeException("Shelf $handle not found")

class UserAlreadyExistsException(firebaseUid: String) : RuntimeException("Firebase user $firebaseUid already exists")

class HandleTakenException(handle: String) : RuntimeException("Handle $handle is already taken")
