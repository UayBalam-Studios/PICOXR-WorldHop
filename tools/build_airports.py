#!/usr/bin/env python3
"""Builds GlobeHop's airport data (DATA-01) from an OurAirports snapshot (docs/PRD.md §6.3).

Downloads airports.csv and countries.csv for one commit of github.com/davidmegginson/ourairports-data (public
domain) into tools/input/ourairports/<commit>/, keeps the airports with scheduled service and a 3-letter IATA code,
and writes airports.tsv and airports_meta.json. Python 3 standard library only.

    python3 tools/build_airports.py --commit <sha> --out app/src/main/assets/data
    python3 tools/build_airports.py --commit <sha> --src-dir <dir with both CSVs> --out app/src/main/assets/data
    python3 tools/build_airports.py --self-test --out app/src/main/assets/data

D59 adds the airports' names in Simplified Chinese (tools/airport_names_zh.py): --zh-refresh queries Wikidata and
Chinese Wikipedia into tools/l10n/data/wikidata_airports_zh.jsonl, and --zh-names builds airports.zh-Hans.tsv from that
snapshot and the reviewed overrides, offline, with its review page:

    python3 -I tools/build_airports.py --zh-refresh --zh-names --out app/src/main/assets/data   # refresh also converts
    python3 -I tools/build_airports.py --zh-convert --zh-names --out app/src/main/assets/data   # just the conversion
    python3 -I tools/build_airports.py --zh-names --out app/src/main/assets/data
"""

import argparse
import csv
import io
import json
import os
import re
import sys
import urllib.request

# The tool's own directory, which -I leaves off sys.path: tools/airport_names_zh.py sits beside it (D59).
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import airport_names_zh  # noqa: E402

PINNED_COMMIT = "b529623d2a0b09a9be78d37fc7a7a5e1e16e3451"
PINNED_DATE = "2026-10-22"
RAW_URL = "https://raw.githubusercontent.com/davidmegginson/ourairports-data/{commit}/{name}"
SOURCES = ("airports.csv", "countries.csv")
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
INPUT_ROOT = os.path.join(ROOT, "tools", "input", "ourairports")
TSV_NAME = "airports.tsv"
META_NAME = "airports_meta.json"

HEADER = ("iata", "icao", "tier", "kind", "lat", "lon", "name", "city", "country_code", "country_name", "region")
TYPES = {
    "large_airport": (1, "L"),
    "medium_airport": (2, "M"),
    "small_airport": (3, "S"),
    "seaplane_base": (3, "W"),
    "heliport": (3, "H"),
}
KIND_TIER = {kind: tier for tier, kind in TYPES.values()}
IATA_RE = re.compile(r"^[A-Z]{3}$")
COMMIT_RE = re.compile(r"^[0-9a-f]{40}$")
DOWNLOAD_TIMEOUT_S = 60

# The pinned snapshot's expected output (D-04, D-05, §6.3).
PINNED_COUNT = 4133
PINNED_TIERS = {"1": 1151, "2": 2093, "3": 889}
PINNED_TIJ = "\t".join(
    (
        "TIJ", "MMTJ", "1", "L", "32.54104", "-116.96998",
        "General Abelardo L. Rodriguez International Airport", "Tijuana", "MX", "Mexico", "MX-BCN",
    )
)


def clean(value):
    """Tabs and newlines inside a value become spaces (DATA-01)."""
    return re.sub(r"[\t\r\n]", " ", value or "").strip()


def coord(value):
    """A latitude or longitude rounded to 5 decimals, without a negative zero."""
    text = "%.5f" % round(float(value), 5)
    return "0.00000" if text == "-0.00000" else text


def download(commit, dest):
    os.makedirs(dest, exist_ok=True)
    for name in SOURCES:
        path = os.path.join(dest, name)
        if os.path.exists(path):
            print("using %s (%d bytes)" % (path, os.path.getsize(path)))
            continue
        url = RAW_URL.format(commit=commit, name=name)
        print("downloading " + url)
        with urllib.request.urlopen(url, timeout=DOWNLOAD_TIMEOUT_S) as response:
            data = response.read()
        with open(path + ".tmp", "wb") as f:
            f.write(data)
        os.replace(path + ".tmp", path)
        print("saved %s (%d bytes)" % (path, len(data)))


def read_csv(path):
    with open(path, "rb") as f:
        text = io.TextIOWrapper(f, encoding="utf-8", newline="")
        reader = csv.DictReader(text)
        return reader.fieldnames or [], list(reader)


def build(src_dir):
    """The kept airports, one tuple of HEADER values each, sorted by IATA."""
    _, countries = read_csv(os.path.join(src_dir, "countries.csv"))
    country_names = {row["code"]: clean(row["name"]) for row in countries}
    fields, airports = read_csv(os.path.join(src_dir, "airports.csv"))
    icao_field = "icao_code" if "icao_code" in fields else "gps_code"

    kept = {}
    skipped = 0
    for row in airports:
        if row.get("scheduled_service") != "yes" or row.get("type") not in TYPES:
            continue
        iata = row.get("iata_code") or ""
        if not IATA_RE.match(iata):
            continue
        tier, kind = TYPES[row["type"]]
        try:
            lat, lon = coord(row["latitude_deg"]), coord(row["longitude_deg"])
        except (KeyError, ValueError):
            skipped += 1
            print("skipped %s: bad coordinates" % iata)
            continue
        airport_id = int(row["id"])
        values = (
            iata,
            clean(row.get(icao_field)),
            str(tier),
            kind,
            lat,
            lon,
            clean(row.get("name")),
            clean(row.get("municipality")),
            clean(row.get("iso_country")),
            country_names.get(row.get("iso_country"), ""),
            clean(row.get("iso_region")),
        )
        previous = kept.get(iata)
        if previous is None:
            kept[iata] = (tier, airport_id, values)
            continue
        # A duplicate IATA code: keep the lower tier, then the lower OurAirports id.
        if (tier, airport_id) < previous[:2]:
            print("dropped duplicate %s (id %d): %s" % (iata, previous[1], "\t".join(previous[2])))
            kept[iata] = (tier, airport_id, values)
        else:
            print("dropped duplicate %s (id %d): %s" % (iata, airport_id, "\t".join(values)))
    return [kept[iata][2] for iata in sorted(kept)], skipped


def write(rows, out_dir, commit, date):
    os.makedirs(out_dir, exist_ok=True)
    tsv_path = os.path.join(out_dir, TSV_NAME)
    with open(tsv_path, "w", encoding="utf-8", newline="\n") as f:
        f.write("\t".join(HEADER) + "\n")
        for values in rows:
            f.write("\t".join(values) + "\n")
    tiers = {str(t): sum(1 for values in rows if values[2] == str(t)) for t in (1, 2, 3)}
    meta = {
        "version": 1,
        "source": "OurAirports",
        "commit": commit,
        "date": date,
        "license": "Public Domain",
        "count": len(rows),
        "tiers": tiers,
    }
    meta_path = os.path.join(out_dir, META_NAME)
    with open(meta_path, "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(meta, ensure_ascii=False, separators=(",", ":")) + "\n")
    print("airports: %d (tier 1: %d, tier 2: %d, tier 3: %d)" % (len(rows), tiers["1"], tiers["2"], tiers["3"]))
    print("wrote %s (%d bytes) and %s" % (tsv_path, os.path.getsize(tsv_path), meta_path))


def self_test(out_dir):
    """Reads the outputs back and checks them (§6.3). Returns the list of failures."""
    failures = []
    with open(os.path.join(out_dir, META_NAME), encoding="utf-8") as f:
        meta = json.load(f)
    with open(os.path.join(out_dir, TSV_NAME), encoding="utf-8", newline="") as f:
        lines = f.read().split("\n")
    if lines and lines[-1] == "":
        lines.pop()
    if not lines or tuple(lines[0].split("\t")) != HEADER:
        return ["wrong header"]

    seen = set()
    tiers = {"1": 0, "2": 0, "3": 0}
    tij = None
    for number, line in enumerate(lines[1:], start=2):
        if "\r" in line:
            failures.append("line %d: carriage return" % number)
        cols = line.split("\t")
        if len(cols) != len(HEADER):
            failures.append("line %d: %d columns" % (number, len(cols)))
            continue
        iata, _, tier, kind, lat, lon = cols[:6]
        if not IATA_RE.match(iata):
            failures.append("line %d: IATA %r" % (number, iata))
        if iata in seen:
            failures.append("line %d: duplicate IATA %s" % (number, iata))
        seen.add(iata)
        if tier not in tiers or KIND_TIER.get(kind) != int(tier or 0):
            failures.append("line %d: tier %r with kind %r" % (number, tier, kind))
        else:
            tiers[tier] += 1
        try:
            if not (-90 <= float(lat) <= 90 and -180 <= float(lon) <= 180):
                failures.append("line %d: lat/lon out of range" % number)
        except ValueError:
            failures.append("line %d: lat/lon not numbers" % number)
        if iata == "TIJ":
            tij = line

    count = len(lines) - 1
    if count != meta.get("count") or tiers != meta.get("tiers"):
        failures.append("meta says %s %s, the TSV has %d %s" % (meta.get("count"), meta.get("tiers"), count, tiers))
    if meta.get("commit") == PINNED_COMMIT:
        if count != PINNED_COUNT:
            failures.append("%d rows, expected %d" % (count, PINNED_COUNT))
        if tiers != PINNED_TIERS:
            failures.append("tiers %s, expected %s" % (tiers, PINNED_TIERS))
        if tij != PINNED_TIJ:
            failures.append("TIJ row %r, expected %r" % (tij, PINNED_TIJ))
    print("self-test: %d rows, tiers %s, commit %s" % (count, tiers, meta.get("commit")))
    return failures


def main():
    parser = argparse.ArgumentParser(description="Build GlobeHop's airport data from OurAirports.")
    parser.add_argument("--commit", help="ourairports-data commit (40 hex characters)")
    parser.add_argument("--src-dir", help="a directory that already holds airports.csv and countries.csv")
    parser.add_argument("--out", default=os.path.join("app", "src", "main", "assets", "data"))
    parser.add_argument("--date", help="the snapshot date for airports_meta.json (defaults to the pinned commit's)")
    parser.add_argument("--self-test", action="store_true", help="check the outputs in --out")
    parser.add_argument("--zh-refresh", action="store_true", help="query Wikidata and Chinese Wikipedia into the snapshot (D59)")
    parser.add_argument("--zh-convert", action="store_true", help="add the snapshot's Traditional labels' mainland forms (D59)")
    parser.add_argument("--zh-names", action="store_true", help="build airports.zh-Hans.tsv from the snapshot and the overrides (D59)")
    parser.add_argument("--zh-review", default=os.path.join(ROOT, "docs", "evidence", "d59-zh", "02_airports.md"))
    parser.add_argument("--zh-date", default=None, help="the snapshot's date (defaults to today, UTC)")
    args = parser.parse_args()

    if args.zh_refresh or args.zh_convert or args.zh_names:
        airports = airport_names_zh.read_airports_tsv(os.path.join(args.out, TSV_NAME))
        if args.zh_refresh:
            src_dir = os.path.join(INPUT_ROOT, PINNED_COMMIT)
            if not os.path.exists(os.path.join(src_dir, "airports.csv")):
                download(PINNED_COMMIT, src_dir)
            links = airport_names_zh.read_links(src_dir, {a["iata"]: a["name"] for a in airports})
            import datetime

            date = args.zh_date or datetime.datetime.now(datetime.timezone.utc).date().isoformat()
            airport_names_zh.refresh(airports, links, date)
        if args.zh_refresh or args.zh_convert:
            airport_names_zh.convert_snapshot()
        if args.zh_names:
            airport_names_zh.build(airports, args.out, review_path=args.zh_review)
        if not (args.commit or args.src_dir or args.self_test):
            return

    if args.commit or args.src_dir:
        if args.commit and not COMMIT_RE.match(args.commit):
            parser.error("--commit must be 40 lowercase hex characters")
        date = args.date or (PINNED_DATE if args.commit == PINNED_COMMIT else None)
        if date is None:
            parser.error("--date is required for a commit other than the pinned one")
        src_dir = args.src_dir or os.path.join(INPUT_ROOT, args.commit)
        if not args.src_dir:
            download(args.commit, src_dir)
        rows, skipped = build(src_dir)
        if skipped:
            print("skipped %d rows" % skipped)
        write(rows, args.out, args.commit or "unknown", date)
    elif not args.self_test:
        parser.error("give --commit, --src-dir or --self-test")

    if args.self_test:
        failures = self_test(args.out)
        if os.path.exists(os.path.join(args.out, airport_names_zh.TSV_NAME)):
            airports = airport_names_zh.read_airports_tsv(os.path.join(args.out, TSV_NAME))
            failures += airport_names_zh.self_test(airports, args.out)
        for failure in failures:
            print("FAIL " + failure)
        if failures:
            sys.exit(1)
        print("self-test OK")


if __name__ == "__main__":
    main()
