package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.log.Evt
import com.uaybalam.worldhop.core.log.evt
import java.time.LocalDate
import java.time.Month

/** Where Chupi's questionnaire is (D56). */
enum class FinderStage(val code: String) {
    /** "Where would you like to go?" with Help me pick; with picks already, See my picks and Pick again. */
    OFFER("offer"),

    /** One of the four question steps. */
    ASK("ask"),

    /** The picks, shown in the picks window. */
    PICKS("picks"),

    /** A pick's details with Chupi's dates: in the landmark preview for a landmark city, else in the picks window. */
    DETAIL("detail"),

    /** The trip is set up: Search, or Not now. */
    READY("ready"),

    /** In the walk-through, after I know where I'm going or I'll look around: the walk-through's own words. */
    HINT("hint"),
}

/** The trip Set up this trip made. */
data class FinderTrip(val from: String, val to: String, val departure: LocalDate, val returnDate: LocalDate)

/** The questionnaire's state, kept while the app runs (D56: nothing goes to disk). */
data class FinderState(
    val stage: FinderStage = FinderStage.OFFER,
    val step: Int = 1,
    val answers: FinderAnswers = FinderAnswers(),
    val ranking: Ranking = Ranking.EMPTY,
    val page: Int = 0,
    val shown: List<Scored> = emptyList(),
    val closer: Boolean = false,
    val detail: Scored? = null,
    val options: List<DateOption> = emptyList(),
    val option: Int = 0,
    val trip: FinderTrip? = null,
    val inTour: Boolean = false,
    /** Somewhere else's field is open in step 1, to type an airport (the human, 2026-11-28). */
    val typingFrom: Boolean = false,
) {
    val hasPicks: Boolean get() = shown.isNotEmpty()

    /** Whether the step on show has its answers, so Next can go on. */
    val canNext: Boolean get() = stage == FinderStage.ASK && FinderReducer.answered(step, answers)

    val canOthers: Boolean get() = ranking.pages > 1

    val canCloser: Boolean get() = FinderScorer.closer(ranking, shown).isNotEmpty()

    val chosenOption: DateOption? get() = options.getOrNull(option)
}

/** What the questionnaire asks of the app: the reducer stays pure, the app's FinderSession carries these out. */
sealed interface FinderEffect {
    /** From was answered: the trip's From follows, so the dock and the globe's pin show it. */
    data class SetFrom(val iata: String) : FinderEffect

    /** "I know where I'm going": the dock's To field takes the keyboard. */
    data object FocusTo : FinderEffect

    data object OpenShelf : FinderEffect

    data class CloseBox(val reason: String) : FinderEffect

    data object OpenPicks : FinderEffect

    data object ClosePicks : FinderEffect

    /** A landmark city's details: its landmark preview, flying into [iata]. */
    data class Preview(val city: String, val iata: String) : FinderEffect

    /** A place without a landmark: the globe turns to [iata] and rings it. */
    data class Show(val iata: String) : FinderEffect

    data object ClearRing : FinderEffect

    data class SetUp(val trip: FinderTrip) : FinderEffect
}

/** What the reducer reads: the guide, the airports (null until they load) and today. */
class FinderContext(val guide: Guide, val airports: AirportIndex?, val today: LocalDate)

/** The questionnaire's actions (D56): the box's buttons and chips, and what happens around it. */
sealed interface FinderAction {
    /** The box opened, or the walk-through's place step showed; [tripFrom] answers From if it isn't yet. */
    data class Open(val inTour: Boolean, val tripFrom: String?, val reason: String) : FinderAction

    data object HelpMe : FinderAction

    data object KnowWhere : FinderAction

    data object LookAround : FinderAction

    /** From was answered by a chip, or by the trip's From changing while step 1 shows ([fromTrip]). */
    data class SetFrom(val iata: String, val fromTrip: Boolean = false) : FinderAction

    /** "Somewhere else": its field opens in the box, to type an airport (or pinch one on the globe). */
    data object SomewhereElse : FinderAction

    /** The field's close icon: back to the chips without an answer. */
    data object CloseFromField : FinderAction

    data class SetCompany(val company: Company) : FinderAction

    data class SetReach(val reach: Reach) : FinderAction

    data class ToggleStyle(val style: TripStyle) : FinderAction

    data class SetWeather(val weather: WeatherWish) : FinderAction

    data class ToggleMonth(val month: Month) : FinderAction

    data object AnyTime : FinderAction

    data class SetLength(val length: TripLength) : FinderAction

    data object Next : FinderAction

    data object Back : FinderAction

    data object Others : FinderAction

    data object Closer : FinderAction

    /** The [index]th pick on show (0-based). */
    data class Tell(val index: Int) : FinderAction

    data class PickOption(val index: Int) : FinderAction

    data object SetUp : FinderAction

    data object SeeMyPicks : FinderAction

    data object Again : FinderAction

    data object Edit : FinderAction

    /** A search started: the Ready card has done its job. */
    data object Searched : FinderAction

    /** The trip changed: the Ready card lapses unless it's still the trip Chupi set up. */
    data class TripChanged(val from: String?, val to: String?, val departure: LocalDate?, val returnDate: LocalDate?) : FinderAction

    /** The picks window went, by its bar or for another window on the right. */
    data object PicksClosed : FinderAction

    /** The preview's Back, after Tell me about a landmark city: back to the picks. */
    data object PreviewBack : FinderAction

    /** The preview went any other way. */
    data object PreviewGone : FinderAction
}

/** A new state, what the app must do, and the events to log. */
data class FinderStep(val state: FinderState, val effects: List<FinderEffect> = emptyList(), val events: List<Evt> = emptyList())

/**
 * Chupi's questionnaire (D56, pure): the offer, four question steps, the picks, a pick's details and dates, and the
 * trip set up. Steps: 1 from; 2 who's coming and how far; 3 trip style and weather; 4 months and length.
 */
object FinderReducer {
    const val STEPS = 4

    fun reduce(state: FinderState, action: FinderAction, context: FinderContext): FinderStep =
        when (action) {
            is FinderAction.Open -> open(state, action)
            FinderAction.HelpMe -> ask(state, 1, "help_me")
            FinderAction.KnowWhere ->
                if (state.inTour) {
                    stage(state.copy(stage = FinderStage.HINT), "know_where", FinderEffect.FocusTo)
                } else {
                    FinderStep(state, listOf(FinderEffect.FocusTo, FinderEffect.CloseBox(REASON_KNOW_WHERE)))
                }
            FinderAction.LookAround ->
                if (state.inTour) {
                    stage(state.copy(stage = FinderStage.HINT), "look_around", FinderEffect.OpenShelf)
                } else {
                    FinderStep(state, listOf(FinderEffect.OpenShelf, FinderEffect.CloseBox(REASON_LOOK_AROUND)))
                }
            is FinderAction.SetFrom -> {
                val answered = answer(state, 1, action.iata) { it.copy(from = action.iata) }
                val next = answered.copy(state = answered.state.copy(typingFrom = false), events = answered.events + listOfNotNull(fieldClosed(state, FIELD_PICK)))
                if (action.fromTrip) next else next.copy(effects = listOf(FinderEffect.SetFrom(action.iata)))
            }
            FinderAction.SomewhereElse ->
                if (state.stage == FinderStage.ASK && state.step == 1 && !state.typingFrom) {
                    FinderStep(state.copy(typingFrom = true), events = listOf(evt(FIELD_EVENT, "state" to "open")))
                } else {
                    FinderStep(state)
                }
            FinderAction.CloseFromField ->
                if (state.typingFrom) FinderStep(state.copy(typingFrom = false), events = listOfNotNull(fieldClosed(state, FIELD_CLOSE))) else FinderStep(state)
            is FinderAction.SetCompany -> answer(state, 2, action.company.code) { it.copy(company = action.company) }
            is FinderAction.SetReach -> answer(state, 2, action.reach.code) { it.copy(reach = action.reach) }
            is FinderAction.ToggleStyle ->
                answer(state, 3, action.style.code) { a -> a.copy(styles = if (action.style in a.styles) a.styles - action.style else a.styles + action.style) }
            is FinderAction.SetWeather -> answer(state, 3, action.weather.code) { it.copy(weather = action.weather) }
            is FinderAction.ToggleMonth ->
                answer(state, STEPS, action.month.name.lowercase()) { a ->
                    a.copy(months = if (action.month in a.months) a.months - action.month else a.months + action.month, anyTime = false)
                }
            FinderAction.AnyTime -> answer(state, STEPS, "any_time") { a -> a.copy(anyTime = !a.anyTime, months = emptySet()) }
            is FinderAction.SetLength -> answer(state, STEPS, action.length.code) { it.copy(length = action.length) }
            FinderAction.Next -> next(state, context)
            FinderAction.Back -> back(state)
            FinderAction.Others -> others(state)
            FinderAction.Closer -> closer(state)
            is FinderAction.Tell -> tell(state, action.index, context)
            is FinderAction.PickOption -> pickOption(state, action.index)
            FinderAction.SetUp -> setUp(state)
            FinderAction.SeeMyPicks ->
                if (state.stage == FinderStage.OFFER && state.hasPicks) {
                    stage(state.copy(stage = FinderStage.PICKS), "see_picks", FinderEffect.OpenPicks)
                } else {
                    FinderStep(state)
                }
            FinderAction.Again ->
                stage(
                    FinderState(stage = FinderStage.ASK, step = 1, answers = FinderAnswers(from = state.answers.from), inTour = state.inTour),
                    "again",
                    FinderEffect.ClosePicks,
                    FinderEffect.ClearRing,
                )
            FinderAction.Edit ->
                stage(state.copy(stage = FinderStage.ASK, step = 1, detail = null), "edit", FinderEffect.ClosePicks, FinderEffect.ClearRing)
            FinderAction.Searched ->
                if (state.stage == FinderStage.READY) stage(state.copy(stage = FinderStage.OFFER, trip = null), "searched") else FinderStep(state)
            is FinderAction.TripChanged -> tripChanged(state, action)
            FinderAction.PicksClosed ->
                when {
                    state.stage == FinderStage.PICKS -> stage(state.copy(stage = FinderStage.OFFER), "picks_closed")
                    state.stage == FinderStage.DETAIL && state.detail?.place?.shelf == null ->
                        stage(state.copy(stage = FinderStage.OFFER, detail = null), "picks_closed", FinderEffect.ClearRing)
                    else -> FinderStep(state)
                }
            FinderAction.PreviewBack ->
                if (state.stage == FinderStage.DETAIL) {
                    stage(state.copy(stage = FinderStage.PICKS, detail = null), "preview_back", FinderEffect.OpenPicks)
                } else {
                    FinderStep(state)
                }
            FinderAction.PreviewGone ->
                if (state.stage == FinderStage.DETAIL && state.detail?.place?.shelf != null) {
                    stage(state.copy(stage = FinderStage.OFFER, detail = null), "preview_gone")
                } else {
                    FinderStep(state)
                }
        }

    /** Whether [step] has its answers. */
    fun answered(step: Int, answers: FinderAnswers): Boolean =
        when (step) {
            1 -> answers.from != null
            2 -> answers.company != null && answers.reach != null
            3 -> answers.styles.isNotEmpty() && answers.weather != null
            STEPS -> (answers.anyTime || answers.months.isNotEmpty()) && answers.length != null
            else -> false
        }

    private fun open(state: FinderState, action: FinderAction.Open): FinderStep {
        val answers = if (state.answers.from == null && action.tripFrom != null) state.answers.copy(from = action.tripFrom) else state.answers
        val stage =
            when (state.stage) {
                // The walk-through's own words belong to it; outside, the offer again.
                FinderStage.HINT -> if (action.inTour) FinderStage.HINT else FinderStage.OFFER
                // The place step shows again only once To is cleared, so the set-up trip is gone.
                FinderStage.READY -> if (action.inTour) FinderStage.OFFER else FinderStage.READY
                else -> state.stage
            }
        return stage(state.copy(inTour = action.inTour, answers = answers, stage = stage), action.reason)
    }

    private fun ask(state: FinderState, step: Int, reason: String): FinderStep =
        stage(state.copy(stage = FinderStage.ASK, step = step), reason)

    private fun answer(state: FinderState, step: Int, value: String, change: (FinderAnswers) -> FinderAnswers): FinderStep =
        FinderStep(state.copy(answers = change(state.answers)), events = listOf(evt("finder_answer", "step" to step, "value" to value)))

    private fun next(state: FinderState, context: FinderContext): FinderStep {
        if (!state.canNext) return FinderStep(state)
        if (state.step < STEPS) return ask(state, state.step + 1, "next")
        val ranking = context.airports?.let { FinderScorer.rank(context.guide, it, state.answers) } ?: Ranking.EMPTY
        val shown = ranking.page(0)
        val picked = state.copy(stage = FinderStage.PICKS, ranking = ranking, page = 0, shown = shown, closer = false, detail = null)
        val picks =
            evt(
                "finder_picks",
                "ids" to ids(shown),
                "count" to ranking.places.size,
                "limit_h" to ranking.limitH,
                "relaxed" to ranking.relaxed,
            )
        if (shown.isEmpty()) return FinderStep(state, events = listOf(picks))
        return FinderStep(picked, listOf(FinderEffect.OpenPicks), listOf(stageEvent(picked, "next"), picks))
    }

    private fun back(state: FinderState): FinderStep =
        when (state.stage) {
            FinderStage.ASK -> if (state.step > 1) ask(state, state.step - 1, "back") else stage(state.copy(stage = FinderStage.OFFER), "back")
            FinderStage.PICKS -> stage(state.copy(stage = FinderStage.ASK, step = STEPS), "back", FinderEffect.ClosePicks)
            FinderStage.DETAIL ->
                stage(state.copy(stage = FinderStage.PICKS, detail = null), "back", FinderEffect.ClearRing, FinderEffect.OpenPicks)
            FinderStage.HINT -> stage(state.copy(stage = FinderStage.OFFER), "back")
            FinderStage.OFFER, FinderStage.READY -> FinderStep(state)
        }

    private fun others(state: FinderState): FinderStep {
        if (state.stage != FinderStage.PICKS || !state.canOthers) return FinderStep(state)
        val page = (state.page + 1) % state.ranking.pages
        val shown = state.ranking.page(page)
        return FinderStep(
            state.copy(page = page, shown = shown, closer = false),
            events = listOf(evt("finder_more", "kind" to "others", "ids" to ids(shown))),
        )
    }

    private fun closer(state: FinderState): FinderStep {
        if (state.stage != FinderStage.PICKS) return FinderStep(state)
        val shown = FinderScorer.closer(state.ranking, state.shown)
        if (shown.isEmpty()) return FinderStep(state)
        return FinderStep(state.copy(shown = shown, closer = true), events = listOf(evt("finder_more", "kind" to "closer", "ids" to ids(shown))))
    }

    private fun tell(state: FinderState, index: Int, context: FinderContext): FinderStep {
        val pick = state.shown.getOrNull(index) ?: return FinderStep(state)
        if (state.stage != FinderStage.PICKS && state.stage != FinderStage.DETAIL) return FinderStep(state)
        val options = TripDates.suggest(pick.place, state.answers, context.today)
        val next = state.copy(stage = FinderStage.DETAIL, detail = pick, options = options, option = 0)
        val shelf = pick.place.shelf
        val effect = if (shelf != null) FinderEffect.Preview(shelf, pick.place.iata) else FinderEffect.Show(pick.place.iata)
        val tell = evt("finder_tell", "id" to pick.place.id, "view" to if (shelf != null) "preview" else "panel", "options" to options.size)
        return FinderStep(next, listOf(effect), listOf(stageEvent(next, "tell"), tell))
    }

    private fun pickOption(state: FinderState, index: Int): FinderStep {
        val option = state.options.getOrNull(index)
        if (state.stage != FinderStage.DETAIL || option == null) return FinderStep(state)
        return FinderStep(
            state.copy(option = index),
            events =
                listOf(
                    evt("finder_dates", "id" to state.detail?.place?.id, "option" to index + 1, "dep" to option.departure, "ret" to option.returnDate),
                ),
        )
    }

    private fun setUp(state: FinderState): FinderStep {
        val place = state.detail?.place
        val option = state.chosenOption
        val from = state.answers.from
        if (state.stage != FinderStage.DETAIL || place == null || option == null || from == null) return FinderStep(state)
        val trip = FinderTrip(from, place.iata, option.departure, option.returnDate)
        val next = state.copy(stage = FinderStage.READY, trip = trip)
        return FinderStep(
            next,
            listOf(FinderEffect.SetUp(trip), FinderEffect.ClearRing),
            listOf(
                stageEvent(next, "set_up"),
                evt("finder_set_up", "id" to place.id, "from" to from, "to" to place.iata, "dep" to option.departure, "ret" to option.returnDate),
            ),
        )
    }

    private fun tripChanged(state: FinderState, action: FinderAction.TripChanged): FinderStep {
        val set = state.trip ?: return FinderStep(state)
        val same = set.from == action.from && set.to == action.to && set.departure == action.departure && set.returnDate == action.returnDate
        if (state.stage != FinderStage.READY || same) return FinderStep(state)
        return stage(state.copy(stage = FinderStage.OFFER, trip = null), "trip_changed")
    }

    /** A stage change: Somewhere else's field closes with step 1. */
    private fun stage(state: FinderState, reason: String, vararg effects: FinderEffect): FinderStep {
        val next = state.copy(typingFrom = false)
        return FinderStep(next, effects.toList(), listOfNotNull(fieldClosed(state, FIELD_STEP), stageEvent(next, reason)))
    }

    private fun fieldClosed(state: FinderState, reason: String): Evt? =
        if (state.typingFrom) evt(FIELD_EVENT, "state" to "closed", "reason" to reason) else null

    private fun stageEvent(state: FinderState, reason: String): Evt =
        evt(
            "finder_state",
            "state" to state.stage.code,
            "step" to state.step.takeIf { state.stage == FinderStage.ASK },
            "tour" to state.inTour,
            "reason" to reason,
        )

    private fun ids(shown: List<Scored>): String = shown.joinToString(",") { it.place.id }.ifEmpty { "-" }

    const val REASON_KNOW_WHERE = "know_where"
    const val REASON_LOOK_AROUND = "look_around"

    private const val FIELD_EVENT = "finder_from_field"
    private const val FIELD_PICK = "pick"
    private const val FIELD_CLOSE = "close"
    private const val FIELD_STEP = "step"
}
