package dev.anaelleea.shelfapi.application.port

import dev.anaelleea.shelfapi.domain.LegoSet
import dev.anaelleea.shelfapi.domain.LegoSetStatus
import dev.anaelleea.shelfapi.domain.LegoTheme
import dev.anaelleea.shelfapi.domain.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

/** The sets on each user's shelf. Every method takes the owner, so each user only ever sees and changes their own sets. */
interface LegoSetRepository {

    fun find(owner: User, setNumber: String): LegoSet?

    /** All of [owner]'s sets, or only the ones with [status] when it isn't null. */
    fun findAll(owner: User, status: LegoSetStatus?, pageable: Pageable): Page<LegoSet>

    fun exists(owner: User, setNumber: String): Boolean

    /** The ones of [setNumbers] that are on [owner]'s shelf. */
    fun findSetNumbersIn(owner: User, setNumbers: Collection<String>): List<String>

    /** Throws LegoSetAlreadyExistsException when the set is already on [owner]'s shelf. */
    fun add(owner: User, legoSet: LegoSet): LegoSet

    /** Null when the set isn't on [owner]'s shelf. */
    fun updateStatus(owner: User, setNumber: String, status: LegoSetStatus): LegoSet?

    /** Changes the status only if it is still [from], in a single update; returns whether it changed. */
    fun updateStatusIf(owner: User, setNumber: String, from: LegoSetStatus, to: LegoSetStatus): Boolean

    /** Returns false when the set isn't on [owner]'s shelf. */
    fun delete(owner: User, setNumber: String): Boolean

}

/** The Rebrickable themes, cached locally so each one is only fetched once. */
interface LegoThemeRepository {

    fun findById(id: Int): LegoTheme?

    fun findAllById(ids: Collection<Int>): List<LegoTheme>

    fun findAll(): List<LegoTheme>

    fun save(theme: LegoTheme): LegoTheme

    fun saveAll(themes: List<LegoTheme>)

}
