package dev.anaelleea.shelfapi.application.port

import dev.anaelleea.shelfapi.domain.User

interface UserRepository {

    fun findByFirebaseUid(firebaseUid: String): User?

    fun findByHandle(handle: String): User?

    fun existsByFirebaseUid(firebaseUid: String): Boolean

    fun existsByHandle(handle: String): Boolean

    /** Throws UserAlreadyExistsException when the user was added concurrently, e.g. by a double-click. */
    fun add(firebaseUid: String, handle: String): User

}
