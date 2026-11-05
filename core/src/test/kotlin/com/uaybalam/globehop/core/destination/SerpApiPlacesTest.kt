package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.config.DestinationConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class SerpApiPlacesTest {
    private fun fixture(): String = checkNotNull(javaClass.getResource("/serpapi/google_maps_sjd_things.json")).readText()

    @Test
    fun theSearchAroundSjd() {
        val url = SerpApiPlaces.url(DestinationFixtures.sjd, "Things to do", "en", "KEY")
        assertTrue(url, url.startsWith("https://serpapi.com/search.json?engine=google_maps&type=search&q=Things+to+do&"))
        assertTrue(url, url.endsWith("&hl=en&api_key=KEY"))
        assertTrue(URLDecoder.decode(url, Charsets.UTF_8), URLDecoder.decode(url, Charsets.UTF_8).contains("&ll=@23.1519,-109.7207,11z&"))
    }

    @Test
    fun theKeyIsRedactedForLogs() {
        val url = SerpApiPlaces.url(DestinationFixtures.sjd, "Things to do", "en", "secret")
        assertTrue(SerpApiPlaces.redacted(url).endsWith("&api_key=REDACTED"))
        assertFalse(SerpApiPlaces.redacted(url).contains("secret"))
    }

    @Test
    fun theLiveAnswer() {
        // SJD's things to do (SerpApi, 2026-10-28, trimmed to 8 of 20 results).
        val places = SerpApiPlaces.parse(fixture()).places
        assertEquals(8, places.size)
        assertTrue(places.all { it.location != null && it.rating != null })
        assertTrue(places.all { it.photoUrl != null && it.photoUrl!!.startsWith("https://serpapi.com/images/") })
        val arch = places[0]
        assertEquals("The Arch of Cabo San Lucas", arch.title)
        assertEquals("Tourist attraction", arch.type)
        assertEquals(listOf("tourist_attraction", "landmark"), arch.typeIds)
        assertEquals(4.9, arch.rating!!, 0.0)
        assertEquals(13_986, arch.reviews)
        // Only the mission came with type_ids; they win over its types.
        assertEquals(listOf("tourist_attraction", "catholic_church"), places[4].typeIds)
        // The arch and the mission are landmarks, the gallery district a museum, the arboretum a park, Baja Brewing food
        // and nightlife, and the three tour sellers tours.
        assertEquals(
            listOf(
                setOf(PlaceCategory.LANDMARKS),
                setOf(PlaceCategory.TOURS),
                setOf(PlaceCategory.TOURS),
                setOf(PlaceCategory.MUSEUMS),
                setOf(PlaceCategory.LANDMARKS),
                setOf(PlaceCategory.PARKS),
                setOf(PlaceCategory.TOURS),
                setOf(PlaceCategory.FOOD, PlaceCategory.NIGHTLIFE),
            ),
            places.map { it.categories },
        )
    }

    @Test
    fun nearbyDropsFarPlacesAndKeepsTheOrder() {
        val nearby = SerpApiPlaces.nearby(SerpApiPlaces.parse(fixture()).places, DestinationFixtures.sjd)
        // Houston's arboretum is ~2,000 km away.
        assertEquals(7, nearby.size)
        assertFalse(nearby.any { it.title.startsWith("Houston") })
        assertEquals("The Arch of Cabo San Lucas", nearby.first().title)
        assertEquals("Baja Brewing", nearby.last().title)
        // What Things to do offers for them: Tours first, then Landmarks, then the catalog's order.
        assertEquals(
            listOf(
                RankedCategory(PlaceCategory.TOURS, 3),
                RankedCategory(PlaceCategory.LANDMARKS, 2),
                RankedCategory(PlaceCategory.FOOD, 1),
                RankedCategory(PlaceCategory.MUSEUMS, 1),
                RankedCategory(PlaceCategory.NIGHTLIFE, 1),
            ),
            PlaceCategory.ranked(nearby),
        )
    }

    @Test
    fun nearbyTakesAtMostPlacesMax() {
        val many = (1..20).map { DestinationFixtures.places[0].copy(title = "Place $it") }
        assertEquals(DestinationConfig.PLACES_MAX, SerpApiPlaces.nearby(many, DestinationFixtures.sjd).size)
    }

    @Test
    fun aDisallowedHostGivesNoPhoto() {
        val body =
            """{"local_results":[{"title":"A","gps_coordinates":{"latitude":23.0,"longitude":-109.7},
              "serpapi_thumbnail":"https://example.com/a.jpg","thumbnail":"http://lh3.googleusercontent.com/b.jpg"},
              {"title":"B","gps_coordinates":{"latitude":23.0,"longitude":-109.7},
              "serpapi_thumbnail":"https://example.com/a.jpg","thumbnail":"https://lh3.googleusercontent.com/b.jpg"}]}"""
        val places = SerpApiPlaces.parse(body).places
        // A's thumbnail isn't https; B falls back to its allowed thumbnail.
        assertNull(places[0].photoUrl)
        assertEquals("https://lh3.googleusercontent.com/b.jpg", places[1].photoUrl)
    }

    @Test
    fun aResultWithoutCoordinatesIsDropped() {
        val places = SerpApiPlaces.parse("""{"local_results":[{"title":"Nowhere","rating":5}],"error":null}""").places
        assertEquals(1, places.size)
        assertNull(places[0].location)
        assertTrue(SerpApiPlaces.nearby(places, DestinationFixtures.sjd).isEmpty())
    }

    @Test
    fun serpApiErrorsAreKept() {
        val result = SerpApiPlaces.parse("""{"error":"Google hasn't returned any results for this query."}""")
        assertTrue(result.places.isEmpty())
        assertEquals("Google hasn't returned any results for this query.", result.error)
    }

    @Test(expected = IllegalArgumentException::class)
    fun anUnreadableBodyThrows() {
        SerpApiPlaces.parse("<html>Bad gateway</html>")
    }
}
