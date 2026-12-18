package com.uaybalam.worldhop.core.saved

import com.uaybalam.worldhop.core.config.FareConfig
import com.uaybalam.worldhop.core.fares.FareOption
import com.uaybalam.worldhop.core.fares.FareQuery
import com.uaybalam.worldhop.core.fares.FareSegment
import com.uaybalam.worldhop.core.links.LinkQuery
import com.uaybalam.worldhop.core.trip.TripType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The three seed trips of the saved-trips prompt (§3.10; DBG `trips_seed` builds the same ones), saved and checked at
 * 10:00 in Tijuana, and a one-way trip with every optional field set.
 */
internal object SavedTripFixtures {
    val zone: ZoneId = ZoneId.of("America/Tijuana")
    val today: LocalDate = LocalDate.of(2026, 10, 28)

    /** 10:00 on [date] in [zone], in epoch ms. */
    fun at(date: LocalDate): Long = date.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()

    fun query(to: String, departure: LocalDate, returnDate: LocalDate?, from: String = "TIJ"): FareQuery =
        FareQuery(
            LinkQuery(from, to, if (returnDate != null) TripType.ROUND_TRIP else TripType.ONE_WAY, departure, returnDate, 1),
            currency = "USD",
            language = "en",
            country = "us",
        )

    /** A nonstop on [number] ("Y4 942") leaving at [departs] local time and landing at [arrives] local time. */
    fun nonstop(
        price: Int?,
        airline: String,
        number: String,
        from: String,
        to: String,
        departs: LocalDateTime,
        arrives: LocalDateTime,
        minutes: Int,
    ): FareOption {
        val (carrier, digits) = number.split(' ', limit = 2)
        return FareOption(
            price = price,
            minutes = minutes,
            stops = 0,
            airlines = listOf(airline),
            departure = departs,
            arrival = arrives,
            segments = listOf(FareSegment(from, to, departs, carrier, digits)),
            logoUrl = FareConfig.LOGO_URL_PREFIX + "70px/$carrier.png",
        )
    }

    private val oct18 = LocalDate.of(2026, 10, 18)
    private val oct20 = LocalDate.of(2026, 10, 20)
    private val oct22 = LocalDate.of(2026, 10, 22)
    private val oct27 = LocalDate.of(2026, 10, 27)

    /** TIJ → SJD in January: 214, then 198 (↓ 16 since Oct 20). */
    val sjd =
        SavedTrip(
            id = "seed-sjd",
            query = query("SJD", LocalDate.of(2027, 1, 13), LocalDate.of(2027, 1, 20)),
            fare =
                nonstop(214, "Volaris", "Y4 942", "TIJ", "SJD", LocalDateTime.of(2027, 1, 13, 7, 0), LocalDateTime.of(2027, 1, 13, 9, 50), 110),
            savedAtEpochMs = at(oct20),
            prices = listOf(PricePoint(at(oct20), 214), PricePoint(at(oct27), 198)),
            lastCheck = PriceCheck(at(oct27), listed = true, cheapest = 198),
            note = "",
            noteEditedEpochMs = null,
        )

    /** TIJ → PVR: 234, then 256 (↑ 22 since Oct 18). */
    val pvr =
        SavedTrip(
            id = "seed-pvr",
            query = query("PVR", LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 16)),
            fare =
                nonstop(234, "Viva", "VB 1290", "TIJ", "PVR", LocalDateTime.of(2026, 12, 9, 13, 20), LocalDateTime.of(2026, 12, 9, 17, 55), 155),
            savedAtEpochMs = at(oct18),
            prices = listOf(PricePoint(at(oct18), 234), PricePoint(at(oct27), 256)),
            lastCheck = PriceCheck(at(oct27), listed = true, cheapest = 256),
            note = "",
            noteEditedEpochMs = null,
        )

    /** TIJ → CUN overnight: 312, then 312 (same since Oct 22). */
    val cun =
        SavedTrip(
            id = "seed-cun",
            query = query("CUN", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 17)),
            fare =
                nonstop(312, "Volaris", "Y4 960", "TIJ", "CUN", LocalDateTime.of(2026, 12, 10, 23, 30), LocalDateTime.of(2026, 12, 11, 6, 50), 260),
            savedAtEpochMs = at(oct22),
            prices = listOf(PricePoint(at(oct22), 312), PricePoint(at(oct27), 312)),
            lastCheck = PriceCheck(at(oct27), listed = true, cheapest = 312),
            note = "",
            noteEditedEpochMs = null,
        )

    /** The seeds, newest first. */
    val seeds = listOf(cun, sjd, pvr)

    /** A one-way trip with a connection, a note and a check that didn't find the flight. */
    val oneWay =
        SavedTrip(
            id = "one-way",
            query = query("CUN", LocalDate.of(2026, 12, 10), null),
            fare =
                FareOption(
                    price = 231,
                    minutes = 395,
                    stops = 1,
                    airlines = listOf("Aeromexico"),
                    departure = LocalDateTime.of(2026, 12, 10, 6, 0),
                    arrival = LocalDateTime.of(2026, 12, 10, 14, 35),
                    segments =
                        listOf(
                            FareSegment("TIJ", "MEX", LocalDateTime.of(2026, 12, 10, 6, 0), "AM", "151"),
                            FareSegment("MEX", "CUN", LocalDateTime.of(2026, 12, 10, 11, 10), "AM", "503"),
                        ),
                    logoUrl = FareConfig.LOGO_URL_PREFIX + "70px/AM.png",
                ),
            savedAtEpochMs = at(oct22),
            prices = listOf(PricePoint(at(oct22), 231)),
            lastCheck = PriceCheck(at(oct27), listed = false, cheapest = 219),
            note = "Window seat\nAsk about the lounge",
            noteEditedEpochMs = at(oct27),
        )
}
