package dev.anaelleea.shelfapi.adapter.persistence

import dev.anaelleea.shelfapi.domain.LegoTheme
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

/** A Rebrickable theme, cached locally so each one is only fetched once. */
@Entity
@Table(name = "lego_themes")
class LegoThemeEntity(
    @Id
    val id: Int,
    var name: String,
)

fun LegoThemeEntity.toDomain() = LegoTheme(id, name)

fun LegoTheme.toEntity() = LegoThemeEntity(id, name)
