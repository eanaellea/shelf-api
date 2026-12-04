package dev.anaelleea.shelfapi.adapter.web

import dev.anaelleea.shelfapi.ADMIN_UID_PROPERTY
import dev.anaelleea.shelfapi.TestcontainersConfiguration
import dev.anaelleea.shelfapi.adapter.persistence.LegoSetEntity
import dev.anaelleea.shelfapi.adapter.persistence.LegoSetJpaRepository
import dev.anaelleea.shelfapi.adapter.persistence.LegoThemeEntity
import dev.anaelleea.shelfapi.adapter.persistence.LegoThemeJpaRepository
import dev.anaelleea.shelfapi.adapter.persistence.UserEntity
import dev.anaelleea.shelfapi.adapter.persistence.UserJpaRepository
import dev.anaelleea.shelfapi.adapter.rebrickable.RebrickableApi
import dev.anaelleea.shelfapi.adapter.rebrickable.RebrickablePage
import dev.anaelleea.shelfapi.adapter.rebrickable.RebrickableSet
import dev.anaelleea.shelfapi.adapter.rebrickable.RebrickableTheme
import dev.anaelleea.shelfapi.asUser
import dev.anaelleea.shelfapi.domain.LegoSetStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.BDDMockito.given
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.assertj.MockMvcTester
import org.springframework.web.client.ResourceAccessException

@SpringBootTest(properties = [ADMIN_UID_PROPERTY])
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class CatalogControllerTests @Autowired constructor(
    private val mvc: MockMvcTester,
    private val legoSets: LegoSetJpaRepository,
    private val themes: LegoThemeJpaRepository,
    private val users: UserJpaRepository,
) {

    @MockitoBean
    private lateinit var rebrickable: RebrickableApi

    private val bonsaiImage = "https://cdn.rebrickable.com/media/sets/10281-1/148031.jpg"

    private lateinit var alice: UserEntity

    @BeforeEach
    fun setUp() {
        legoSets.deleteAll()
        themes.deleteAll()
        users.deleteAll()
        alice = users.save(UserEntity("alice-uid", "alice"))
        given(rebrickable.searchSets("botanical", "-year", 20)).willReturn(
            RebrickablePage(
                listOf(
                    RebrickableSet("10311-1", "Orchid", 2022, 721, 608, null),
                    RebrickableSet("10281-1", "Bonsai Tree", 2021, 721, 878, bonsaiImage),
                )
            )
        )
        given(rebrickable.getThemes(1000)).willReturn(
            RebrickablePage(listOf(RebrickableTheme(721, "Botanical Collection"), RebrickableTheme(158, "Star Wars")))
        )
    }

    @Test
    fun `searches Rebrickable and marks sets already on my shelf`() {
        val theme = themes.save(LegoThemeEntity(721, "Botanical Collection"))
        val bob = users.save(UserEntity("bob-uid", "bob"))
        legoSets.save(LegoSetEntity(alice, "10281-1", "Bonsai Tree", theme, 2021, 878, bonsaiImage, LegoSetStatus.BUILT))
        legoSets.save(LegoSetEntity(bob, "10311-1", "Orchid", theme, 2022, 608, null, LegoSetStatus.BUILT)) // not on my shelf

        assertThat(search("botanical")).hasStatusOk().bodyJson().isLenientlyEqualTo(
            """
            [
              {"setNumber": "10311-1", "name": "Orchid", "theme": "Botanical Collection", "releaseYear": 2022,
               "pieceCount": 608, "imageUrl": null, "owned": false},
              {"setNumber": "10281-1", "name": "Bonsai Tree", "theme": "Botanical Collection", "releaseYear": 2021,
               "pieceCount": 878, "imageUrl": "$bonsaiImage", "owned": true}
            ]
            """
        )
        verify(rebrickable, never()).getThemes(anyInt())
    }

    @Test
    fun `fetches and caches all themes when one is missing`() {
        search("botanical")
        search("botanical")

        verify(rebrickable).getThemes(1000)
        assertThat(themes.count()).isEqualTo(2)
    }

    @Test
    fun `returns nothing for a blank search`() {
        assertThat(search(" ")).hasStatusOk().bodyJson().isEqualTo("[]")
    }

    @Test
    fun `reports Rebrickable failures as bad gateway`() {
        given(rebrickable.searchSets("botanical", "-year", 20)).willThrow(ResourceAccessException("timeout"))

        assertThat(search("botanical"))
            .hasStatus(HttpStatus.BAD_GATEWAY)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
    }

    @Test
    fun `is reserved to signed-in invited users`() {
        assertThat(mvc.get().uri("/api/catalog/sets?search=botanical")).hasStatus(HttpStatus.UNAUTHORIZED)
        assertThat(mvc.get().uri("/api/catalog/sets?search=botanical").with(asUser("not-invited")))
            .hasStatus(HttpStatus.FORBIDDEN)
    }

    private fun search(query: String) =
        mvc.get().uri("/api/catalog/sets?search={query}", query).with(asUser(alice.firebaseUid)).exchange()

}
