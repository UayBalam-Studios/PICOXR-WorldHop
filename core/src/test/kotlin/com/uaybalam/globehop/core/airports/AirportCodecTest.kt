package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AirportCodecTest {
    private val decoded = checkNotNull(AirportCodec.decode(TestData.tsv))
    private val header = AirportCodec.HEADER.joinToString("\t")

    @Test
    fun bundledAssetLoadsEveryRow() {
        assertEquals(4_133, decoded.airports.size)
        assertEquals(0, decoded.skipped)
        val tiers = decoded.airports.groupingBy { it.tier }.eachCount()
        assertEquals(1_151, tiers[Tier.T1])
        assertEquals(2_093, tiers[Tier.T2])
        assertEquals(889, tiers[Tier.T3])
    }

    @Test
    fun iataCodesAreUnique() {
        assertEquals(decoded.airports.size, decoded.airports.map { it.iata }.toSet().size)
    }

    @Test
    fun tijuanaMatchesTheSpecRow() {
        val expected =
            Airport(
                iata = "TIJ",
                icao = "MMTJ",
                tier = Tier.T1,
                kind = AirportKind.LARGE,
                lat = 32.54104,
                lon = -116.96998,
                name = "General Abelardo L. Rodriguez International Airport",
                city = "Tijuana",
                countryCode = "MX",
                countryName = "Mexico",
                region = "MX-BCN",
            )
        assertEquals(expected, TestData.airport("TIJ"))
    }

    @Test
    fun honoluluKeepsItsIsland() {
        assertEquals("Honolulu, Oahu", TestData.airport("HNL").city)
    }

    @Test
    fun coordinatesAreInRange() {
        for (airport in decoded.airports) {
            assertTrue(airport.iata, airport.lat in -90.0..90.0 && airport.lon in -180.0..180.0)
        }
    }

    @Test
    fun invalidRowsAreSkippedAndCounted() {
        val good = "TIJ\tMMTJ\t1\tL\t32.54104\t-116.96998\tGeneral Abelardo L. Rodriguez International Airport\tTijuana\tMX\tMexico\tMX-BCN"
        val tenColumns = "CUN\tMMUN\t1\tL\t21.04082\t-86.87347\tCancún International Airport\tCancún\tMX\tMexico"
        val lowercase = "sfo\tKSFO\t1\tL\t37.61881\t-122.37542\tSan Francisco International Airport\tSan Francisco\tUS\tUnited States\tUS-CA"
        val result = checkNotNull(AirportCodec.decode(listOf(header, good, tenColumns, lowercase).joinToString("\n", postfix = "\n")))
        assertEquals(listOf("TIJ"), result.airports.map { it.iata })
        assertEquals(2, result.skipped)
    }

    @Test
    fun aWrongHeaderFails() {
        assertNull(AirportCodec.decode("code\tname\n"))
        assertEquals(AirportsState.Failed(AirportsFailure.BAD_HEADER), AirportCodec.load("code\tname\n"))
    }

    @Test
    fun tooFewRowsFails() {
        val text = TestData.tsv.lineSequence().take(100).joinToString("\n")
        assertEquals(AirportsState.Failed(AirportsFailure.TOO_FEW_ROWS), AirportCodec.load(text))
    }

    @Test
    fun displayCityFallsBackToTheName() {
        val airport = TestData.airport("TIJ").copy(city = "")
        assertEquals(airport.name, airport.displayCity)
    }
}
