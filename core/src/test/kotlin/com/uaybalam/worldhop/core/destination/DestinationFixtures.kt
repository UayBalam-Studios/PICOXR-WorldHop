package com.uaybalam.worldhop.core.destination

import com.uaybalam.worldhop.core.math.LatLon

/**
 * The debug build's sample destination (DATA-22; FakeDestinationSource serves the same): SJD's six places and About.
 * Flora Farms is a farm restaurant with a shop, so it's in two categories.
 */
internal object DestinationFixtures {
    /** SJD in airports.tsv. */
    val sjd = LatLon(23.15192, -109.72073)

    private fun place(title: String, type: String, ids: List<String>, lat: Double, lon: Double, rating: Double, reviews: Int, photo: String) =
        Place(title, type, ids, lat, lon, rating, reviews, placeId = null, photoUrl = "asset://fake_destination/$photo")

    val places =
        listOf(
            place("El Arco de Cabo San Lucas", "Landmark", listOf("landmark"), 22.8746, -109.8978, 4.8, 21_034, "PH_place_arch.jpg"),
            place("Playa del Amor", "Beach", listOf("beach"), 22.8775, -109.8985, 4.8, 9_812, "PH_place_lovers.jpg"),
            place("Playa Chileno", "Beach", listOf("beach"), 22.9467, -109.8064, 4.7, 6_420, "PH_place_chileno.jpg"),
            place("Cabo San Lucas Marina", "Boat tour agency", listOf("boat_tour_agency"), 22.8820, -109.9120, 4.6, 3_150, "PH_place_marina.jpg"),
            place("Flora Farms", "Farm restaurant", listOf("farm_restaurant", "gift_shop"), 23.0857, -109.6532, 4.6, 2_877, "PH_place_farm.jpg"),
            place("Art District, San José del Cabo", "Art gallery", listOf("art_gallery"), 23.0626, -109.6976, 4.6, 1_204, "PH_place_art.jpg"),
        )

    val about =
        About(
            title = "Los Cabos",
            extract =
                "Two towns at the tip of Baja. San José del Cabo, by the airport, is quieter, with an old town and a Thursday " +
                    "art walk. Cabo San Lucas, 30 km west, has the marina and El Arco.",
            lat = 23.0636,
            lon = -109.6973,
            pageUrl = null,
            attribution = "Sample text (debug build)",
        )
}
