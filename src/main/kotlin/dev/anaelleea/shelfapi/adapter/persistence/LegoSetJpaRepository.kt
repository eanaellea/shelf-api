package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.domain.LegoSetStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant

// Every query takes the user's id, so each user only ever sees and changes the sets on their own shelf.
// The entity graphs load the theme in the same query, instead of one extra query per set.
interface LegoSetJpaRepository : JpaRepository<LegoSetEntity, Long> {

    @EntityGraph(attributePaths = ["theme"])
    fun findByUserIdAndSetNumber(userId: Long, setNumber: String): LegoSetEntity?

    @EntityGraph(attributePaths = ["theme"])
    fun findAllByUserId(userId: Long, pageable: Pageable): Page<LegoSetEntity>

    @EntityGraph(attributePaths = ["theme"])
    fun findAllByUserIdAndStatus(userId: Long, status: LegoSetStatus, pageable: Pageable): Page<LegoSetEntity>

    /** Changes the status only if it is still [from]; returns the number of updated rows (0 or 1). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(
        "update LegoSetEntity s set s.status = :to, s.updatedAt = :now " +
            "where s.user.id = :userId and s.setNumber = :setNumber and s.status = :from"
    )
    fun updateStatusIf(userId: Long, setNumber: String, from: LegoSetStatus, to: LegoSetStatus, now: Instant): Int

    fun existsByUserIdAndSetNumber(userId: Long, setNumber: String): Boolean

    @Query("select s.setNumber from LegoSetEntity s where s.user.id = :userId and s.setNumber in :setNumbers")
    fun findSetNumbersIn(userId: Long, setNumbers: Collection<String>): List<String>

}

interface LegoThemeJpaRepository : JpaRepository<LegoThemeEntity, Int>
