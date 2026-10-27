package com.uaybalam.globehop.data.fares

import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareResult

/** Why a fare search found nothing to show (D27); [code] goes in `fares_failed reason`. */
enum class FareFailure(val code: String) {
    UNAUTHORIZED("http_401"),
    RATE_LIMITED("http_429"),
    HTTP("http"),
    TIMEOUT("timeout"),
    OFFLINE("offline"),
    PARSE("parse"),
    API("api_error"),
}

/** A fare search's outcome: SerpApi's [FareResult], or why there's none. */
sealed interface FareResponse {
    data class Ok(val result: FareResult) : FareResponse

    data class Failed(val failure: FareFailure, val detail: String? = null) : FareResponse
}

/** Fares for a trip (D27, TECH-05): SerpApi's Google Flights API, or a fake in debug builds. */
interface FareSource {
    /** Blocks until the search answers; call it off the main thread. */
    fun fetch(query: FareQuery): FareResponse
}
