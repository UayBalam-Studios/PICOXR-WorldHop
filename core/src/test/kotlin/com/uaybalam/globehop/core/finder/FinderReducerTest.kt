package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.Month

class FinderReducerTest {
    private val tokyo =
        testPlace(
            "tokyo",
            "HND",
            shelf = "tokyo",
            styles = mapOf(TripStyle.CITIES to 3, TripStyle.FOOD to 3, TripStyle.HISTORY to 2),
            great = setOf(3, 4, 11),
            peaks = listOf(peak("03-25", "04-05", "cherry blossoms")),
        )
    private val mexicoCity = testPlace("mexico-city", "MEX", styles = mapOf(TripStyle.CITIES to 3, TripStyle.FOOD to 3, TripStyle.HISTORY to 3), great = setOf(3, 4))
    private val istanbul = testPlace("istanbul", "IST", shelf = "istanbul", styles = mapOf(TripStyle.CITIES to 3, TripStyle.HISTORY to 3), great = setOf(4, 5))
    private val cancun = testPlace("cancun", "CUN", styles = mapOf(TripStyle.BEACHES to 3, TripStyle.CITIES to 0))
    private val seattle = testPlace("seattle", "SEA", styles = mapOf(TripStyle.CITIES to 2))
    private val sanDiego = testPlace("san-diego", "SAN")

    private val context = FinderContext(Guide(listOf(tokyo, mexicoCity, istanbul, cancun, seattle, sanDiego)), TestData.index, LocalDate.of(2026, 11, 28))

    private fun FinderState.then(action: FinderAction) = FinderReducer.reduce(this, action, context)

    private fun FinderState.thenAll(vararg actions: FinderAction): FinderState = actions.fold(this) { s, a -> s.then(a).state }

    /** The board's example: from Tijuana, a couple, anywhere, cities + food + history, mild, March–April, a week. */
    private val answered =
        arrayOf(
            FinderAction.HelpMe,
            FinderAction.SetFrom("TIJ"),
            FinderAction.Next,
            FinderAction.SetCompany(Company.COUPLE),
            FinderAction.SetReach(Reach.ANYWHERE),
            FinderAction.Next,
            FinderAction.ToggleStyle(TripStyle.CITIES),
            FinderAction.ToggleStyle(TripStyle.FOOD),
            FinderAction.ToggleStyle(TripStyle.HISTORY),
            FinderAction.SetWeather(WeatherWish.MILD),
            FinderAction.Next,
            FinderAction.ToggleMonth(Month.MARCH),
            FinderAction.ToggleMonth(Month.APRIL),
            FinderAction.SetLength(TripLength.WEEK),
        )

    private fun picked(): FinderState = FinderState().thenAll(*answered).then(FinderAction.Next).state

    @Test
    fun openingTakesTheTripsFromAndOffersHelp() {
        val step = FinderState().then(FinderAction.Open(inTour = false, tripFrom = "TIJ", reason = "pinch"))
        assertEquals(FinderStage.OFFER, step.state.stage)
        assertEquals("TIJ", step.state.answers.from)
        assertEquals(listOf("EVT finder_state state=offer step=- tour=false reason=pinch"), step.events.map { it.format() })
    }

    @Test
    fun eachStepNeedsItsAnswersBeforeNext() {
        val asking = FinderState().then(FinderAction.HelpMe).state
        assertEquals(FinderStage.ASK, asking.stage)
        assertEquals(1, asking.step)
        assertFalse(asking.canNext)
        assertEquals(asking, asking.then(FinderAction.Next).state)
        val withFrom = asking.then(FinderAction.SetFrom("TIJ"))
        assertEquals(listOf(FinderEffect.SetFrom("TIJ")), withFrom.effects)
        assertTrue(withFrom.state.canNext)
        val second = withFrom.state.then(FinderAction.Next).state
        assertEquals(2, second.step)
        // Who's coming alone isn't enough: how far too.
        assertFalse(second.then(FinderAction.SetCompany(Company.COUPLE)).state.canNext)
    }

    @Test
    fun theTripsFromChangingAnswersWithoutSettingItBack() {
        val step = FinderState().then(FinderAction.HelpMe).state.then(FinderAction.SetFrom("SAN", fromTrip = true))
        assertEquals("SAN", step.state.answers.from)
        assertTrue(step.effects.isEmpty())
    }

    @Test
    fun somewhereElseOpensItsFieldAndAPickClosesIt() {
        val typing = FinderState().then(FinderAction.HelpMe).state.then(FinderAction.SomewhereElse)
        assertTrue(typing.state.typingFrom)
        assertTrue(typing.effects.isEmpty())
        assertEquals(listOf("EVT finder_from_field state=open"), typing.events.map { it.format() })
        // A match or a home chip answers, sets the trip's From and closes the field.
        val picked = typing.state.then(FinderAction.SetFrom("TIJ"))
        assertFalse(picked.state.typingFrom)
        assertEquals("TIJ", picked.state.answers.from)
        assertEquals(listOf(FinderEffect.SetFrom("TIJ")), picked.effects)
        assertEquals(
            listOf("EVT finder_answer step=1 value=TIJ", "EVT finder_from_field state=closed reason=pick"),
            picked.events.map { it.format() },
        )
        // Its close icon leaves step 1 unanswered.
        val closed = typing.state.then(FinderAction.CloseFromField)
        assertFalse(closed.state.typingFrom)
        assertNull(closed.state.answers.from)
        assertEquals(listOf("EVT finder_from_field state=closed reason=close"), closed.events.map { it.format() })
    }

    @Test
    fun theFieldOpensOnlyInStepOneAndClosesWithIt() {
        assertFalse(FinderState().then(FinderAction.SomewhereElse).state.typingFrom)
        val atStepTwo = FinderState().thenAll(FinderAction.HelpMe, FinderAction.SetFrom("TIJ"), FinderAction.Next)
        assertFalse(atStepTwo.then(FinderAction.SomewhereElse).state.typingFrom)
        val typing = FinderState().thenAll(FinderAction.HelpMe, FinderAction.SetFrom("TIJ"), FinderAction.SomewhereElse)
        assertTrue(typing.typingFrom)
        val next = typing.then(FinderAction.Next)
        assertFalse(next.state.typingFrom)
        assertEquals(
            listOf("EVT finder_from_field state=closed reason=step", "EVT finder_state state=ask step=2 tour=false reason=next"),
            next.events.map { it.format() },
        )
        assertFalse(typing.then(FinderAction.Back).state.typingFrom)
        assertFalse(typing.then(FinderAction.Open(inTour = false, tripFrom = null, reason = "box")).state.typingFrom)
    }

    @Test
    fun theLastStepRanksAndOpensThePicks() {
        val step = FinderState().thenAll(*answered).then(FinderAction.Next)
        assertEquals(FinderStage.PICKS, step.state.stage)
        assertEquals(listOf(FinderEffect.OpenPicks), step.effects)
        // San Diego is a drive from Tijuana; Cancún has no cities.
        assertEquals(listOf("mexico-city", "tokyo", "istanbul"), step.state.shown.map { it.place.id })
        assertEquals("EVT finder_picks ids=mexico-city,tokyo,istanbul count=5 limit_h=- relaxed=false", step.events.last().format())
    }

    @Test
    fun monthsAndAnyTimeExcludeEachOther() {
        val months = FinderState().thenAll(FinderAction.ToggleMonth(Month.MARCH), FinderAction.ToggleMonth(Month.APRIL))
        assertEquals(setOf(Month.MARCH, Month.APRIL), months.answers.months)
        val any = months.then(FinderAction.AnyTime).state
        assertTrue(any.answers.anyTime)
        assertTrue(any.answers.months.isEmpty())
        assertFalse(any.then(FinderAction.ToggleMonth(Month.MAY)).state.answers.anyTime)
    }

    @Test
    fun backWalksTheStepsAndClosesThePicks() {
        val picks = picked()
        val step = picks.then(FinderAction.Back)
        assertEquals(FinderStage.ASK, step.state.stage)
        assertEquals(4, step.state.step)
        assertEquals(listOf(FinderEffect.ClosePicks), step.effects)
        assertEquals(FinderStage.OFFER, FinderState().thenAll(FinderAction.HelpMe, FinderAction.Back).stage)
    }

    @Test
    fun othersPagesAndCloserStaysNearer() {
        val picks = picked()
        assertTrue(picks.canOthers)
        val others = picks.then(FinderAction.Others).state
        assertEquals(listOf("seattle", "cancun"), others.shown.map { it.place.id })
        assertEquals(picks.shown, others.then(FinderAction.Others).state.shown)
        // Nearer than Mexico City, Tokyo and Istanbul, and good enough: Seattle.
        val closer = picks.then(FinderAction.Closer).state
        assertEquals(listOf("seattle"), closer.shown.map { it.place.id })
        assertTrue(closer.closer)
    }

    @Test
    fun tellingAboutALandmarkCityOpensItsPreviewWithDates() {
        val picks = picked()
        val step = picks.then(FinderAction.Tell(picks.shown.indexOfFirst { it.place.id == "tokyo" }))
        assertEquals(FinderStage.DETAIL, step.state.stage)
        assertEquals(listOf(FinderEffect.Preview("tokyo", "HND")), step.effects)
        assertEquals(LocalDate.of(2027, 3, 27), step.state.chosenOption?.departure)
        assertEquals("cherry blossoms", step.state.chosenOption?.peak?.what)
    }

    @Test
    fun tellingAboutAPlaceWithoutALandmarkShowsItOnTheGlobe() {
        val step = picked().then(FinderAction.Tell(0))
        assertEquals(listOf(FinderEffect.Show("MEX")), step.effects)
        // Back goes to the picks, without the ring.
        assertEquals(listOf(FinderEffect.ClearRing, FinderEffect.OpenPicks), step.state.then(FinderAction.Back).effects)
    }

    @Test
    fun setUpFillsTheTripWithTheChosenDates() {
        val detail = picked().thenAll(FinderAction.Tell(1), FinderAction.PickOption(1))
        val step = detail.then(FinderAction.SetUp)
        val option = detail.options[1]
        val trip = FinderTrip("TIJ", "HND", option.departure, option.returnDate)
        assertEquals(FinderStage.READY, step.state.stage)
        assertEquals(trip, step.state.trip)
        assertEquals(listOf(FinderEffect.SetUp(trip), FinderEffect.ClearRing), step.effects)
    }

    @Test
    fun theReadyCardLastsUntilASearchOrAnotherTrip() {
        val ready = picked().thenAll(FinderAction.Tell(1), FinderAction.SetUp)
        val trip = ready.trip!!
        assertEquals(FinderStage.READY, ready.then(FinderAction.TripChanged(trip.from, trip.to, trip.departure, trip.returnDate)).state.stage)
        assertEquals(FinderStage.OFFER, ready.then(FinderAction.TripChanged(trip.from, "CUN", trip.departure, trip.returnDate)).state.stage)
        val searched = ready.then(FinderAction.Searched).state
        assertEquals(FinderStage.OFFER, searched.stage)
        assertNull(searched.trip)
        // The picks are still there to see again.
        assertEquals(FinderStage.PICKS, searched.then(FinderAction.SeeMyPicks).state.stage)
    }

    @Test
    fun inTheWalkThroughTheOtherWaysShowItsOwnWords() {
        val tour = FinderState().then(FinderAction.Open(inTour = true, tripFrom = null, reason = "walkthrough")).state
        val know = tour.then(FinderAction.KnowWhere)
        assertEquals(FinderStage.HINT, know.state.stage)
        assertEquals(listOf(FinderEffect.FocusTo), know.effects)
        assertEquals(listOf(FinderEffect.OpenShelf), tour.then(FinderAction.LookAround).effects)
        // Outside the walk-through they close the box instead, and the hint gives way to the offer.
        val outside = FinderState()
        assertEquals(listOf(FinderEffect.OpenShelf, FinderEffect.CloseBox("look_around")), outside.then(FinderAction.LookAround).effects)
        assertEquals(FinderStage.OFFER, know.state.then(FinderAction.Open(inTour = false, tripFrom = null, reason = "pinch")).state.stage)
    }

    @Test
    fun pickAgainKeepsOnlyFrom() {
        val again = picked().then(FinderAction.Again)
        assertEquals(FinderStage.ASK, again.state.stage)
        assertEquals(1, again.state.step)
        assertEquals(FinderAnswers(from = "TIJ"), again.state.answers)
        assertFalse(again.state.hasPicks)
        assertEquals(listOf(FinderEffect.ClosePicks, FinderEffect.ClearRing), again.effects)
    }

    @Test
    fun thePreviewsBackReturnsToThePicks() {
        val detail = picked().then(FinderAction.Tell(1)).state
        val back = detail.then(FinderAction.PreviewBack)
        assertEquals(FinderStage.PICKS, back.state.stage)
        assertEquals(listOf(FinderEffect.OpenPicks), back.effects)
        assertEquals(FinderStage.OFFER, detail.then(FinderAction.PreviewGone).state.stage)
    }
}
