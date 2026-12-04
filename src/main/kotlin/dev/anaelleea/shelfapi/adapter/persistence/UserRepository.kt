package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.domain.User
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {

    fun findByFirebaseUid(firebaseUid: String): User?

    fun findByHandle(handle: String): User?

    fun existsByFirebaseUid(firebaseUid: String): Boolean

    fun existsByHandle(handle: String): Boolean

}
