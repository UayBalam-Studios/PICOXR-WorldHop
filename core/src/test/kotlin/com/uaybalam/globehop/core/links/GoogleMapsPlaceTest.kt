package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.destination.DestinationFixtures
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.destination.SerpApiPlaces
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.URLDecoder

class GoogleMapsPlaceTest {
    private fun livePlaces(): List<Place> =
        SerpApiPlaces.parse(checkNotNull(javaClass.getResource("/serpapi/google_maps_sjd_things.json")).readText()).places

    @Test
    fun aLivePlaceOpensByItsPlaceId() {
        // The Arch of Cabo San Lucas (SerpApi, 2026-10-28).
        val arch = livePlaces().first()
        assertEquals(MapsLink.PLACE, GoogleMapsPlace.kind(arch))
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=The+Arch+of+Cabo+San+Lucas&query_place_id=ChIJ5bijOCJLr4YRVSEZwU9D8yM",
            GoogleMapsPlace.url(arch),
        )
    }

    @Test
    fun withoutAnIdItOpensAtTheCoordinates() {
        // The debug fake's places have no place id.
        val elArco = DestinationFixtures.places.first()
        assertEquals(MapsLink.LOCATION, GoogleMapsPlace.kind(elArco))
        assertEquals("https://www.google.com/maps/search/?api=1&query=22.874600%2C-109.897800", GoogleMapsPlace.url(elArco))
    }

    @Test
    fun withNeitherItSearchesForTheName() {
        val place = Place("Gallery & Café Ámbar", null, emptyList(), null, null, null, null, null, null)
        assertEquals(MapsLink.NAME, GoogleMapsPlace.kind(place))
        val url = GoogleMapsPlace.url(place)
        assertEquals("https://www.google.com/maps/search/?api=1&query=Gallery+%26+Caf%C3%A9+%C3%81mbar", url)
        assertEquals("query=Gallery & Café Ámbar", URLDecoder.decode(url.substringAfter("api=1&"), Charsets.UTF_8))
    }

    @Test
    fun theNameGoesWithTheIdEncoded() {
        val place = Place("Museo del Ámbar & Más", null, emptyList(), 16.7, -92.6, null, null, "ChIJabc", null)
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=Museo+del+%C3%81mbar+%26+M%C3%A1s&query_place_id=ChIJabc",
            GoogleMapsPlace.url(place),
        )
    }
}
