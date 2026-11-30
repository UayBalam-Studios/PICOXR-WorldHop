#!/usr/bin/env python3
"""Chupi's ideas for offline Plan my trip (D57, D58): app/src/main/assets/finder/ideas.json and its review page.

Standard library only. Run from the repo root with `python3 -I`:

  tools/finder_ideas/build_ideas.py --export-v1 <dir>
      One line file per guide place from a version 1 ideas.json (D57), plus v1.json, for drafting version 2.
  tools/finder_ideas/build_ideas.py --check <file>... [--v1 <v1.json>]
      The rules for drafted place files, one place at a time (and, with --v1, that every v1 idea is accounted for).
  tools/finder_ideas/build_ideas.py --merge <dir> [--v1 <v1.json>]
      Every guide place's file in <dir> checked, then ideas.json (version 2) and the review page written.
  tools/finder_ideas/build_ideas.py --self-test
      The committed ideas.json against every rule, in the format this tool writes.

A place file, one line each (`#` lines are comments):

  @<place id>
  =<area>|<area>|...
  <code>|<title>|<note>|<style>|<months>|<area>|<trip>|<check>|<was>
  -|<v1 title>|<why it's removed>

- code: a sight's time of day (em early morning, m morning, lm late morning, md midday, a afternoon, e evening,
  n night), or a meal: B breakfast (morning), L lunch (midday), D dinner (evening).
- style: b beaches, c cities, na nature, f food, h history, s snow (or empty).
- months: comma-separated 1-12 for something seasonal, or empty for all year.
- area: one of the place's areas; required for a sight, empty for a meal that works anywhere.
- trip: T for a day trip (a sight in the morning that takes the day).
- check: why the human should check it (shown with a flag on the review page), or empty.
- was: the v1 title this line rewords, or empty.

The rules mirror :core's IdeasCodec (version 2) and the bundled tests (BundledIdeasTest); change them together.
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
IDEAS = ROOT / "app/src/main/assets/finder/ideas.json"
PLACES = ROOT / "app/src/main/assets/finder/places.json"
REVIEW = ROOT / "docs/evidence/d57-offline/01_ideas.md"

VERSION = 2
SLOTS = {"em": "early_morning", "m": "morning", "lm": "late_morning", "md": "midday", "a": "afternoon", "e": "evening",
         "n": "night"}
CODES = {slot: code for code, slot in SLOTS.items()}
MEALS = {"B": ("breakfast", "morning"), "L": ("lunch", "midday"), "D": ("dinner", "evening")}
MEAL_CODES = {meal: code for code, (meal, _) in MEALS.items()}
STYLES = {"b": "beaches", "c": "cities", "na": "nature", "f": "food", "h": "history", "s": "snow"}
STYLE_CODES = {style: code for code, style in STYLES.items()}
PART = {"early_morning": "morning", "morning": "morning", "late_morning": "morning", "midday": "afternoon",
        "afternoon": "afternoon", "evening": "evening", "night": "evening"}

# FinderConfig (D58); change both.
MAX_TITLE, MAX_NOTE = 60, 40
MIN_SIGHTS, MAX_SIGHTS = 10, 20
MAX_DAY_TRIPS = 2
MIN_MEALS, MAX_MEALS = 4, 8
MIN_ANYWHERE_MEALS = 3
MAX_SEASONAL_MEALS = 1
MIN_AREAS, MAX_AREAS, MAX_AREA = 2, 10, 24
MIN_MORNING_SIGHTS, MIN_AFTERNOON_SIGHTS, MIN_AT_AFTERNOON, MIN_EVENING_SIGHTS = 4, 4, 2, 2
MEAL_WORDS = re.compile(r"\b(breakfast|brunch|lunch|dinner|supper)\b", re.IGNORECASE)

# v1's ideas Claude was unsure of (D57's review page), carried into the export's check column.
V1_FLAGS = {
    ("tijuana", "Lunch at Telefónica Gastro Park's food trucks"): "food parks open and close; check it's still there",
    ("tijuana", "Craft beer tasting in Plaza Fiesta"): "the bars there change often",
    ("lake-tahoe", "Thunderbird Lodge tour"): "tours run only part of the year; the months are a guess",
    ("shenzhen", "Sea World Shekou at night"): "may be too obscure for visitors",
    ("los-cabos", "Art Walk in San José del Cabo"): "runs on Thursdays, roughly November to June",
    ("kuala-lumpur", "KL Forest Eco Park's canopy walk"): "the canopy walk has closed for repairs before",
    ("nairobi", "Masai Mara for the Great Migration"): "a long drive or a flight, more than a day trip",
}

MONTHS = "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec".split()
SLOT_NAMES = {"early_morning": "Early morning", "morning": "Morning", "late_morning": "Late morning", "midday": "Midday",
              "afternoon": "Afternoon", "evening": "Evening", "night": "Night"}


def guide():
    return json.loads(PLACES.read_text(encoding="utf-8"))["places"]


class Place:
    """One place's areas, ideas and removals, from a place file or the JSON."""

    def __init__(self, pid):
        self.pid = pid
        self.areas = []
        self.ideas = []  # dicts: title, note, slot, style, months, area, meal, dayTrip, check, was
        self.removed = []  # (v1 title, reason)


def parse_file(path):
    """A place file read into a Place, with the format's errors."""
    errors, place = [], None
    for number, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        line = raw.rstrip("\n")
        at = f"{Path(path).name}:{number}"
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        if line.startswith("@"):
            if place is not None:
                errors.append(f"{at}: a second @ line")
                continue
            place = Place(line[1:].strip())
            continue
        if place is None:
            errors.append(f"{at}: before the @ line")
            continue
        if line.startswith("="):
            if place.areas:
                errors.append(f"{at}: a second = line")
            place.areas = [a.strip() for a in line[1:].split("|")]
            continue
        parts = line.split("|")
        if parts[0] == "-":
            if len(parts) != 3 or not parts[1].strip() or not parts[2].strip():
                errors.append(f"{at}: a removal is -|<v1 title>|<why>")
                continue
            place.removed.append((parts[1].strip(), parts[2].strip()))
            continue
        if len(parts) != 9:
            errors.append(f"{at}: {len(parts)} fields, not 9 (code|title|note|style|months|area|trip|check|was)")
            continue
        code, title, note, style, months, area, trip, check, was = (p.strip() for p in parts)
        idea = {"title": title, "note": note or None, "check": check or None, "was": was or None, "area": area or None,
                "dayTrip": trip == "T", "meal": None, "slot": None, "style": None, "months": None, "line": at}
        if code in MEALS:
            idea["meal"], idea["slot"] = MEALS[code]
        elif code in SLOTS:
            idea["slot"] = SLOTS[code]
        else:
            errors.append(f"{at}: code {code!r}")
            continue
        if style:
            if style not in STYLES:
                errors.append(f"{at}: style {style!r}")
            else:
                idea["style"] = STYLES[style]
        if trip not in ("", "T"):
            errors.append(f"{at}: trip {trip!r}, not T or empty")
        if months:
            try:
                idea["months"] = [int(m) for m in months.split(",")]
            except ValueError:
                errors.append(f"{at}: months {months!r}")
        place.ideas.append(idea)
    if place is None:
        errors.append(f"{Path(path).name}: no @ line")
    return place, errors


def problems(place):
    """Every rule a place breaks, path-prefixed like IdeasCodec's errors."""
    out = []
    p = place.pid
    if not place.areas:
        out.append(f"{p}: no areas")
    if not MIN_AREAS <= len(place.areas) <= MAX_AREAS:
        out.append(f"{p}: {len(place.areas)} areas, not {MIN_AREAS}-{MAX_AREAS}")
    seen = set()
    for area in place.areas:
        if not area or len(area) > MAX_AREA or "\n" in area:
            out.append(f"{p}: area {area!r} is blank or longer than {MAX_AREA}")
        if area.lower() in seen:
            out.append(f"{p}: area {area!r} twice")
        seen.add(area.lower())
    titles = set()
    sights = [i for i in place.ideas if i["meal"] is None]
    for idea in place.ideas:
        at = f"{p}: {idea['title']!r}"
        title, note = idea["title"], idea["note"]
        if not title or len(title) > MAX_TITLE or "\n" in title:
            out.append(f"{at}: title blank or longer than {MAX_TITLE}")
        if note is not None and len(note) > MAX_NOTE:
            out.append(f"{at}: note longer than {MAX_NOTE}")
        for text in (title, note or ""):
            if "’" in text or "‘" in text or '"' in text:
                out.append(f"{at}: use straight apostrophes and no double quotes")
                break
        if title.lower() in titles:
            out.append(f"{at}: twice")
        titles.add(title.lower())
        months = idea["months"]
        if months is not None and (not months or any(m < 1 or m > 12 for m in months) or len(set(months)) != len(months)):
            out.append(f"{at}: months {months}")
        if idea["area"] is not None and idea["area"] not in place.areas:
            out.append(f"{at}: area {idea['area']!r} isn't one of the place's areas")
        if idea["meal"] is None:
            if idea["area"] is None:
                out.append(f"{at}: a sight needs an area")
            if idea["dayTrip"] and PART[idea["slot"]] != "morning":
                out.append(f"{at}: a day trip starts in the morning (em, m or lm)")
        else:
            if idea["dayTrip"]:
                out.append(f"{at}: a meal can't be a day trip")
            if MEAL_WORDS.search(title):
                out.append(f"{at}: a meal's title doesn't name the meal (the card says it)")
    if not MIN_SIGHTS <= len(sights) <= MAX_SIGHTS:
        out.append(f"{p}: {len(sights)} sights, not {MIN_SIGHTS}-{MAX_SIGHTS}")
    trips = [i for i in sights if i["dayTrip"]]
    if len(trips) > MAX_DAY_TRIPS:
        out.append(f"{p}: {len(trips)} day trips, more than {MAX_DAY_TRIPS}")
    for meal in ("breakfast", "lunch", "dinner"):
        mine = [i for i in place.ideas if i["meal"] == meal]
        if not MIN_MEALS <= len(mine) <= MAX_MEALS:
            out.append(f"{p}: {len(mine)} {meal} picks, not {MIN_MEALS}-{MAX_MEALS}")
        anywhere = [i for i in mine if i["area"] is None and i["months"] is None]
        if len(anywhere) < MIN_ANYWHERE_MEALS:
            out.append(f"{p}: {len(anywhere)} year-round {meal} picks that work anywhere, not {MIN_ANYWHERE_MEALS}+")
        if sum(1 for i in mine if i["months"] is not None) > MAX_SEASONAL_MEALS:
            out.append(f"{p}: more than {MAX_SEASONAL_MEALS} seasonal {meal} pick")
    steady = [i for i in sights if i["months"] is None and not i["dayTrip"]]
    counts = {part: sum(1 for i in steady if PART[i["slot"]] == part) for part in ("morning", "afternoon", "evening")}
    at_afternoon = sum(1 for i in steady if i["slot"] == "afternoon")
    for part, least in (("morning", MIN_MORNING_SIGHTS), ("afternoon", MIN_AFTERNOON_SIGHTS), ("evening", MIN_EVENING_SIGHTS)):
        if counts[part] < least:
            out.append(f"{p}: {counts[part]} year-round {part} sights (not day trips), not {least}+")
    if at_afternoon < MIN_AT_AFTERNOON:
        out.append(f"{p}: {at_afternoon} year-round sights at afternoon (a), not {MIN_AT_AFTERNOON}+")
    for area in place.areas:
        if not any(i["area"] == area for i in sights):
            out.append(f"{p}: area {area!r} has no sight")
    return out


def coverage(place, v1):
    """Every v1 idea of the place comes back (its title, or a `was`) or has a removal line."""
    out = []
    kept = {i["title"] for i in place.ideas} | {i["was"] for i in place.ideas if i["was"]} | {t for t, _ in place.removed}
    for item in v1.get(place.pid, []):
        if item["title"] not in kept:
            out.append(f"{place.pid}: v1 idea {item['title']!r} is neither kept, reworded (was) nor removed (-)")
    v1_titles = {i["title"] for i in v1.get(place.pid, [])}
    for idea in place.ideas:
        if idea["was"] and idea["was"] not in v1_titles:
            out.append(f"{place.pid}: was {idea['was']!r} isn't a v1 title")
    for title, _ in place.removed:
        if title not in v1_titles:
            out.append(f"{place.pid}: removed {title!r} isn't a v1 title")
    return out


def load_v1(path):
    data = json.loads(Path(path).read_text(encoding="utf-8"))
    if data.get("version") != 1:
        sys.exit(f"{path}: not a version 1 ideas file")
    return data["ideas"]


def export_v1(out_dir):
    current = json.loads(IDEAS.read_text(encoding="utf-8"))
    if current.get("version") != 1:
        sys.exit(f"{IDEAS} is version {current.get('version')}, not 1: export from a v1 copy")
    out = Path(out_dir)
    out.mkdir(parents=True, exist_ok=True)
    (out / "v1.json").write_text(IDEAS.read_text(encoding="utf-8"), encoding="utf-8", newline="\n")
    for place in guide():
        pid = place["id"]
        styles = ", ".join(f"{k} {v}" for k, v in sorted(place["styles"].items(), key=lambda kv: -kv[1]))
        lines = [
            f"# {place['name']}, {place['country']} · {place['iata']} · styles: {styles}",
            f"# pitch: {place['pitch']}",
            "# v1's ideas, in the v2 line format: code|title|note|style|months|area|trip|check|was",
            f"@{pid}",
            "=",
        ]
        for idea in current["ideas"][pid]:
            months = ",".join(str(m) for m in idea.get("months", []))
            flag = V1_FLAGS.get((pid, idea["title"]), "")
            style = STYLE_CODES.get(idea.get("style"), "")
            lines.append(f"{CODES[idea['slot']]}|{idea['title']}|{idea.get('note', '')}|{style}|{months}||||{flag}")
        (out / f"{pid}.txt").write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")
    print(f"exported {len(guide())} places to {out}")


def idea_json(idea):
    record = {"title": idea["title"]}
    if idea["note"]:
        record["note"] = idea["note"]
    record["slot"] = idea["slot"]
    if idea["style"]:
        record["style"] = idea["style"]
    if idea["months"]:
        record["months"] = sorted(idea["months"])
    if idea["area"]:
        record["area"] = idea["area"]
    if idea["meal"]:
        record["meal"] = idea["meal"]
    if idea["dayTrip"]:
        record["dayTrip"] = True
    return record


def write_json(places):
    """ideas.json v2: 2-space indent, a place's areas on one line, one idea a line, places in the guide's order."""
    lines = ["{", f'  "version": {VERSION},', '  "areas": {']
    for n, place in enumerate(places):
        comma = "," if n < len(places) - 1 else ""
        lines.append(f'    "{place.pid}": {json.dumps(place.areas, ensure_ascii=False)}{comma}')
    lines += ["  },", '  "ideas": {']
    for n, place in enumerate(places):
        lines.append(f'    "{place.pid}": [')
        for k, idea in enumerate(place.ideas):
            comma = "," if k < len(place.ideas) - 1 else ""
            lines.append("      " + json.dumps(idea_json(idea), ensure_ascii=False) + comma)
        lines.append("    ]" + ("," if n < len(places) - 1 else ""))
    lines += ["  }", "}", ""]
    return "\n".join(lines)


def from_json(data):
    """The committed JSON read back into Places (checks and flags aren't stored)."""
    places = []
    for pid, items in data["ideas"].items():
        place = Place(pid)
        place.areas = list(data["areas"].get(pid, []))
        for item in items:
            place.ideas.append({"title": item["title"], "note": item.get("note"), "slot": item["slot"],
                                "style": item.get("style"), "months": item.get("months"), "area": item.get("area"),
                                "meal": item.get("meal"), "dayTrip": item.get("dayTrip", False), "check": None,
                                "was": None})
        places.append(place)
    return places


def months_text(months):
    return ", ".join(MONTHS[m - 1] for m in sorted(months)) if months else ""


def write_review(places, names, v1=None):
    sights_total = sum(1 for p in places for i in p.ideas if i["meal"] is None)
    meals_total = sum(1 for p in places for i in p.ideas if i["meal"] is not None)
    flags = [(p, i) for p in places for i in p.ideas if i["check"]]
    md = [
        "# Chupi's ideas: the draft for review (D57, D58)",
        "",
        "`app/src/main/assets/finder/ideas.json` holds what offline Plan my trip lays out with no network (`GuidePlanner`): "
        f"{sights_total} sights and {meals_total} meal picks for the guide's {len(places)} places, each place split into "
        "areas (neighborhoods, or a day trip's town).",
        "",
        "- **A day:** breakfast, a morning sight, lunch, an afternoon sight and dinner; Day 1 starts with check-in (after "
        "the landing for a trip with a flight), and the last day ends with check-out before the flight home.",
        "- **Meals follow the day's sights:** lunch and dinner come from the area of that day's sights when a pick is "
        "there, else from the picks that work anywhere, else a plain line (\"A bite in Belém\").",
        "- **A day trip** takes a full day: breakfast, the trip, a meal in its town, dinner back in the city.",
        "- **Seasonal** ideas and picks (months given) only show on days in those months.",
        "",
        "They're Claude's draft from general travel knowledge, for your review. The rules the app checks (`IdeasCodec`, "
        "`BundledIdeasTest`) and this page come from `tools/finder_ideas/build_ideas.py`. A meal's title never names the "
        "meal: the card already says Breakfast, Lunch or Dinner.",
        "",
        "## ⚑ Check these first",
        "",
    ]
    if flags:
        for place, idea in flags:
            why = idea["check"][0].upper() + idea["check"][1:]
            md.append(f"- **{names[place.pid]}:** {idea['title']}. {why.rstrip('.')}.")
    else:
        md.append("- Nothing flagged.")
    md.append("")
    for place in places:
        sights = [i for i in place.ideas if i["meal"] is None]
        meals = [i for i in place.ideas if i["meal"] is not None]
        md.append(f"## {names[place.pid]} ({len(sights)} sights, {len(meals)} meals)")
        md.append("")
        md.append("**Areas:** " + ", ".join(place.areas))
        md.append("")
        v1_titles = {i["title"] for i in v1.get(place.pid, [])} if v1 else None

        def changed(idea):
            if v1_titles is None:
                return ""
            if idea["was"]:
                return f"reworded from \"{idea['was']}\""
            return "" if idea["title"] in v1_titles else "new"

        md.append("| Time | Sight | Note | Area | Style | Months | Changed |")
        md.append("| --- | --- | --- | --- | --- | --- | --- |")
        for idea in sights:
            flag = "⚑ " if idea["check"] else ""
            trip = " (day trip)" if idea["dayTrip"] else ""
            md.append(f"| {SLOT_NAMES[idea['slot']]} | {flag}{idea['title']}{trip} | {idea['note'] or ''} | {idea['area']} | "
                      f"{idea['style'] or ''} | {months_text(idea['months'])} | {changed(idea)} |")
        md.append("")
        md.append("| Meal | Pick | Note | Area | Months | Changed |")
        md.append("| --- | --- | --- | --- | --- | --- |")
        for meal in ("breakfast", "lunch", "dinner"):
            for idea in (i for i in meals if i["meal"] == meal):
                flag = "⚑ " if idea["check"] else ""
                md.append(f"| {meal.capitalize()} | {flag}{idea['title']} | {idea['note'] or ''} | {idea['area'] or 'Anywhere'} | "
                          f"{months_text(idea['months'])} | {changed(idea)} |")
        if place.removed:
            md.append("")
            md.append("**Removed from v1:** " + "; ".join(f"{t} ({why})" for t, why in place.removed))
        md.append("")
    return "\n".join(md)


def check(files, v1_path):
    v1 = load_v1(v1_path) if v1_path else None
    failed = 0
    for path in files:
        place, errors = parse_file(path)
        if place is not None:
            errors += problems(place)
            if v1 is not None:
                errors += coverage(place, v1)
        if errors:
            failed += 1
            print("\n".join(errors))
        else:
            sights = sum(1 for i in place.ideas if i["meal"] is None)
            print(f"ok: {place.pid}: {len(place.areas)} areas, {sights} sights, {len(place.ideas) - sights} meals")
    return failed


def merge(draft_dir, v1_path):
    order = [p["id"] for p in guide()]
    names = {p["id"]: p["name"] for p in guide()}
    v1 = load_v1(v1_path) if v1_path else None
    places, errors = [], []
    for pid in order:
        path = Path(draft_dir) / f"{pid}.txt"
        if not path.exists():
            errors.append(f"{pid}: no file {path}")
            continue
        place, file_errors = parse_file(path)
        errors += file_errors
        if place is None:
            continue
        if place.pid != pid:
            errors.append(f"{path.name}: @{place.pid}, not @{pid}")
        errors += problems(place)
        if v1 is not None:
            errors += coverage(place, v1)
        places.append(place)
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    IDEAS.write_text(write_json(places), encoding="utf-8", newline="\n")
    REVIEW.parent.mkdir(parents=True, exist_ok=True)
    REVIEW.write_text(write_review(places, names, v1), encoding="utf-8", newline="\n")
    sights = sum(1 for p in places for i in p.ideas if i["meal"] is None)
    meals = sum(1 for p in places for i in p.ideas if i["meal"] is not None)
    print(f"ok: {len(places)} places, {sights} sights, {meals} meals; wrote {IDEAS.relative_to(ROOT)} and {REVIEW.relative_to(ROOT)}")


def self_test():
    text = IDEAS.read_text(encoding="utf-8")
    data = json.loads(text)
    errors = []
    if data.get("version") != VERSION:
        sys.exit(f"{IDEAS}: version {data.get('version')}, not {VERSION}")
    order = [p["id"] for p in guide()]
    if list(data["ideas"].keys()) != order:
        errors.append("ideas: the places aren't the guide's, in its order")
    if list(data["areas"].keys()) != order:
        errors.append("areas: the places aren't the guide's, in its order")
    places = from_json(data)
    for place in places:
        errors += problems(place)
    if write_json(places) != text:
        errors.append(f"{IDEAS.name} isn't in this tool's format (2-space indent, one idea a line)")
    review = REVIEW.read_text(encoding="utf-8") if REVIEW.exists() else ""
    missing = [i["title"] for p in places for i in p.ideas if i["title"] not in review]
    if missing:
        errors.append(f"{REVIEW.name} lacks {len(missing)} titles, e.g. {missing[0]!r}: merge again")
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    sights = sum(1 for p in places for i in p.ideas if i["meal"] is None)
    print(f"ok: {len(places)} places, {sights} sights, {sum(len(p.ideas) for p in places) - sights} meals")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    group = parser.add_mutually_exclusive_group(required=True)
    group.add_argument("--export-v1", metavar="DIR")
    group.add_argument("--check", nargs="+", metavar="FILE")
    group.add_argument("--merge", metavar="DIR")
    group.add_argument("--self-test", action="store_true")
    parser.add_argument("--v1", metavar="V1_JSON", help="a version 1 ideas.json, to check every v1 idea is accounted for")
    args = parser.parse_args()
    if args.export_v1:
        export_v1(args.export_v1)
    elif args.check:
        sys.exit(1 if check(args.check, args.v1) else 0)
    elif args.merge:
        merge(args.merge, args.v1)
    else:
        self_test()


if __name__ == "__main__":
    main()
