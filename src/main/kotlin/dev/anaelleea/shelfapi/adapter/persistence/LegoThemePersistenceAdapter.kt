package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.application.port.LegoThemeRepository
import dev.anaelleea.shelfapi.domain.LegoTheme
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

/** Stores the themes in the lego_themes table. */
@Component
class LegoThemePersistenceAdapter(private val themes: LegoThemeJpaRepository) : LegoThemeRepository {

    override fun findById(id: Int) = themes.findByIdOrNull(id)?.toDomain()

    override fun findAllById(ids: Collection<Int>) = themes.findAllById(ids).map { it.toDomain() }

    override fun findAll() = themes.findAll().map { it.toDomain() }

    override fun save(theme: LegoTheme) = themes.save(theme.toEntity()).toDomain()

    override fun saveAll(themes: List<LegoTheme>) {
        this.themes.saveAll(themes.map { it.toEntity() })
    }

}
