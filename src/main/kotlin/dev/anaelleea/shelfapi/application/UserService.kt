package dev.anaelleea.shelfapi.application

import dev.anaelleea.shelfapi.application.port.UserRepository
import dev.anaelleea.shelfapi.domain.HandleTakenException
import dev.anaelleea.shelfapi.domain.ShelfNotFoundException
import dev.anaelleea.shelfapi.domain.User
import dev.anaelleea.shelfapi.domain.UserAlreadyExistsException
import dev.anaelleea.shelfapi.domain.UserNotInvitedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UserService(private val users: UserRepository) {

    /** The user signed in with this Firebase UID; throws UserNotInvitedException when the account hasn't been invited. */
    fun getByFirebaseUid(firebaseUid: String): User =
        users.findByFirebaseUid(firebaseUid) ?: throw UserNotInvitedException()

    /** The owner of a public shelf; throws ShelfNotFoundException when no user has this handle. */
    fun getByHandle(handle: String): User =
        users.findByHandle(handle) ?: throw ShelfNotFoundException(handle)

    @Transactional
    fun create(firebaseUid: String, handle: String): User {
        if (users.existsByFirebaseUid(firebaseUid)) throw UserAlreadyExistsException(firebaseUid)
        if (users.existsByHandle(handle)) throw HandleTakenException(handle)

        return users.add(firebaseUid, handle)
    }

}
