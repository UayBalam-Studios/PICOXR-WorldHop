package com.uaybalam.globehop.data.itinerary

import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.finder.Guide
import com.uaybalam.globehop.core.finder.GuideLines
import com.uaybalam.globehop.core.finder.GuidePlanner
import com.uaybalam.globehop.core.itinerary.PlanFacts
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage

/**
 * Offline Plan my trip (D57; the human: "an offline version of Plan your Days with some premade plans of any suggestions
 * chupy can provide"): a plan from Chupi's ideas for the guide's place at the trip's airport, made on the headset at once
 * (GuidePlanner) and handed back in the plan schema's JSON, so ItineraryRepository parses, saves and edits it as it does
 * Claude's. No network. Each plan for a trip takes the next seed, so Plan again rearranges the days. While the guide
 * hasn't loaded, or for a place it doesn't have ideas for, it fails with NO_GUIDE.
 */
class GuideItinerarySource(
    private val currentGuide: () -> Guide?,
    /** The planner's own lines in the UI's language (D59): the app's strings. */
    private val lines: () -> GuideLines = { GuideLines.EN },
) : ItinerarySource {
    override val name = NAME
    override val saved = true

    /** Its stops are Chupi's ideas, so no Things to do search runs first (a SerpApi request). */
    override val usesPlaces = false

    override val guide = true

    private val seeds = HashMap<String, Int>()

    override suspend fun plan(facts: PlanFacts): ItineraryResponse {
        val guide = currentGuide() ?: return noGuide(DETAIL_LOADING)
        val place = guide.placeAt(facts.airport) ?: return noGuide(DETAIL_NO_PLACE)
        val ideas = guide.ideasFor(place).ifEmpty { return noGuide(DETAIL_NO_IDEAS) }
        val seed = synchronized(seeds) { (seeds[facts.tripId] ?: 0).also { seeds[facts.tripId] = it + 1 } }
        val days = GuidePlanner.days(place.name, ideas, facts.start, facts.days, facts.departureDay, facts.landing, seed, lines())
        return ItineraryResponse.Ok(GuidePlanner.json(days), FinderConfig.GUIDE_MODEL, promptVersion = null)
    }

    private fun noGuide(detail: String) = ItineraryResponse.Failed(PlanFailure.NO_GUIDE, PlanStage.GUIDE, detail)

    companion object {
        /** `plan_ready source`. */
        const val NAME = "guide"
        private const val DETAIL_LOADING = "loading"
        private const val DETAIL_NO_PLACE = "no_place"
        private const val DETAIL_NO_IDEAS = "no_ideas"
    }
}
