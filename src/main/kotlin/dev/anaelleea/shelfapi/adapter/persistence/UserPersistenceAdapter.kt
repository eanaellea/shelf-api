package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.application.port.UserRepository
import dev.anaelleea.shelfapi.domain.UserAlreadyExistsException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component

/** Stores the users in the users table. */
@Component
class UserPersistenceAdapter(private val users: UserJpaRepository) : UserRepository {

    override fun findByFirebaseUid(firebaseUid: String) = users.findByFirebaseUid(firebaseUid)?.toDomain()

    override fun findByHandle(handle: String) = users.findByHandle(handle)?.toDomain()

    override fun existsByFirebaseUid(firebaseUid: String) = users.existsByFirebaseUid(firebaseUid)

    override fun existsByHandle(handle: String) = users.existsByHandle(handle)

    override fun add(firebaseUid: String, handle: String) =
        try {
            users.saveAndFlush(UserEntity(firebaseUid, handle)).toDomain()
        } catch (e: DataIntegrityViolationException) {
            throw UserAlreadyExistsException(firebaseUid) // invited concurrently, e.g. a double-click
        }

}
