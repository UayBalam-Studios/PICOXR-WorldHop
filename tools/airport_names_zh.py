"""Airports' names in Simplified Chinese for World Hop (D59), for tools/build_airports.py --zh-names.

Sources, both free to use:
- Wikidata (CC0): each airport's labels (zh-cn, zh-hans, zh-sg, zh-my, zh), its Chinese Wikipedia article and the
  cities it serves (P931), with theirs;
- Chinese Wikipedia: the mainland (zh-cn) form of those articles' titles (the API's varianttitles).

Each airport is joined to Wikidata through OurAirports' wikipedia_link (the article's Wikidata item), else through
its ICAO (P239) or IATA (P238) code on an item within JOIN_KM of it.

refresh() queries both and writes a trimmed snapshot, tools/l10n/data/wikidata_airports_zh.jsonl (one JSON object per
airport, after a _meta line); build() turns the snapshot and the reviewed overrides into airports.zh-Hans.tsv (iata,
city, name, aliases) offline, so a rebuild needs no network. Python 3 standard library only.

A name must be Simplified Chinese as the mainland writes it: every Han character in GB2312 or tools/l10n/data/
rare_hans.txt, and no Taiwan or Hong Kong transliteration from tools/l10n/data/mainland_names.tsv (replaced by the
mainland's, and listed for review).
"""

import csv
import hashlib
import io
import json
import math
import os
import re
import time
import unicodedata
import urllib.error
import urllib.parse
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA_DIR = os.path.join(ROOT, "tools", "l10n", "data")
SNAPSHOT = os.path.join(DATA_DIR, "wikidata_airports_zh.jsonl")
OVERRIDES = os.path.join(DATA_DIR, "airport_names_overrides.zh-Hans.tsv")
RARE_HANS = os.path.join(DATA_DIR, "rare_hans.txt")
MAINLAND_NAMES = os.path.join(DATA_DIR, "mainland_names.tsv")

TSV_NAME = "airports.zh-Hans.tsv"
META_NAME = "airports.zh-Hans_meta.json"
HEADER = ("iata", "city", "name", "aliases")
OVERRIDE_HEADER = ("iata", "city", "name", "aliases", "why")

WIKIDATA_SPARQL = "https://query.wikidata.org/sparql"
WIKIPEDIA_API = "https://{lang}.wikipedia.org/w/api.php"
# A generic client name: no person or project travels with the requests.
USER_AGENT = "airport-names-zh-snapshot/1.0 (build-time data tool; Python urllib)"
TITLES_PER_REQUEST = 50
ITEMS_PER_QUERY = 150
CODES_PER_QUERY = 100
PAUSE_S = 1.0
TIMEOUT_S = 90
RETRIES = 4
JOIN_KM = 25.0
MAX_ALIASES = 3
AIRPORT_WORDS = ("机场", "航空站", "空港", "航站", "飞行场", "基地", "停机坪", "直升机")
# Cities as travellers name them where Wikidata names the administrative unit: Tokyo is 东京, not 东京都.
CITY_FIXES = {"东京都": "东京"}
AIRPORT_SUFFIX = "机场"
LATIN_RUN = re.compile(r"[A-Za-z\u00c0-\u00ff]{4,}")

# Label languages in the order a name is taken from them; zh is often Traditional, so it comes last and is flagged.
LABEL_LANGS = ("zh-cn", "zh-hans", "zh-sg", "zh-my", "zh")
SPARQL_LANG_VARS = {"zh-cn": "Zhcn", "zh-hans": "Zhhans", "zh-sg": "Zhsg", "zh-my": "Zhmy", "zh": "Zh"}

# Characters a name may hold besides Han: Latin letters and digits, and the punctuation Chinese names use.
OTHER_ALLOWED = re.compile(r"[A-Za-z0-9\u00c0-\u00ff ·\-－–—/()（）'’.&]")
# Dots that write a transliteration's word break, in Taiwan's and Japan's forms, read as the mainland's middle dot.
DOTS = str.maketrans({"\u2027": "·", "\u30fb": "·", "\u2022": "·"})
CONVERT_PER_REQUEST = 80
DISAMBIGUATION = re.compile(r"\s*[(（][^()（）]*[)）]\s*$")
CITY_SUFFIX = "市"


# ---------------------------------------------------------------------------------------------------------- network


def _request(url, params=None, form=None):
    if params:
        url += "?" + urllib.parse.urlencode(params)
    body = urllib.parse.urlencode(form).encode("utf-8") if form is not None else None
    headers = {"User-Agent": USER_AGENT, "Accept": "application/json"}
    if body is not None:
        headers["Content-Type"] = "application/x-www-form-urlencoded"
    request = urllib.request.Request(url, data=body, headers=headers)
    for attempt in range(RETRIES):
        try:
            with urllib.request.urlopen(request, timeout=TIMEOUT_S) as response:
                raw = response.read()
            time.sleep(PAUSE_S)
            return raw
        except urllib.error.HTTPError as e:
            if e.code in (429, 500, 502, 503, 504) and attempt + 1 < RETRIES:
                time.sleep(PAUSE_S * 10 * (attempt + 1))
                continue
            raise
        except (urllib.error.URLError, TimeoutError):
            if attempt + 1 < RETRIES:
                time.sleep(PAUSE_S * 10 * (attempt + 1))
                continue
            raise
    raise RuntimeError("unreachable")


class Fetcher:
    """Every response's bytes go into one SHA-256, recorded in the snapshot's _meta."""

    def __init__(self):
        self.digest = hashlib.sha256()
        self.requests = 0

    def json(self, url, params=None, form=None):
        raw = _request(url, params, form)
        self.digest.update(raw)
        self.requests += 1
        return json.loads(raw.decode("utf-8"))

    def sparql(self, query):
        return self.json(WIKIDATA_SPARQL, form={"query": query, "format": "json"})["results"]["bindings"]


def link_site_title(url):
    """OurAirports' wikipedia_link as (wiki, title): "https://en.wikipedia.org/wiki/Tokyo_Haneda" is ("en", "Tokyo Haneda")."""
    match = re.match(r"^https?://([a-z][a-z\-]*)(?:\.m)?\.wikipedia\.org/wiki/([^?#]+)", url or "")
    if not match:
        return None
    return match.group(1), urllib.parse.unquote(match.group(2)).replace("_", " ").strip()


def items_for_titles(fetcher, lang, titles):
    """Each title's Wikidata item through its wiki (redirects and normalization followed), as {title: qid}."""
    out = {}
    for start in range(0, len(titles), TITLES_PER_REQUEST):
        batch = titles[start : start + TITLES_PER_REQUEST]
        reply = fetcher.json(
            WIKIPEDIA_API.format(lang=lang),
            params={
                "action": "query",
                "prop": "pageprops",
                "ppprop": "wikibase_item",
                "titles": "|".join(batch),
                "redirects": "1",
                "format": "json",
                "formatversion": "2",
            },
        )
        query = reply.get("query", {})
        to = {t: t for t in batch}
        for step in ("normalized", "redirects"):
            for hop in query.get(step, []):
                for original, now in list(to.items()):
                    if now == hop["from"]:
                        to[original] = hop["to"]
        found = {page["title"]: page.get("pageprops", {}).get("wikibase_item") for page in query.get("pages", [])}
        for original, now in to.items():
            if found.get(now):
                out[original] = found[now]
    return out


def items_for_codes(fetcher, codes):
    """Wikidata items holding each code as their IATA (P238) or ICAO (P239), with coordinates: {code: [(qid, lat, lon)]}."""
    out = {}
    for start in range(0, len(codes), CODES_PER_QUERY):
        batch = codes[start : start + CODES_PER_QUERY]
        values = " ".join('"%s"' % c for c in batch)
        query = """
SELECT ?code ?item ?coord WHERE {
  VALUES ?code { %s }
  { ?item wdt:P238 ?code } UNION { ?item wdt:P239 ?code }
  OPTIONAL { ?item wdt:P625 ?coord }
}""" % values
        for row in fetcher.sparql(query):
            point = _point(row.get("coord", {}).get("value"))
            qid = row["item"]["value"].rsplit("/", 1)[-1]
            out.setdefault(row["code"]["value"], []).append((qid, point))
    return out


def _point(wkt):
    match = re.match(r"^Point\(([-\d.eE]+) ([-\d.eE]+)\)$", wkt or "")
    return (float(match.group(2)), float(match.group(1))) if match else None


def _labels_sparql(var):
    return "\n".join(
        '  OPTIONAL { ?%s rdfs:label ?%s%s . FILTER(LANG(?%s%s) = "%s") }' % (var, var, suffix, var, suffix, lang)
        for lang, suffix in SPARQL_LANG_VARS.items()
    )


def item_facts(fetcher, qids):
    """Each item's labels, Chinese Wikipedia title, coordinates and served cities (with theirs): {qid: dict}."""
    facts = {}
    for start in range(0, len(qids), ITEMS_PER_QUERY):
        batch = qids[start : start + ITEMS_PER_QUERY]
        query = """
SELECT ?item ?itemZhcn ?itemZhhans ?itemZhsg ?itemZhmy ?itemZh ?itemWiki ?coord
       ?city ?cityEn ?cityZhcn ?cityZhhans ?cityZhsg ?cityZhmy ?cityZh ?cityWiki WHERE {
  VALUES ?item { %s }
%s
  OPTIONAL { ?iw schema:about ?item ; schema:isPartOf <https://zh.wikipedia.org/> ; schema:name ?itemWiki . }
  OPTIONAL { ?item wdt:P625 ?coord . }
  OPTIONAL {
    ?item wdt:P931 ?city .
    OPTIONAL { ?city rdfs:label ?cityEn . FILTER(LANG(?cityEn) = "en") }
%s
    OPTIONAL { ?cw schema:about ?city ; schema:isPartOf <https://zh.wikipedia.org/> ; schema:name ?cityWiki . }
  }
}""" % (" ".join("wd:" + q for q in batch), _labels_sparql("item"), _labels_sparql("city"))
        for row in fetcher.sparql(query):
            qid = row["item"]["value"].rsplit("/", 1)[-1]
            entry = facts.setdefault(qid, {"labels": {}, "zhwiki": None, "coord": None, "cities": {}})
            for lang, suffix in SPARQL_LANG_VARS.items():
                value = row.get("item" + suffix, {}).get("value")
                if value:
                    entry["labels"][lang] = value
            if row.get("itemWiki"):
                entry["zhwiki"] = row["itemWiki"]["value"]
            if row.get("coord") and entry["coord"] is None:
                entry["coord"] = _point(row["coord"]["value"])
            if row.get("city"):
                city_qid = row["city"]["value"].rsplit("/", 1)[-1]
                city = entry["cities"].setdefault(city_qid, {"qid": city_qid, "en": None, "labels": {}, "zhwiki": None})
                if row.get("cityEn"):
                    city["en"] = row["cityEn"]["value"]
                for lang, suffix in SPARQL_LANG_VARS.items():
                    value = row.get("city" + suffix, {}).get("value")
                    if value:
                        city["labels"][lang] = value
                if row.get("cityWiki"):
                    city["zhwiki"] = row["cityWiki"]["value"]
    return facts


def mainland_titles(fetcher, titles):
    """Each Chinese Wikipedia title's mainland (zh-cn) form, as {title: zh-cn title}."""
    out = {}
    unique = sorted(set(t for t in titles if t))
    for start in range(0, len(unique), TITLES_PER_REQUEST):
        batch = unique[start : start + TITLES_PER_REQUEST]
        reply = fetcher.json(
            WIKIPEDIA_API.format(lang="zh"),
            params={
                "action": "query",
                "prop": "info",
                "inprop": "varianttitles",
                "titles": "|".join(batch),
                "redirects": "1",
                "format": "json",
                "formatversion": "2",
            },
        )
        query = reply.get("query", {})
        to = {t: t for t in batch}
        for step in ("normalized", "redirects"):
            for hop in query.get(step, []):
                for original, now in list(to.items()):
                    if now == hop["from"]:
                        to[original] = hop["to"]
        variants = {page["title"]: page.get("varianttitles", {}).get("zh-cn") for page in query.get("pages", [])}
        for original, now in to.items():
            if variants.get(now):
                out[original] = variants[now]
    return out


def km(a, b):
    lat1, lon1 = map(math.radians, a)
    lat2, lon2 = map(math.radians, b)
    h = math.sin((lat2 - lat1) / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin((lon2 - lon1) / 2) ** 2
    return 2 * 6371.0088 * math.asin(math.sqrt(h))


def refresh(airports, links, date, snapshot=SNAPSHOT, log=print):
    """Queries Wikidata and Chinese Wikipedia for [airports] (airports.tsv's rows as dicts) and writes [snapshot]."""
    fetcher = Fetcher()
    joins = {}
    by_wiki = {}
    for row in airports:
        site_title = link_site_title(links.get(row["iata"]))
        if site_title:
            by_wiki.setdefault(site_title[0], []).append((row["iata"], site_title[1]))
    for lang, pairs in sorted(by_wiki.items()):
        found = items_for_titles(fetcher, lang, sorted(set(title for _, title in pairs)))
        for iata, title in pairs:
            if title in found:
                joins[iata] = (found[title], "link")
        log("joined %d of %d airports through %swiki links" % (sum(1 for i, _ in pairs if i in joins), len(pairs), lang))
    rest = [row for row in airports if row["iata"] not in joins]
    codes = sorted(set(c for row in rest for c in (row["icao"], row["iata"]) if c))
    candidates = items_for_codes(fetcher, codes) if codes else {}
    for row in rest:
        here = (float(row["lat"]), float(row["lon"]))
        for code, how in ((row["icao"], "icao"), (row["iata"], "iata")):
            near = [(km(here, point), qid) for qid, point in candidates.get(code, []) if point is not None]
            near = [pair for pair in near if pair[0] <= JOIN_KM]
            if near:
                joins[row["iata"]] = (min(near)[1], how)
                break
    log("joined %d of %d airports in all" % (len(joins), len(airports)))
    facts = item_facts(fetcher, sorted(set(qid for qid, _ in joins.values())))
    wiki_titles = [f["zhwiki"] for f in facts.values()] + [c["zhwiki"] for f in facts.values() for c in f["cities"].values()]
    mainland = mainland_titles(fetcher, wiki_titles)
    records = []
    for row in airports:
        iata = row["iata"]
        record = {"iata": iata, "join": "none"}
        if iata in joins:
            qid, how = joins[iata]
            fact = facts.get(qid, {"labels": {}, "zhwiki": None, "coord": None, "cities": {}})
            record.update(
                {
                    "join": how,
                    "qid": qid,
                    "labels": fact["labels"],
                    "zhwiki": fact["zhwiki"],
                    "zhwiki_cn": mainland.get(fact["zhwiki"]) if fact["zhwiki"] else None,
                    "cities": [
                        dict(city, zhwiki_cn=mainland.get(city["zhwiki"]) if city["zhwiki"] else None)
                        for city in sorted(fact["cities"].values(), key=lambda c: c["qid"])
                    ],
                }
            )
        records.append(record)
    meta = {
        "_meta": {
            "date": date,
            "sources": [
                "Wikidata (CC0): labels, Chinese Wikipedia sitelinks, P931 (place served by transport hub), P238, P239, P625",
                "Chinese Wikipedia: mainland (zh-cn) titles through the API's varianttitles",
            ],
            "user_agent": USER_AGENT,
            "requests": fetcher.requests,
            "responses_sha256": fetcher.digest.hexdigest(),
        }
    }
    os.makedirs(os.path.dirname(snapshot), exist_ok=True)
    with open(snapshot, "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(meta, ensure_ascii=False, sort_keys=True) + "\n")
        for record in records:
            f.write(json.dumps(record, ensure_ascii=False, sort_keys=True) + "\n")
    log("wrote %s (%d airports, %d requests)" % (os.path.relpath(snapshot, ROOT), len(records), fetcher.requests))


def convert_snapshot(snapshot=SNAPSHOT, log=print):
    """
    Adds to [snapshot] each Traditional label's mainland form (`converted`), through Chinese Wikipedia's own converter
    (the parse API's zh-cn variant): the labels that fail the script check only for Traditional characters.
    """
    meta, records = read_snapshot(snapshot)
    rare = read_rare_hans()
    wanted = set()
    for record in records.values():
        for holder in [record] + record.get("cities", []):
            for lang, text in holder.get("labels", {}).items():
                if text and script_problem(text.translate(DOTS), rare):
                    wanted.add(text)
    fetcher = Fetcher()
    found = {}
    texts = sorted(wanted)
    for start in range(0, len(texts), CONVERT_PER_REQUEST):
        batch = texts[start : start + CONVERT_PER_REQUEST]
        marked = "\n\n".join("⟦%d⟧%s" % (i, t) for i, t in enumerate(batch))
        reply = fetcher.json(
            WIKIPEDIA_API.format(lang="zh"),
            form={
                "action": "parse",
                "format": "json",
                "formatversion": "2",
                "contentmodel": "wikitext",
                "variant": "zh-cn",
                "prop": "text",
                "disablelimitreport": "1",
                "disableeditsection": "1",
                "text": marked,
            },
        )
        html = reply.get("parse", {}).get("text", "")
        for match in re.finditer(r"⟦(\d+)⟧([^<⟦]*)", html):
            found[batch[int(match.group(1))]] = unescape_html(match.group(2)).strip()
    for record in records.values():
        for holder in [record] + record.get("cities", []):
            conv = {lang: found[text] for lang, text in holder.get("labels", {}).items() if text in found and found[text] != text}
            if conv:
                holder["converted"] = conv
            else:
                holder.pop("converted", None)
    meta = dict(meta, converted=len(found), convert_requests=fetcher.requests, convert_sha256=fetcher.digest.hexdigest())
    with open(snapshot, "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps({"_meta": meta}, ensure_ascii=False, sort_keys=True) + "\n")
        for iata in sorted(records):
            f.write(json.dumps(records[iata], ensure_ascii=False, sort_keys=True) + "\n")
    log("converted %d Traditional labels in %d requests" % (len(found), fetcher.requests))


def unescape_html(text):
    import html

    return html.unescape(text)


# ------------------------------------------------------------------------------------------------------------ build


def read_snapshot(path=SNAPSHOT):
    with open(path, encoding="utf-8") as f:
        lines = [json.loads(line) for line in f if line.strip()]
    return lines[0]["_meta"], {r["iata"]: r for r in lines[1:]}


def read_rare_hans(path=RARE_HANS):
    allowed = set()
    with open(path, encoding="utf-8") as f:
        for line in f:
            text = line.split("#", 1)[0].strip()
            allowed.update(ch for ch in text if is_han(ch))
    return allowed


def read_mainland_names(path=MAINLAND_NAMES):
    """[(pattern, mainland)]: a Taiwan or Hong Kong transliteration and the mainland's."""
    pairs = []
    with open(path, encoding="utf-8") as f:
        for row in csv.reader(f, delimiter="\t"):
            if not row or row[0].startswith("#") or row[0] == "other":
                continue
            pairs.append((re.compile(row[0]), row[1]))
    return pairs


def read_overrides(path=OVERRIDES):
    if not os.path.exists(path):
        return {}
    out = {}
    with open(path, encoding="utf-8", newline="") as f:
        rows = list(csv.reader(f, delimiter="\t"))
    if not rows or tuple(rows[0]) != OVERRIDE_HEADER:
        raise ValueError("%s: the header must be %s" % (path, "\t".join(OVERRIDE_HEADER)))
    for row in rows[1:]:
        if not row or row[0].startswith("#"):
            continue
        if len(row) != len(OVERRIDE_HEADER):
            raise ValueError("%s: %r doesn't have %d columns" % (path, row, len(OVERRIDE_HEADER)))
        out[row[0]] = dict(zip(OVERRIDE_HEADER, row))
    return out


def is_han(ch):
    return unicodedata.name(ch, "").startswith("CJK UNIFIED IDEOGRAPH") or "\u3400" <= ch <= "\u4dbf" or "\U00020000" <= ch <= "\U0003134f"


def script_problem(text, rare):
    """Why [text] isn't Simplified Chinese as World Hop writes it, or None."""
    if not text or not any(is_han(ch) for ch in text):
        return "no Han"
    for ch in text:
        if is_han(ch):
            if ch in rare:
                continue
            try:
                ch.encode("gb2312")
            except UnicodeEncodeError:
                return "not GB2312: " + ch
        elif not OTHER_ALLOWED.match(ch):
            return "character %r" % ch
    return None


def mainland_form(text, pairs):
    """[text] with Taiwan and Hong Kong transliterations replaced by the mainland's, and whether any was."""
    out = text.translate(DOTS)
    for pattern, mainland in pairs:
        out = pattern.sub(mainland, out)
    return out, out != text


def clean_title(title):
    """A Chinese Wikipedia title without its disambiguation: "成田国际机场 (日本)" is "成田国际机场"."""
    return DISAMBIGUATION.sub("", title or "").strip()


def best_name(labels, mainland_title, rare, pairs, converted=None):
    """
    The airport's or city's name: the first source that passes the script check, as (name, source, notes). A label in
    Traditional characters is tried as Chinese Wikipedia's converter writes it for the mainland ([converted]).
    """
    converted = converted or {}

    def label(lang):
        out = [(labels.get(lang), "label_" + lang)]
        if converted.get(lang):
            out.append((converted[lang], "converted_" + lang))
        return out

    candidates = [c for lang in LABEL_LANGS[:2] for c in label(lang)]
    candidates.append((clean_title(mainland_title), "zhwiki_cn"))
    candidates += [c for lang in LABEL_LANGS[2:] for c in label(lang)]
    notes = []
    for text, source in candidates:
        text = clean_title(text)
        if not text:
            continue
        fixed, replaced = mainland_form(text, pairs)
        problem = script_problem(fixed, rare)
        if problem:
            notes.append("%s %r: %s" % (source, text, problem))
            continue
        if replaced:
            notes.append("%s %r: mainland form %r" % (source, text, fixed))
        return fixed, source, notes
    return None, None, notes


def norm_en(text):
    """An English place name for matching: accents, case, punctuation and a parenthetical aside."""
    text = re.sub(r"\s*\(.*?\)\s*", " ", text or "")
    text = unicodedata.normalize("NFKD", text)
    text = "".join(ch for ch in text if not unicodedata.combining(ch)).lower()
    return re.sub(r"[^a-z0-9]+", " ", text).strip()


def city_name(city, rare, pairs):
    name, source, notes = best_name(city.get("labels", {}), city.get("zhwiki_cn"), rare, pairs, city.get("converted"))
    if name and name.endswith(CITY_SUFFIX) and len(name) > 2:
        name = name[: -len(CITY_SUFFIX)]
    name = CITY_FIXES.get(name, name)
    return name, source, notes


def build_rows(airports, records, overrides, rare, pairs):
    """airports.zh-Hans.tsv's rows, and every airport's review line: [(row or None, review dict)]."""
    out = []
    for airport in airports:
        iata = airport["iata"]
        record = records.get(iata, {"iata": iata, "join": "none"})
        review = {"iata": iata, "tier": airport["tier"], "en": airport["name"], "en_city": airport["city"], "join": record["join"], "flags": [], "notes": []}
        name, source, notes = best_name(record.get("labels", {}), record.get("zhwiki_cn"), rare, pairs, record.get("converted"))
        review["notes"] += notes
        review["name_source"] = source
        review["wiki"] = clean_title(record.get("zhwiki_cn"))
        if source == "label_zh":
            review["flags"].append("zh_label")
        elif source and source.startswith("converted_"):
            review["flags"].append("converted")
        cities = record.get("cities", [])
        municipality = norm_en(airport["city"])
        named = []
        for city in cities:
            zh, city_source, city_notes = city_name(city, rare, pairs)
            review["notes"] += ["city %s %s" % (city["qid"], n) for n in city_notes]
            if zh:
                named.append((city, zh, city_source))
        chosen = None
        for city, zh, city_source in named:
            if municipality and norm_en(city.get("en")) == municipality:
                chosen = (zh, city_source)
                break
        if chosen is None and named:
            chosen = (named[0][1], named[0][2])
            review["flags"].append("city_unmatched" if municipality else "city_first")
        if not named:
            review["flags"].append("no_city")
        city = chosen[0] if chosen else ""
        aliases = []
        for _, zh, _ in named:
            if zh != city and zh not in aliases and len(aliases) < MAX_ALIASES:
                aliases.append(zh)
        override = overrides.get(iata)
        if override:
            review["flags"].append("override")
            review["notes"].append("override: " + override["why"])
            if override["city"]:
                city = override["city"]
            if override["name"]:
                name = override["name"]
            if override["aliases"] == "-":
                aliases = []
            elif override["aliases"]:
                aliases = [a for a in override["aliases"].split("|") if a]
            aliases = [a for a in aliases if a != city]
        if not name:
            review["flags"].append("no_name")
            out.append((None, review))
            continue
        # A label that's only the place's name ("瓦瓦乌") gets 机场, as Chinese names an airport.
        if not any(word in name for word in AIRPORT_WORDS) and not (override and override["name"]):
            name += AIRPORT_SUFFIX
            review["flags"].append("added_jichang")
        if LATIN_RUN.search(name):
            review["flags"].append("latin")
        row = (iata, city, name, "|".join(aliases))
        review["row"] = row
        out.append((row, review))
    return out


def build(airports, out_dir, snapshot=SNAPSHOT, overrides_path=OVERRIDES, review_path=None, log=print):
    """Writes airports.zh-Hans.tsv and its meta into [out_dir] from the snapshot and the overrides; returns the reviews."""
    meta, records = read_snapshot(snapshot)
    rows = build_rows(airports, records, read_overrides(overrides_path), read_rare_hans(), read_mainland_names())
    kept = [row for row, _ in rows if row]
    with open(os.path.join(out_dir, TSV_NAME), "w", encoding="utf-8", newline="\n") as f:
        f.write("\t".join(HEADER) + "\n")
        for row in kept:
            f.write("\t".join(row) + "\n")
    tiers = {}
    for row, review in rows:
        stats = tiers.setdefault(review["tier"], {"airports": 0, "named": 0, "with_city": 0})
        stats["airports"] += 1
        if row:
            stats["named"] += 1
            if row[1]:
                stats["with_city"] += 1
    summary = {
        "date": meta["date"],
        "sources": meta["sources"],
        "license": "Wikidata CC0; titles from Chinese Wikipedia",
        "count": len(kept),
        "tiers": tiers,
        "flagged": sum(1 for _, review in rows if review["flags"]),
        "snapshot_sha256": file_sha256(snapshot),
    }
    with open(os.path.join(out_dir, META_NAME), "w", encoding="utf-8", newline="\n") as f:
        json.dump(summary, f, ensure_ascii=False, indent=2, sort_keys=True)
        f.write("\n")
    if review_path:
        write_review(rows, summary, review_path)
    log("wrote %s: %d airports with Chinese names (%d flagged)" % (TSV_NAME, len(kept), summary["flagged"]))
    return rows


def file_sha256(path):
    with open(path, "rb") as f:
        return hashlib.sha256(f.read()).hexdigest()


def write_review(rows, summary, path):
    """The review page: the counts, then every flagged airport (most important first), then each T1 airport's names."""
    order = {"no_name": 0, "latin": 1, "zh_label": 2, "converted": 3, "added_jichang": 4, "no_city": 5, "city_unmatched": 6, "city_first": 7, "override": 8}
    flagged = [(row, review) for row, review in rows if review["flags"] or review["notes"]]
    flagged.sort(key=lambda pair: (min(order.get(f, 9) for f in pair[1]["flags"] or ["note"]), pair[1]["tier"], pair[1]["iata"]))
    lines = [
        "# Airports' names in Simplified Chinese (D59)",
        "",
        "Built by `tools/build_airports.py --zh-names` from `tools/l10n/data/wikidata_airports_zh.jsonl` (Wikidata, CC0,",
        "and Chinese Wikipedia's mainland titles, %s) and the reviewed overrides. Please check the flagged rows." % summary["date"],
        "",
        "| Tier | Airports | With a Chinese name | With a Chinese city |",
        "| --- | --- | --- | --- |",
    ]
    for tier in sorted(summary["tiers"]):
        t = summary["tiers"][tier]
        lines.append("| T%s | %d | %d | %d |" % (tier, t["airports"], t["named"], t["with_city"]))
    lines += ["", "## Flagged (%d)" % len(flagged), "", "| Code | Tier | English | City | Name | Aliases | Flags | Notes |", "| --- | --- | --- | --- | --- | --- | --- | --- |"]
    for row, review in flagged:
        city, name, aliases = (row[1], row[2], row[3]) if row else ("", "", "")
        lines.append(
            "| %s | T%s | %s (%s) | %s | %s | %s | %s | %s |"
            % (
                review["iata"],
                review["tier"],
                md(review["en"]),
                md(review["en_city"]),
                md(city),
                md(name),
                md(aliases.replace("|", "、")),
                ", ".join(review["flags"]),
                md("; ".join(review["notes"])[:300]),
            )
        )
    t1 = [(row, review) for row, review in rows if review["tier"] == "1"]
    differs = [review for row, review in t1 if row and review.get("wiki") and review["wiki"] != row[2]]
    lines += [
        "",
        "## Every T1 airport",
        "",
        "The last column is Chinese Wikipedia's mainland title where it isn't the name chosen (%d airports): often only a"
        % len(differs),
        "dash or an older official name, sometimes the name travellers use. A better one goes in the overrides.",
        "",
        "| Code | English | City | Name | Aliases | Chinese Wikipedia |",
        "| --- | --- | --- | --- | --- | --- |",
    ]
    for row, review in t1:
        city, name, aliases = (row[1], row[2], row[3]) if row else ("", "—", "")
        wiki = review.get("wiki") or ""
        lines.append(
            "| %s | %s | %s | %s | %s | %s |"
            % (review["iata"], md(review["en"]), md(city), md(name), md(aliases.replace("|", "、")), md(wiki if wiki != name else ""))
        )
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")


def md(text):
    return (text or "").replace("|", "\\|").replace("\n", " ")


def self_test(airports, out_dir, snapshot=SNAPSHOT, overrides_path=OVERRIDES):
    """Failures: the committed file must be what the snapshot and overrides build, and cover the big airports."""
    failures = []
    path = os.path.join(out_dir, TSV_NAME)
    if not os.path.exists(path):
        return ["%s is missing" % TSV_NAME]
    with open(path, encoding="utf-8") as f:
        committed = f.read()
    rare, pairs = read_rare_hans(), read_mainland_names()
    _, records = read_snapshot(snapshot)
    rows = build_rows(airports, records, read_overrides(overrides_path), rare, pairs)
    expected = "\t".join(HEADER) + "\n" + "".join("\t".join(row) + "\n" for row, _ in rows if row)
    if committed != expected:
        failures.append("%s isn't what the snapshot and the overrides build: run --zh-names" % TSV_NAME)
    names = {row[0]: row for row, _ in rows if row}
    for row in names.values():
        for text in [row[1], row[2]] + [a for a in row[3].split("|") if a]:
            if text and script_problem(text, rare):
                failures.append("%s: %r: %s" % (row[0], text, script_problem(text, rare)))
    t1 = [a for a in airports if a["tier"] == "1"]
    share = sum(1 for a in t1 if a["iata"] in names) / max(1, len(t1))
    if share < MIN_T1_SHARE:
        failures.append("only %.1f%% of T1 airports have a Chinese name, under %.0f%%" % (share * 100, MIN_T1_SHARE * 100))
    for iata, city in SPOT_CHECKS.items():
        if iata not in names or names[iata][1] != city:
            failures.append("%s's city is %r, not %r" % (iata, names.get(iata, ("", ""))[1], city))
    if "东京" not in names.get("NRT", ("", "", "", ""))[3].split("|") and names.get("NRT", ("", ""))[1] != "东京":
        failures.append("NRT doesn't list 东京")
    return failures


MIN_T1_SHARE = 0.90
SPOT_CHECKS = {"HND": "东京", "PEK": "北京", "PKX": "北京", "PVG": "上海", "SEA": "西雅图", "LAX": "洛杉矶", "TIJ": "蒂华纳", "HKG": "香港"}


def read_airports_tsv(path):
    with open(path, encoding="utf-8", newline="") as f:
        reader = csv.DictReader(f, delimiter="\t", quoting=csv.QUOTE_NONE)
        return [dict(row) for row in reader]


def read_links(src_dir, kept):
    """OurAirports' wikipedia_link for each kept airport ([kept]: code to its name in airports.tsv, which picks the row)."""
    links = {}
    with open(os.path.join(src_dir, "airports.csv"), "rb") as f:
        for row in csv.DictReader(io.TextIOWrapper(f, encoding="utf-8", newline="")):
            iata = row.get("iata_code") or ""
            name = re.sub(r"[\t\r\n]", " ", row.get("name") or "").strip()
            if kept.get(iata) == name and row.get("scheduled_service") == "yes" and row.get("wikipedia_link"):
                links.setdefault(iata, row["wikipedia_link"])
    return links
