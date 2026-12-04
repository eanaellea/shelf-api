package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.domain.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant

@Entity
@Table(name = "users")
class UserEntity(
    val firebaseUid: String,
    val handle: String,
) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @CreationTimestamp
    @Column(updatable = false)
    var createdAt: Instant? = null

}

fun UserEntity.toDomain() = User(id = id!!, firebaseUid = firebaseUid, handle = handle)
