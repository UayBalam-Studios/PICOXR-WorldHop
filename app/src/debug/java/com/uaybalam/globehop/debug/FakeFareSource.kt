package com.uaybalam.globehop.debug

import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareResult
import com.uaybalam.globehop.core.fares.FareSegment
import com.uaybalam.globehop.core.fares.PriceLevel
import com.uaybalam.globehop.data.fares.FareResponse
import com.uaybalam.globehop.data.fares.FareSource
import java.time.LocalDateTime

/**
 * Debug builds: four made-up itineraries for any trip, on its departure date (DBG `fares fake`), so the fares window
 * can be checked without spending SerpApi searches. Prices are in the query's currency. The flights use real carriers'
 * codes and Google's logo URLs (D28), so logos load and rows open links; the flights themselves are made up. The two
 * Aeromexico ones look alike but for their connecting flight, as Google lists such itineraries (TIJ → EDI, 2026-10-27).
 * DBG `fake_fare_shift <n>` adds [shift] to every price, the lowest included, so Refresh price sees a change (D30).
 */
class FakeFareSource : FareSource {
    /** Added to every price; read at each fetch. */
    @Volatile var shift = 0

    override fun fetch(query: FareQuery): FareResponse {
        val trip = query.link
        val day = trip.departure

        fun flight(from: String, to: String, leaves: LocalDateTime, number: String): FareSegment {
            val (carrier, digits) = number.split(' ', limit = 2)
            return FareSegment(from, to, leaves, carrier, digits)
        }

        fun option(price: Int, minutes: Int, airlines: List<String>, logo: String, segments: List<FareSegment>) =
            FareOption(
                price = price + shift,
                minutes = minutes,
                stops = segments.size - 1,
                airlines = airlines,
                departure = segments.first().departure,
                arrival = segments.first().departure?.plusMinutes(minutes.toLong()),
                segments = segments,
                logoUrl = FareConfig.LOGO_URL_PREFIX + LOGO_SIZE + logo,
            )
        val morning = day.atTime(8, 5)
        val afternoon = day.atTime(13, 20)
        val early = day.atTime(6, 0)
        return FareResponse.Ok(
            FareResult(
                lowestPrice = CHEAPEST + shift,
                priceLevel = PriceLevel.LOW,
                typicalRange = TYPICAL,
                options =
                    listOf(
                        option(CHEAPEST, NONSTOP_MINUTES, listOf("Volaris"), "Y4.png", listOf(flight(trip.from, trip.to, morning, "Y4 940"))),
                        option(
                            231,
                            ONE_STOP_MINUTES,
                            listOf("Aeromexico"),
                            "AM.png",
                            listOf(flight(trip.from, VIA, early, "AM 151"), flight(VIA, trip.to, early.plusMinutes(LEG_MINUTES), "AM 503")),
                        ),
                        option(
                            231,
                            ONE_STOP_MINUTES,
                            listOf("Aeromexico"),
                            "AM.png",
                            listOf(flight(trip.from, VIA, early, "AM 151"), flight(VIA, trip.to, early.plusMinutes(LEG_MINUTES), "AM 507")),
                        ),
                        option(158, NONSTOP_MINUTES, listOf("Viva"), "VB.png", listOf(flight(trip.from, trip.to, afternoon, "VB 1520"))),
                    ),
            ),
        )
    }

    private companion object {
        const val CHEAPEST = 142
        const val NONSTOP_MINUTES = 215
        const val ONE_STOP_MINUTES = 395
        const val LEG_MINUTES = 190L
        const val VIA = "MEX"
        const val LOGO_SIZE = "70px/"
        val TYPICAL = 180..260
    }
}
