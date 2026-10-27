package com.uaybalam.globehop.debug

import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareResult
import com.uaybalam.globehop.core.fares.PriceLevel
import com.uaybalam.globehop.data.fares.FareResponse
import com.uaybalam.globehop.data.fares.FareSource

/**
 * Debug builds: three made-up itineraries for any trip, on its departure date (DBG `fares fake`), so the fare UI
 * can be checked without spending SerpApi searches. Prices are in the query's currency.
 */
class FakeFareSource : FareSource {
    override fun fetch(query: FareQuery): FareResponse {
        val day = query.link.departure
        fun option(price: Int, minutes: Int, airlines: List<String>, flights: List<String>, departure: Pair<Int, Int>) =
            day.atTime(departure.first, departure.second).let { leaves ->
                FareOption(price, minutes, flights.size - 1, airlines, leaves, leaves.plusMinutes(minutes.toLong()), flights)
            }
        return FareResponse.Ok(
            FareResult(
                lowestPrice = CHEAPEST,
                priceLevel = PriceLevel.LOW,
                typicalRange = TYPICAL,
                options =
                    listOf(
                        option(CHEAPEST, NONSTOP_MINUTES, listOf("Volaris"), listOf("Y4 940"), 8 to 5),
                        option(158, NONSTOP_MINUTES, listOf("Viva"), listOf("VB 1520"), 13 to 20),
                        option(231, ONE_STOP_MINUTES, listOf("Aeromexico"), listOf("AM 151", "AM 503"), 6 to 0),
                    ),
            ),
        )
    }

    private companion object {
        const val CHEAPEST = 142
        const val NONSTOP_MINUTES = 215
        const val ONE_STOP_MINUTES = 395
        val TYPICAL = 180..260
    }
}
