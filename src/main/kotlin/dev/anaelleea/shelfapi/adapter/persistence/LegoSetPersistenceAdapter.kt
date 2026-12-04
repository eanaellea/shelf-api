package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.application.port.LegoSetRepository
import dev.anaelleea.shelfapi.domain.LegoSet
import dev.anaelleea.shelfapi.domain.LegoSetAlreadyExistsException
import dev.anaelleea.shelfapi.domain.LegoSetStatus
import dev.anaelleea.shelfapi.domain.User
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/** Stores the sets in the lego_sets table. */
@Component
class LegoSetPersistenceAdapter(
    private val legoSets: LegoSetJpaRepository,
    private val users: UserJpaRepository,
    private val themes: LegoThemeJpaRepository,
) : LegoSetRepository {

    override fun find(owner: User, setNumber: String) =
        legoSets.findByUserIdAndSetNumber(owner.id, setNumber)?.toDomain()

    override fun findAll(owner: User, status: LegoSetStatus?, pageable: Pageable): Page<LegoSet> {
        val page = if (status == null) {
            legoSets.findAllByUserId(owner.id, pageable)
        } else {
            legoSets.findAllByUserIdAndStatus(owner.id, status, pageable)
        }
        return page.map { it.toDomain() }
    }

    override fun exists(owner: User, setNumber: String) = legoSets.existsByUserIdAndSetNumber(owner.id, setNumber)

    override fun findSetNumbersIn(owner: User, setNumbers: Collection<String>) =
        legoSets.findSetNumbersIn(owner.id, setNumbers)

    // Transactional so that the user and theme references can be loaded while the set is saved.
    @Transactional
    override fun add(owner: User, legoSet: LegoSet): LegoSet {
        val entity = LegoSetEntity(
            user = users.getReferenceById(owner.id),
            setNumber = legoSet.setNumber,
            name = legoSet.name,
            theme = themes.getReferenceById(legoSet.theme.id),
            releaseYear = legoSet.releaseYear,
            pieceCount = legoSet.pieceCount,
            imageUrl = legoSet.imageUrl,
            status = legoSet.status,
        )
        return try {
            legoSets.saveAndFlush(entity).toDomain()
        } catch (e: DataIntegrityViolationException) {
            throw LegoSetAlreadyExistsException(legoSet.setNumber) // added concurrently
        }
    }

    override fun updateStatus(owner: User, setNumber: String, status: LegoSetStatus): LegoSet? {
        val entity = legoSets.findByUserIdAndSetNumber(owner.id, setNumber) ?: return null
        entity.status = status
        return legoSets.saveAndFlush(entity).toDomain()
    }

    override fun updateStatusIf(owner: User, setNumber: String, from: LegoSetStatus, to: LegoSetStatus) =
        legoSets.updateStatusIf(owner.id, setNumber, from, to, now = Instant.now()) > 0

    override fun delete(owner: User, setNumber: String): Boolean {
        val entity = legoSets.findByUserIdAndSetNumber(owner.id, setNumber) ?: return false
        legoSets.delete(entity)
        return true
    }

}
