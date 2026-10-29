package com.uaybalam.globehop.debug

import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareSegment
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.saved.PriceCheck
import com.uaybalam.globehop.core.saved.PricePoint
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.trip.TripType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Debug builds: three saved trips (DBG `trips_seed`, the saved-trips prompt's §3.10), made-up flights on real carriers
 * like FakeFareSource's. Each is a round trip for 1 in USD, saved and last checked at 10:00 local time on its dates.
 * Their local times match the real zones in December, so the Trips window shows 1, 2 and 3 hours ahead of Tijuana.
 */
object TripSeeds {
    fun seeds(zone: ZoneId): List<SavedTrip> {
        fun at(date: LocalDate): Long = date.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()

        fun trip(
            id: String,
            to: String,
            departure: LocalDate,
            airline: String,
            number: String,
            leaves: LocalDateTime,
            lands: LocalDateTime,
            minutes: Int,
            saved: LocalDate,
            prices: List<Int>,
        ): SavedTrip {
            val (carrier, digits) = number.split(' ', limit = 2)
            val checked = LocalDate.of(2026, 10, 27)
            val link = LinkQuery("TIJ", to, TripType.ROUND_TRIP, departure, departure.plusDays(WEEK), 1)
            return SavedTrip(
                id = id,
                query = FareQuery(link, "USD", "en", "us"),
                fare =
                    FareOption(
                        price = prices.first(),
                        minutes = minutes,
                        stops = 0,
                        airlines = listOf(airline),
                        departure = leaves,
                        arrival = lands,
                        segments = listOf(FareSegment("TIJ", to, leaves, carrier, digits)),
                        logoUrl = FareConfig.LOGO_URL_PREFIX + LOGO_SIZE + "$carrier.png",
                    ),
                savedAtEpochMs = at(saved),
                prices = listOf(PricePoint(at(saved), prices[0]), PricePoint(at(checked), prices[1])),
                lastCheck = PriceCheck(at(checked), listed = true, cheapest = prices[1]),
                note = "",
                noteEditedEpochMs = null,
            )
        }

        val jan13 = LocalDate.of(2027, 1, 13)
        val dec9 = LocalDate.of(2026, 12, 9)
        val dec10 = LocalDate.of(2026, 12, 10)
        return listOf(
            trip(
                "seed-cun", "CUN", dec10, "Volaris", "Y4 960", dec10.atTime(23, 30), dec10.plusDays(1).atTime(6, 50), 260,
                saved = LocalDate.of(2026, 10, 22), prices = listOf(312, 312),
            ),
            trip(
                "seed-sjd", "SJD", jan13, "Volaris", "Y4 942", jan13.atTime(7, 0), jan13.atTime(9, 50), 110,
                saved = LocalDate.of(2026, 10, 20), prices = listOf(214, 198),
            ),
            trip(
                "seed-pvr", "PVR", dec9, "Viva", "VB 1290", dec9.atTime(13, 20), dec9.atTime(17, 55), 155,
                saved = LocalDate.of(2026, 10, 18), prices = listOf(234, 256),
            ),
        )
    }

    private const val WEEK = 7L
    private const val LOGO_SIZE = "70px/"
}
