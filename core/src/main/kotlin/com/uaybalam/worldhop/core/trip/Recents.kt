package com.uaybalam.worldhop.core.trip

import com.uaybalam.worldhop.core.config.TripConfig
import com.uaybalam.worldhop.core.links.FlightProvider
import com.uaybalam.worldhop.core.links.LinkQuery
import java.time.LocalDate

/** One started search (DATA-04). [provider] and [searchedAtEpochMs] are kept for the record; restoring ignores them. */
data class RecentSearch(
    val from: String,
    val to: String,
    val tripType: TripType,
    val passengers: Int,
    val departure: LocalDate,
    val returnDate: LocalDate?,
    val provider: FlightProvider,
    val searchedAtEpochMs: Long,
) {
    /** FR-19's de-duplication key: from, to, type, dates and passengers. */
    fun sameTrip(other: RecentSearch): Boolean =
        from == other.from &&
            to == other.to &&
            tripType == other.tripType &&
            departure == other.departure &&
            returnDate == other.returnDate &&
            passengers == other.passengers

    /** The search as a trip draft, with [active] as the active field. */
    fun toDraft(active: Field): TripDraft = TripDraft(from, to, tripType, passengers, departure, returnDate, active)

    companion object {
        fun of(query: LinkQuery, provider: FlightProvider, searchedAtEpochMs: Long) =
            RecentSearch(
                from = query.from,
                to = query.to,
                tripType = query.tripType,
                passengers = query.passengers,
                departure = query.departure,
                returnDate = query.returnDate,
                provider = provider,
                searchedAtEpochMs = searchedAtEpochMs,
            )
    }
}

/** The recent searches (FR-19, pure): newest first, one entry per trip, at most MAX_RECENTS. */
object Recents {
    /** [search] goes on top; an older entry for the same trip is dropped, and so is anything past [max]. */
    fun add(items: List<RecentSearch>, search: RecentSearch, max: Int = TripConfig.MAX_RECENTS): List<RecentSearch> =
        (listOf(search) + items.filterNot { it.sameTrip(search) }).take(max)
}
