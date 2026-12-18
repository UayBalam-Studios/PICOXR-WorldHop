package com.uaybalam.worldhop.debug

import com.uaybalam.worldhop.core.destination.About
import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.data.destination.DestinationResponse
import com.uaybalam.worldhop.data.destination.DestinationSource

/**
 * Debug builds (DATA-22, DBG `destination fake`): made-up details for SJD only, with no request. About is a sample
 * summary of Los Cabos with its coordinates; the six places are real ones near SJD with made-up ratings and the
 * bundled PH_ photos (AssetPhotoLoader). Other destinations have none, and nothing it answers is stored.
 */
class FakeDestinationSource : DestinationSource {
    override val name = "fake"
    override val cached = false

    override fun about(iata: String, language: String, titles: List<String>): DestinationResponse<About?> =
        DestinationResponse.Ok(ABOUT.takeIf { iata == SJD })

    override fun places(iata: String, airport: LatLon, query: String, language: String): DestinationResponse<List<Place>> =
        DestinationResponse.Ok(if (iata == SJD) PLACES else emptyList())

    private companion object {
        const val SJD = "SJD"

        val ABOUT =
            About(
                title = "Los Cabos",
                extract =
                    "Two towns at the tip of Baja. San José del Cabo, by the airport, is quieter, with an old town and a " +
                        "Thursday art walk. Cabo San Lucas, 30 km west, has the marina and El Arco.",
                lat = 23.0636,
                lon = -109.6973,
                pageUrl = null,
                attribution = "Sample text (debug build)",
            )

        val PLACES =
            listOf(
                place("El Arco de Cabo San Lucas", "Landmark", listOf("landmark"), 22.8746, -109.8978, 4.8, 21_034, "arch"),
                place("Playa del Amor", "Beach", listOf("beach"), 22.8775, -109.8985, 4.8, 9_812, "lovers"),
                place("Playa Chileno", "Beach", listOf("beach"), 22.9467, -109.8064, 4.7, 6_420, "chileno"),
                place("Cabo San Lucas Marina", "Boat tour agency", listOf("boat_tour_agency"), 22.8820, -109.9120, 4.6, 3_150, "marina"),
                place("Flora Farms", "Farm restaurant", listOf("farm_restaurant", "gift_shop"), 23.0857, -109.6532, 4.6, 2_877, "farm"),
                place("Art District, San José del Cabo", "Art gallery", listOf("art_gallery"), 23.0626, -109.6976, 4.6, 1_204, "art"),
            )

        fun place(title: String, type: String, ids: List<String>, lat: Double, lon: Double, rating: Double, reviews: Int, photo: String) =
            Place(title, type, ids, lat, lon, rating, reviews, placeId = null, photoUrl = AssetPhotoLoader.url("PH_place_$photo.jpg"))
    }
}
