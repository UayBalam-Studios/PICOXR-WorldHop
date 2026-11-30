#!/usr/bin/env python3
"""World Hop in Simplified Chinese (D59): exports what to translate, checks drafts and merges them.

The English is the source and stays where it is; the Chinese is written beside it:
- app/src/main/res/values/strings.xml          -> app/src/main/res/values-b+zh+Hans/strings.xml
  (each string's English hash in tools/l10n/data/strings.zh-Hans.src.tsv)
- app/src/main/assets/finder/places.json       -> app/src/main/assets/finder/places.zh-Hans.json
- app/src/main/assets/finder/ideas.json        -> app/src/main/assets/finder/ideas.zh-Hans.json
- app/src/main/assets/landmarks/shelf.json and landmarks.json -> app/src/main/assets/landmarks/shelf.zh-Hans.json

Every translation records the first 8 hex digits of SHA-256 over the English it was made from (`src`), so a changed
English line shows as stale here and fails the app's tests until its Chinese is updated (the human's choice).

    python3 -I tools/l10n/build_l10n.py --export [--stale] [--batches N]   # batches into tools/input/l10n/zh-Hans/
    python3 -I tools/l10n/build_l10n.py --check <draft files>              # each draft against the rules
    python3 -I tools/l10n/build_l10n.py --merge <draft files>              # drafts over the committed Chinese
    python3 -I tools/l10n/build_l10n.py --self-test                        # the committed Chinese against the English

A draft is plain text, one block per entry:

    # context: the strings.xml comment, or what the field is
    @string|plan_book
    en: Book on Google Flights
    zh: 在 Google 航班上预订
    !: an optional note for the reviewer

Plurals show en.one and en.other and take zh.other only (Chinese has one form). Keys: string|<name>,
plural|<name>, place|<id>|name|country|pitch|peakN, area|<place>|<English area>, idea|<place>|<English title>|title or
note, city|<id>|name|place|label:<IATA>, landmark|<id>, fact|<id>. Python 3 standard library only.
"""

import argparse
import csv
import hashlib
import json
import os
import re
import sys
import unicodedata
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DATA = os.path.join(ROOT, "tools", "l10n", "data")
GLOSSARY = os.path.join(ROOT, "tools", "l10n", "glossary.zh-Hans.tsv")
RARE_HANS = os.path.join(DATA, "rare_hans.txt")
MAINLAND_NAMES = os.path.join(DATA, "mainland_names.tsv")
STRINGS_SRC = os.path.join(DATA, "strings.zh-Hans.src.tsv")
DRAFTS = os.path.join(ROOT, "tools", "input", "l10n", "zh-Hans")
REVIEW_DIR = os.path.join(ROOT, "docs", "evidence", "d59-zh")

EN_STRINGS = os.path.join(ROOT, "app", "src", "main", "res", "values", "strings.xml")
ZH_STRINGS = os.path.join(ROOT, "app", "src", "main", "res", "values-b+zh+Hans", "strings.xml")
GUIDE = os.path.join(ROOT, "app", "src", "main", "assets", "finder", "places.json")
ZH_GUIDE = os.path.join(ROOT, "app", "src", "main", "assets", "finder", "places.zh-Hans.json")
IDEAS = os.path.join(ROOT, "app", "src", "main", "assets", "finder", "ideas.json")
ZH_IDEAS = os.path.join(ROOT, "app", "src", "main", "assets", "finder", "ideas.zh-Hans.json")
SHELF = os.path.join(ROOT, "app", "src", "main", "assets", "landmarks", "shelf.json")
LANDMARKS = os.path.join(ROOT, "app", "src", "main", "assets", "landmarks", "landmarks.json")
ZH_SHELF = os.path.join(ROOT, "app", "src", "main", "assets", "landmarks", "shelf.zh-Hans.json")

LANGUAGE = "zh-Hans"
OVERLAY_VERSION = 1
HASH_LENGTH = 8

# The resource that tells the app which language Android chose: "en" in English, this in Chinese. Not a translation.
LOCALE_KEYS = {"ui_language": "zh-Hans"}

# Limits in columns (a Han character is two), the content codecs' own (FinderConfig, ItineraryConfig, ShelfConfig).
LIMITS = {
    "place.name": 32,
    "place.country": 32,
    "place.pitch": 90,
    "place.peak": 40,
    "area": 24,
    "idea.title": 60,
    "idea.note": 40,
    "city.name": 32,
    "city.place": 48,
    "city.label": 24,
    "landmark": 60,
    "fact": 60,
}

# Words a translation may keep in Latin letters: names, units, codes and standards.
PROTECTED = [
    "World Hop", "Chupi", "PICO", "Claude", "Google", "SerpApi", "PromptLayer", "Wikidata", "OurAirports", "NASA",
    "GEBCO", "Wikivoyage", "CC BY-SA", "CC0", "Blue Marble", "OpenStreetMap", "Wi-Fi", "AI", "IATA", "Anthropic",
    # D60: how Anthropic's API keys start, quoted in the key sheet.
    "sk-ant-",
]
LATIN_ALLOWED = {
    "km", "mi", "C", "F", "AM", "PM", "UTC", "USD", "MXN", "CNY", "EUR", "OK", "3D", "2D", "GPS", "VR", "XR", "App", "BY",
    "SA", "CC", "ID", "DM", "Mono", "Inter", "Space", "Pro", "OS", "Sonnet", "Haiku", "Opus", "API", "JSON",
}
MEAL_WORDS = re.compile(r"早餐|早饭|午餐|午饭|晚餐|晚饭|宵夜|早午餐")
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[sdfxXc%]")
DIGITS = re.compile(r"\d+")
IATA = re.compile(r"(?<![A-Za-z])[A-Z]{3}(?![A-Za-z])")
LATIN_WORD = re.compile(r"[A-Za-z][A-Za-z'’\-]*")
KANA = re.compile(r"[\u3040-\u30ff\u31f0-\u31ff]")
FULLWIDTH_ASCII = re.compile(r"[\uff01-\uff5e]")
# Full-width punctuation Chinese text uses, which FULLWIDTH_ASCII would otherwise refuse.
FULLWIDTH_PUNCTUATION = set("，。！？：；（）、")


# ------------------------------------------------------------------------------------------------- basics


def src_hash(text):
    return hashlib.sha256(text.encode("utf-8")).hexdigest()[:HASH_LENGTH]


def is_han(ch):
    return "\u4e00" <= ch <= "\u9fff" or "\u3400" <= ch <= "\u4dbf" or "\U00020000" <= ch <= "\U0003134f"


def columns(text):
    return sum(2 if unicodedata.east_asian_width(ch) in ("W", "F") else 1 for ch in text)


def read_rare_hans():
    allowed = set()
    with open(RARE_HANS, encoding="utf-8") as f:
        for line in f:
            allowed.update(ch for ch in line.split("#", 1)[0] if is_han(ch))
    return allowed


def read_mainland_names():
    pairs = []
    with open(MAINLAND_NAMES, encoding="utf-8") as f:
        for row in csv.reader(f, delimiter="\t"):
            if row and not row[0].startswith("#") and row[0] != "other":
                pairs.append((re.compile(row[0]), row[1]))
    return pairs


def read_glossary():
    """[(English, Chinese, must)]: a must term in an English text has to be in its translation."""
    terms = []
    with open(GLOSSARY, encoding="utf-8") as f:
        for row in csv.reader(f, delimiter="\t"):
            if not row or row[0].startswith("#") or row[0] == "en":
                continue
            terms.append((row[0], row[1], len(row) > 2 and row[2] == "must"))
    return terms


# ---------------------------------------------------------------------------------- Android string values


def unescape_android(text):
    """What Android shows for a string's text (entities already decoded): its quotes and backslash escapes."""
    if len(text) >= 2 and text.startswith('"') and text.endswith('"') and not text.endswith('\\"'):
        body = text[1:-1]
    else:
        # ASCII whitespace only, as Android and the Kotlin tests collapse it.
        body = re.sub(r"[ \t\n\r\f\v]+", " ", text).strip(" \t\n\r\f\v")
    out = []
    i = 0
    while i < len(body):
        ch = body[i]
        if ch == "\\" and i + 1 < len(body):
            nxt = body[i + 1]
            out.append({"n": "\n", "t": "\t", "'": "'", '"': '"', "@": "@", "?": "?", "\\": "\\"}.get(nxt, nxt))
            i += 2
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def escape_android(text):
    """A value written so Android shows [text]: XML entities, backslash escapes, and quotes around outer spaces."""
    body = text.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t").replace("'", "\\'").replace('"', '\\"')
    body = body.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    if body.startswith("@") or body.startswith("?"):
        body = "\\" + body
    if text != text.strip() or "  " in text:
        body = '"' + body + '"'
    return body


def read_strings(path):
    """[(key, entry)] in the file's order: entry = {kind, name, value or items, translatable, comment}."""
    tree = ET.parse(path, parser=ET.XMLParser(target=ET.TreeBuilder(insert_comments=True)))
    out = []
    comment = None
    for node in tree.getroot():
        if node.tag is ET.Comment:
            comment = (node.text or "").strip()
            continue
        name = node.get("name")
        translatable = node.get("translatable") != "false"
        if node.tag == "string":
            out.append(("string|" + name, {"kind": "string", "name": name, "value": unescape_android(node.text or ""), "translatable": translatable, "comment": comment}))
        elif node.tag == "plurals":
            items = {item.get("quantity"): unescape_android(item.text or "") for item in node.findall("item")}
            out.append(("plural|" + name, {"kind": "plural", "name": name, "items": items, "translatable": translatable, "comment": comment}))
        comment = None
    return out


def plural_source(items):
    return "\u0000".join("%s=%s" % (q, items[q]) for q in sorted(items))


# ----------------------------------------------------------------------------------- the English sources


def english_entries():
    """Every translatable English text: [(key, english, kind, context)], in a stable order."""
    entries = []
    for key, entry in read_strings(EN_STRINGS):
        if not entry["translatable"] or entry["name"] in LOCALE_KEYS:
            continue
        if entry["kind"] == "string":
            entries.append((key, entry["value"], "string", entry["comment"]))
        else:
            entries.append((key, entry["items"], "plural", entry["comment"]))
    guide = load_json(GUIDE)
    for place in guide["places"]:
        pid = place["id"]
        entries.append(("place|%s|name" % pid, place["name"], "place.name", "a place in Chupi's guide (%s, flies into %s)" % (place["country"], place["iata"])))
        entries.append(("place|%s|country" % pid, place["country"], "place.country", "the country of %s" % place["name"]))
        entries.append(("place|%s|pitch" % pid, place["pitch"], "place.pitch", "the pick card's one line about %s" % place["name"]))
        for n, peak in enumerate(place.get("peaks", [])):
            entries.append(("place|%s|peak%d" % (pid, n), peak["what"], "place.peak", "what peaks in %s %s to %s, lowercase, after \"best for\"" % (place["name"], peak["from"], peak["to"])))
    ideas = load_json(IDEAS)
    names = {p["id"]: p["name"] for p in guide["places"]}
    for pid, areas in ideas["areas"].items():
        for area in areas:
            entries.append(("area|%s|%s" % (pid, area), area, "area", "a neighbourhood or town of %s" % names.get(pid, pid)))
    for pid, items in ideas["ideas"].items():
        for idea in items:
            what = "a %s pick" % idea["meal"] if idea.get("meal") else ("a day trip" if idea.get("dayTrip") else "a sight")
            context = "%s in %s, %s%s" % (what, names.get(pid, pid), idea["slot"], (", in " + idea["area"]) if idea.get("area") else "")
            entries.append(("idea|%s|%s|title" % (pid, idea["title"]), idea["title"], "idea.title", context))
            if idea.get("note"):
                entries.append(("idea|%s|%s|note" % (pid, idea["title"]), idea["note"], "idea.note", "the short note under " + idea["title"]))
    shelf = load_json(SHELF)
    landmarks = {lm["id"]: lm for stops in load_json(LANDMARKS)["destinations"].values() for lm in stops}
    for city in shelf["cities"]:
        cid = city["id"]
        entries.append(("city|%s|name" % cid, city["name"], "city.name", "a landmark city on the shelf"))
        entries.append(("city|%s|place" % cid, city["place"], "city.place", "the place line under a landmark of %s" % city["name"]))
        for airport in city["airports"]:
            if airport["label"].strip():
                entries.append(("city|%s|label:%s" % (cid, airport["iata"]), airport["label"], "city.label", "the short name of %s's airport %s" % (city["name"], airport["iata"])))
        for lid in city["landmarks"]:
            entries.append(("landmark|%s" % lid, landmarks[lid]["name"], "landmark", "a landmark in %s" % city["name"]))
    for lid, fact in shelf["facts"].items():
        entries.append(("fact|%s" % lid, fact, "fact", "one fact about %s, one line" % landmarks.get(lid, {}).get("name", lid)))
    return entries


def source_text(english):
    return plural_source(english) if isinstance(english, dict) else english


def load_json(path):
    with open(path, encoding="utf-8") as f:
        return json.load(f)


# ------------------------------------------------------------------------------- the committed Chinese


def committed():
    """The committed translations: {key: (zh, src)}; plurals' zh is a dict with "other"."""
    out = {}
    if os.path.exists(ZH_STRINGS) and os.path.exists(STRINGS_SRC):
        hashes = {}
        with open(STRINGS_SRC, encoding="utf-8") as f:
            for row in csv.reader(f, delimiter="\t"):
                if row and row[0] != "key":
                    hashes[row[0]] = row[1]
        for key, entry in read_strings(ZH_STRINGS):
            if entry["name"] in LOCALE_KEYS:
                continue
            zh = entry["value"] if entry["kind"] == "string" else entry["items"]
            out[key] = (zh, hashes.get(key))
    if os.path.exists(ZH_GUIDE):
        data = load_json(ZH_GUIDE)
        for pid, place in data["places"].items():
            for field in ("name", "country", "pitch"):
                if field in place:
                    out["place|%s|%s" % (pid, field)] = (place[field]["zh"], place[field]["src"])
            for n, peak in enumerate(place.get("peaks", [])):
                out["place|%s|peak%d" % (pid, n)] = (peak["zh"], peak["src"])
    if os.path.exists(ZH_IDEAS):
        data = load_json(ZH_IDEAS)
        for pid, areas in data["areas"].items():
            for area, value in areas.items():
                out["area|%s|%s" % (pid, area)] = (value["zh"], value["src"])
        for pid, items in data["ideas"].items():
            for title, fields in items.items():
                for field, value in fields.items():
                    out["idea|%s|%s|%s" % (pid, title, field)] = (value["zh"], value["src"])
    if os.path.exists(ZH_SHELF):
        data = load_json(ZH_SHELF)
        for cid, city in data["cities"].items():
            for field in ("name", "place"):
                if field in city:
                    out["city|%s|%s" % (cid, field)] = (city[field]["zh"], city[field]["src"])
            for iata, value in city.get("labels", {}).items():
                out["city|%s|label:%s" % (cid, iata)] = (value["zh"], value["src"])
        for lid, value in data["landmarks"].items():
            out["landmark|%s" % lid] = (value["zh"], value["src"])
        for lid, value in data["facts"].items():
            out["fact|%s" % lid] = (value["zh"], value["src"])
    return out


# ------------------------------------------------------------------------------------------------ drafts


def read_draft(path):
    """{key: {"zh": text or {"other": text}, "en": as written, "note": text}} and parse problems."""
    entries, problems = {}, []
    key = None
    with open(path, encoding="utf-8") as f:
        for number, raw in enumerate(f, 1):
            line = raw.rstrip("\n")
            if not line.strip() or line.startswith("#"):
                continue
            if line.startswith("@"):
                key = line[1:].strip()
                if key in entries:
                    problems.append("%s:%d: %s twice" % (path, number, key))
                entries[key] = {"zh": None, "en": None, "note": None}
                continue
            if key is None:
                problems.append("%s:%d: a line before any @key" % (path, number))
                continue
            label, sep, value = line.partition(":")
            if not sep:
                problems.append("%s:%d: no label" % (path, number))
                continue
            value = value[1:] if value.startswith(" ") else value
            value = value.replace("\\n", "\n")
            if label == "zh":
                entries[key]["zh"] = value
            elif label == "zh.other":
                entries[key]["zh"] = {"other": value}
            elif label in ("en", "en.one", "en.other", "en.zero", "en.few", "en.many", "en.two"):
                entries[key]["en"] = (entries[key]["en"] or "") + ("" if entries[key]["en"] is None else "\u0000") + value
            elif label == "!":
                entries[key]["note"] = value
            else:
                problems.append("%s:%d: unknown label %r" % (path, number, label))
    return entries, problems


def write_batch(path, title, items):
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write("# World Hop, Simplified Chinese (D59): %s\n" % title)
        f.write("# Fill each zh line (zh.other for plurals). Keep the @ and en lines as they are. A !: line flags a doubt.\n")
        f.write("# Rules: tools/l10n/README.md. Check: python3 -I tools/l10n/build_l10n.py --check <this file>\n\n")
        for key, english, kind, context, existing in items:
            if context:
                f.write("# context: %s\n" % context.replace("\n", " "))
            f.write("@%s\n" % key)
            if isinstance(english, dict):
                for quantity in sorted(english):
                    f.write("en.%s: %s\n" % (quantity, english[quantity].replace("\n", "\\n")))
                f.write("zh.other: %s\n\n" % ((existing or {}).get("other", "") if isinstance(existing, dict) else "").replace("\n", "\\n"))
            else:
                f.write("en: %s\n" % english.replace("\n", "\\n"))
                f.write("zh: %s\n\n" % (existing or "").replace("\n", "\\n"))


# ----------------------------------------------------------------------------------------------- checks


def entry_problems(key, english, kind, zh, rare, pairs, glossary):
    """Why [zh] can't stand for [english], or nothing."""
    problems = []
    if isinstance(english, dict):
        if not isinstance(zh, dict) or not zh.get("other", "").strip():
            return ["no zh.other"]
        texts = [(english.get("other", ""), zh["other"])]
    else:
        if not isinstance(zh, str) or not zh.strip():
            return ["no zh"]
        texts = [(english, zh)]
    for en, text in texts:
        if sorted(PLACEHOLDER.findall(en)) != sorted(PLACEHOLDER.findall(text)):
            problems.append("placeholders %s, not %s" % (PLACEHOLDER.findall(text), PLACEHOLDER.findall(en)))
        en_bare, zh_bare = PLACEHOLDER.sub(" ", en), PLACEHOLDER.sub(" ", text)
        for run in DIGITS.findall(en_bare):
            if run not in DIGITS.findall(zh_bare):
                problems.append("the number %s is missing" % run)
        # Codes (TIJ, HND) stay in the UI's strings; in content three capitals are words (USA, Charles III).
        if kind in ("string", "plural"):
            for code in IATA.findall(en_bare):
                if code not in zh_bare and code not in ("ISO",):
                    problems.append("the code %s is missing" % code)
        for word in PROTECTED:
            if word in en and word not in text and not (word == "Wikivoyage" and "维基导游" in text):
                problems.append("%r is missing" % word)
        for ch in text:
            if is_han(ch) and ch not in rare:
                try:
                    ch.encode("gb2312")
                except UnicodeEncodeError:
                    problems.append("%r isn't a Simplified character World Hop uses (GB2312 or rare_hans.txt)" % ch)
        if KANA.search(text):
            problems.append("kana")
        for ch in FULLWIDTH_ASCII.findall(text):
            if ch not in FULLWIDTH_PUNCTUATION:
                problems.append("full-width %r" % ch)
        for pattern, mainland in pairs:
            if pattern.search(text):
                problems.append("%r is Taiwan or Hong Kong usage: the mainland writes %r" % (pattern.pattern, mainland))
        # The UI's strings keep no English word; content may keep a proper name the English has (a dish, a street).
        content = kind not in ("string", "plural")
        leftovers = [
            w
            for w in LATIN_WORD.findall(zh_bare)
            if len(w) >= 3 and w not in LATIN_ALLOWED and not any(w in p for p in PROTECTED) and not IATA.fullmatch(w) and not (content and w in en_bare)
        ]
        if leftovers:
            problems.append("English left in: %s" % ", ".join(sorted(set(leftovers))))
        for term, chinese, must in glossary:
            if must and re.search(r"(?<![A-Za-z])%s(?![A-Za-z])" % re.escape(term), en) and chinese not in text:
                problems.append("the glossary has %r for %r" % (chinese, term))
        if not any(is_han(ch) for ch in text) and not latin_only_ok(en):
            problems.append("no Chinese in it")
    limit = LIMITS.get(kind)
    if limit and columns(texts[0][1]) > limit:
        problems.append("%d columns, over %d" % (columns(texts[0][1]), limit))
    if kind in ("idea.title",) and "\n" in texts[0][1]:
        problems.append("more than one line")
    return problems


def latin_only_ok(en):
    """Texts that may stay all Latin: those with no letters to translate (codes, numbers, names kept as they are)."""
    bare = PLACEHOLDER.sub("", en)
    words = [w for w in LATIN_WORD.findall(bare) if not IATA.fullmatch(w)]
    return not words or all(any(w in p for p in PROTECTED) or w in LATIN_ALLOWED for w in words)


def set_problems(merged, english):
    """Problems across entries: unique idea titles per place, meal titles, and names that must agree."""
    problems = []
    titles = {}
    for key, (zh, _) in merged.items():
        parts = key.split("|")
        if parts[0] == "idea" and parts[-1] == "title":
            titles.setdefault(parts[1], []).append((parts[2], zh))
    ideas = load_json(IDEAS)
    meals = {(pid, idea["title"]) for pid, items in ideas["ideas"].items() for idea in items if idea.get("meal")}
    for pid, pairs in titles.items():
        seen = {}
        for en, zh in pairs:
            if zh in seen:
                problems.append("idea|%s: %r translates both %r and %r" % (pid, zh, seen[zh], en))
            seen[zh] = en
            if (pid, en) in meals and MEAL_WORDS.search(zh):
                problems.append("idea|%s|%s: a meal's title doesn't name the meal (%r)" % (pid, en, zh))
    guide = load_json(GUIDE)
    for place in guide["places"]:
        if place.get("shelf"):
            a = merged.get("place|%s|name" % place["id"], (None, None))[0]
            b = merged.get("city|%s|name" % place["shelf"], (None, None))[0]
            if a and b and a != b:
                problems.append("place|%s is %r but the shelf's city %s is %r" % (place["id"], a, place["shelf"], b))
    return problems


# ------------------------------------------------------------------------------------------------- writing


def write_outputs(merged, english):
    """The Chinese files from [merged] ({key: (zh, src)}), each entry in the English's order."""
    by_key = {key: (en, kind) for key, en, kind, _ in english}
    # strings.xml
    lines = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- D59: World Hop in Simplified Chinese, written by tools/l10n/build_l10n.py from reviewed drafts. Edit the drafts, not this file. -->", "<resources>"]
    src_rows = [("key", "src")]
    for key, entry in read_strings(EN_STRINGS):
        name = entry["name"]
        if name in LOCALE_KEYS:
            lines.append('    <string name="%s">%s</string>' % (name, LOCALE_KEYS[name]))
            continue
        if not entry["translatable"] or key not in merged:
            continue
        zh, src = merged[key]
        if entry["kind"] == "string":
            lines.append('    <string name="%s">%s</string>' % (name, escape_android(zh)))
        else:
            lines.append('    <plurals name="%s">' % name)
            lines.append('        <item quantity="other">%s</item>' % escape_android(zh["other"]))
            lines.append("    </plurals>")
        src_rows.append((key, src))
    lines.append("</resources>")
    os.makedirs(os.path.dirname(ZH_STRINGS), exist_ok=True)
    write_text(ZH_STRINGS, "\n".join(lines) + "\n")
    write_text(STRINGS_SRC, "".join("\t".join(row) + "\n" for row in src_rows))
    # the guide
    places = {}
    for place in load_json(GUIDE)["places"]:
        pid = place["id"]
        out = {}
        for field in ("name", "country", "pitch"):
            key = "place|%s|%s" % (pid, field)
            if key in merged:
                out[field] = cell(merged[key])
        peaks = [cell(merged["place|%s|peak%d" % (pid, n)]) for n in range(len(place.get("peaks", []))) if "place|%s|peak%d" % (pid, n) in merged]
        if peaks:
            out["peaks"] = peaks
        if out:
            places[pid] = out
    write_json(ZH_GUIDE, {"version": OVERLAY_VERSION, "language": LANGUAGE, "places": places})
    # the ideas
    ideas = load_json(IDEAS)
    areas = {}
    for pid, names in ideas["areas"].items():
        found = {area: cell(merged["area|%s|%s" % (pid, area)]) for area in names if "area|%s|%s" % (pid, area) in merged}
        if found:
            areas[pid] = found
    items = {}
    for pid, place_ideas in ideas["ideas"].items():
        found = {}
        for idea in place_ideas:
            fields = {}
            for field in ("title", "note"):
                key = "idea|%s|%s|%s" % (pid, idea["title"], field)
                if key in merged:
                    fields[field] = cell(merged[key])
            if fields:
                found[idea["title"]] = fields
        if found:
            items[pid] = found
    write_json(ZH_IDEAS, {"version": OVERLAY_VERSION, "language": LANGUAGE, "areas": areas, "ideas": items})
    # the shelf
    shelf = load_json(SHELF)
    cities, landmarks, facts = {}, {}, {}
    for city in shelf["cities"]:
        cid = city["id"]
        out = {}
        for field in ("name", "place"):
            key = "city|%s|%s" % (cid, field)
            if key in merged:
                out[field] = cell(merged[key])
        labels = {a["iata"]: cell(merged["city|%s|label:%s" % (cid, a["iata"])]) for a in city["airports"] if "city|%s|label:%s" % (cid, a["iata"]) in merged}
        if labels:
            out["labels"] = labels
        if out:
            cities[cid] = out
        for lid in city["landmarks"]:
            if "landmark|" + lid in merged:
                landmarks[lid] = cell(merged["landmark|" + lid])
    for lid in shelf["facts"]:
        if "fact|" + lid in merged:
            facts[lid] = cell(merged["fact|" + lid])
    write_json(ZH_SHELF, {"version": OVERLAY_VERSION, "language": LANGUAGE, "cities": cities, "landmarks": landmarks, "facts": facts})


def cell(pair):
    zh, src = pair
    return {"zh": zh, "src": src}


def write_json(path, data):
    write_text(path, json.dumps(data, ensure_ascii=False, indent=2) + "\n")


def write_text(path, text):
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def write_review(merged, english, notes, path):
    """The review page: each section's entries, flagged ones (a translator's !: note) first."""
    sections = [
        ("Strings", ("string", "plural")),
        ("Chupi's guide", ("place",)),
        ("The shelf", ("city", "landmark", "fact")),
        ("Chupi's ideas", ("area", "idea")),
    ]
    lines = ["# World Hop in Simplified Chinese: the review (D59)", "", "Drafted for the human's review. A translator's doubt is marked ⚑ and listed first in each section.", ""]
    for title, kinds in sections:
        rows = [(key, en, zh) for key, en, _, _ in english if key.split("|")[0] in kinds for zh in [merged.get(key, (None, None))[0]]]
        flagged = [r for r in rows if r[0] in notes]
        lines += ["## %s (%d, %d flagged)" % (title, len(rows), len(flagged)), "", "| Key | English | Chinese |", "| --- | --- | --- |"]
        for key, en, zh in flagged + [r for r in rows if r[0] not in notes]:
            en_text = en.get("other", "") if isinstance(en, dict) else en
            zh_text = (zh.get("other", "") if isinstance(zh, dict) else zh) if zh else "—"
            mark = "⚑ " + notes[key] + "<br>" if key in notes else ""
            lines.append("| `%s` | %s | %s%s |" % (key.replace("|", "\\|"), md(en_text), mark, md(zh_text)))
        lines.append("")
    write_text(path, "\n".join(lines) + "\n")


def md(text):
    return (text or "").replace("|", "\\|").replace("\n", "<br>")


# --------------------------------------------------------------------------------------------------- main


def status(english, current):
    """Each English entry's state: ok, stale (its English changed) or missing."""
    out = {}
    for key, en, _, _ in english:
        if key not in current:
            out[key] = "missing"
        elif current[key][1] != src_hash(source_text(en)):
            out[key] = "stale"
        else:
            out[key] = "ok"
    return out


def export(english, current, stale_only, batches):
    states = status(english, current)
    groups = [
        ("strings", lambda k: k.startswith(("string|", "plural|"))),
        ("guide_shelf", lambda k: k.startswith(("place|", "city|", "landmark|", "fact|"))),
        ("ideas", lambda k: k.startswith(("area|", "idea|"))),
    ]
    os.makedirs(DRAFTS, exist_ok=True)
    written = []
    for name, wanted in groups:
        items = [(k, en, kind, ctx, current.get(k, (None, None))[0]) for k, en, kind, ctx in english if wanted(k) and (not stale_only or states[k] != "ok")]
        if not items:
            continue
        n = batches if name in ("strings", "ideas") else 1
        if name == "ideas":
            # By place, so a batch holds whole places.
            places = []
            for item in items:
                pid = item[0].split("|")[1]
                if pid not in places:
                    places.append(pid)
            per = max(1, -(-len(places) // n))
            chunks = [[i for i in items if i[0].split("|")[1] in places[s : s + per]] for s in range(0, len(places), per)]
        else:
            per = max(1, -(-len(items) // n))
            chunks = [items[s : s + per] for s in range(0, len(items), per)]
        for index, chunk in enumerate(chunks, 1):
            path = os.path.join(DRAFTS, "%s_%d.txt" % (name, index))
            write_batch(path, "%s, batch %d of %d (%d entries)" % (name, index, len(chunks), len(chunk)), chunk)
            written.append(path)
    for path in written:
        print("wrote " + os.path.relpath(path, ROOT))
    counts = {s: sum(1 for v in states.values() if v == s) for s in ("ok", "stale", "missing")}
    print("entries: %(ok)d ok, %(stale)d stale, %(missing)d missing" % counts)


def check_drafts(paths, english):
    by_key = {key: (en, kind) for key, en, kind, _ in english}
    rare, pairs, glossary = read_rare_hans(), read_mainland_names(), read_glossary()
    problems, drafts = [], {}
    for path in paths:
        entries, parse = read_draft(path)
        problems += parse
        for key, entry in entries.items():
            if key not in by_key:
                problems.append("%s: %s isn't an English entry (any more)" % (os.path.basename(path), key))
                continue
            en, kind = by_key[key]
            written_en = entry["en"]
            current_en = "\u0000".join(en[q] for q in sorted(en)) if isinstance(en, dict) else en
            if written_en is not None and written_en != current_en:
                problems.append("%s: %s: its English changed since the export" % (os.path.basename(path), key))
                continue
            for p in entry_problems(key, en, kind, entry["zh"], rare, pairs, glossary):
                problems.append("%s: %s: %s" % (os.path.basename(path), key, p))
            drafts[key] = entry
    return problems, drafts


def main():
    parser = argparse.ArgumentParser(description="World Hop's Simplified Chinese: export, check, merge, self-test (D59).")
    parser.add_argument("--export", action="store_true", help="write translation batches into tools/input/l10n/zh-Hans/")
    parser.add_argument("--stale", action="store_true", help="with --export: only stale and missing entries")
    parser.add_argument("--batches", type=int, default=3, help="with --export: how many batches for strings and for ideas")
    parser.add_argument("--check", nargs="+", metavar="DRAFT", help="check drafts against the rules")
    parser.add_argument("--merge", nargs="+", metavar="DRAFT", help="merge checked drafts over the committed Chinese")
    parser.add_argument("--self-test", action="store_true", help="check the committed Chinese against the English")
    args = parser.parse_args()
    english = english_entries()
    if args.export:
        export(english, committed(), args.stale, args.batches)
    if args.check:
        problems, drafts = check_drafts(args.check, english)
        for p in problems:
            print("FAIL " + p)
        print("%d entries checked, %d problems" % (len(drafts), len(problems)))
        if problems:
            sys.exit(1)
    if args.merge:
        problems, drafts = check_drafts(args.merge, english)
        if problems:
            for p in problems:
                print("FAIL " + p)
            sys.exit(1)
        merged = dict(committed())
        notes = {}
        by_key = {key: en for key, en, _, _ in english}
        for key, entry in drafts.items():
            merged[key] = (entry["zh"], src_hash(source_text(by_key[key])))
            if entry["note"]:
                notes[key] = entry["note"]
        valid = {key for key, _, _, _ in english}
        merged = {k: v for k, v in merged.items() if k in valid}
        for p in set_problems(merged, english):
            print("FAIL " + p)
            problems.append(p)
        if problems:
            sys.exit(1)
        write_outputs(merged, english)
        notes_path = os.path.join(DATA, "review_notes.zh-Hans.tsv")
        old_notes = {}
        if os.path.exists(notes_path):
            with open(notes_path, encoding="utf-8") as f:
                old_notes = {row[0]: row[1] for row in csv.reader(f, delimiter="\t") if row and row[0] != "key"}
        old_notes.update(notes)
        old_notes = {k: v for k, v in old_notes.items() if k in valid}
        write_text(notes_path, "key\tnote\n" + "".join("%s\t%s\n" % (k, v.replace("\t", " ")) for k, v in sorted(old_notes.items())))
        write_review(merged, english, old_notes, os.path.join(REVIEW_DIR, "03_review.md"))
        print("merged %d drafts; %d entries in all" % (len(drafts), len(merged)))
    if args.self_test:
        failures = self_test(english)
        for f in failures:
            print("FAIL " + f)
        if failures:
            sys.exit(1)
        print("self-test OK")
    if not (args.export or args.check or args.merge or args.self_test):
        parser.error("give --export, --check, --merge or --self-test")


def self_test(english):
    failures = []
    current = committed()
    states = status(english, current)
    for key, state in states.items():
        if state != "ok":
            failures.append("%s is %s" % (key, state))
    rare, pairs, glossary = read_rare_hans(), read_mainland_names(), read_glossary()
    for key, en, kind, _ in english:
        if key in current:
            for p in entry_problems(key, en, kind, current[key][0], rare, pairs, glossary):
                failures.append("%s: %s" % (key, p))
    failures += set_problems(current, english)
    # The written files must be what the tool writes from them.
    if os.path.exists(ZH_STRINGS):
        before = {p: open(p, encoding="utf-8").read() for p in (ZH_STRINGS, STRINGS_SRC, ZH_GUIDE, ZH_IDEAS, ZH_SHELF) if os.path.exists(p)}
        valid = {key for key, _, _, _ in english}
        write_outputs({k: v for k, v in current.items() if k in valid}, english)
        for p, text in before.items():
            if open(p, encoding="utf-8").read() != text:
                failures.append("%s isn't in the tool's format" % os.path.relpath(p, ROOT))
                write_text(p, text)
    return failures


if __name__ == "__main__":
    main()
