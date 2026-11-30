package com.uaybalam.globehop.data.destination

import com.uaybalam.globehop.core.destination.About
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.math.LatLon

/**
 * D31's sources over HTTPS: About from [wikivoyage], and the places from [serpApi] with the user's SerpApi key (null
 * without one, D60). Their answers are kept on disk.
 */
class NetworkDestinationSource(
    private val wikivoyage: WikivoyageSource,
    private val serpApi: SerpApiPlacesSource?,
) : DestinationSource {
    override val name = "network"
    override val cached = true
    override val placesOn: Boolean get() = serpApi != null

    override fun about(iata: String, language: String, titles: List<String>): DestinationResponse<About?> =
        wikivoyage.about(language, titles)

    /** Without the user's SerpApi key (D60) there are no places to ask for; DestinationRepository doesn't ask. */
    override fun places(iata: String, airport: LatLon, query: String, language: String): DestinationResponse<List<Place>> =
        serpApi?.places(airport, query, language) ?: DestinationResponse.Failed(DestinationFailure.UNAUTHORIZED, NO_KEY)

    private companion object {
        const val NO_KEY = "no_key"
    }
}
