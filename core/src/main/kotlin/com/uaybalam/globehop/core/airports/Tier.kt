package com.uaybalam.globehop.core.airports

/** Zoom tiers (D-05): T1 large airports, T2 medium airports, T3 small airports, seaplane bases and heliports. */
enum class Tier(val number: Int) {
    T1(1),
    T2(2),
    T3(3),
    ;

    companion object {
        fun fromNumber(number: Int): Tier? = entries.firstOrNull { it.number == number }
    }
}
