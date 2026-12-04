package dev.anaelleea.shelfapi.adapter.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface UserJpaRepository : JpaRepository<UserEntity, Long> {

    fun findByFirebaseUid(firebaseUid: String): UserEntity?

    fun findByHandle(handle: String): UserEntity?

    fun existsByFirebaseUid(firebaseUid: String): Boolean

    fun existsByHandle(handle: String): Boolean

}
