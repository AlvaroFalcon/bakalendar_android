#!/usr/bin/env python3
"""Checks BaKalendar on the public Google Play website (spec 001). Standard library only.

  python3 scripts/store_rank.py rank      position in the searches of the spec, saved as CSV
  python3 scripts/store_rank.py listing   compares the public listing with the texts of the spec

It reads public pages whose format Google can change without notice: if the "bakalendar" search
does not find the app, or a page cannot be read, it stops instead of saving wrong data.
"""
import csv
import datetime
import html
import json
import pathlib
import re
import sys
import time
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

APP = "com.frostfel.animelist"
ROOT = pathlib.Path(__file__).resolve().parent.parent
SPEC = ROOT / "docs/specs/001-store-listing.md"
# Heading in the spec's appendix -> (language, country)
MARKETS = {
    "United States": ("en-US", "US"),
    "Spain": ("es-ES", "ES"),
    "Mexico": ("es-419", "MX"),
    "Brazil": ("pt-BR", "BR"),
}
# Heading of the texts in the spec -> listings that must show them
LISTINGS = {
    "Spanish": [("es-ES", "ES"), ("es-419", "MX")],
    "English": [("en-US", "US")],
    "Brazilian Portuguese": [("pt-BR", "BR")],
}


def fetch(path, **params):
    url = f"https://play.google.com/store/{path}?{urllib.parse.urlencode(params)}"
    request = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    for attempt in range(3):
        try:
            with urllib.request.urlopen(request, timeout=40) as response:
                return response.read().decode("utf-8")
        except OSError:
            if attempt == 2:
                raise
            time.sleep(5 * (attempt + 1))


def search(query, language, country):
    """Package names in the order Google Play shows them."""
    page = fetch("search", q=query, c="apps", hl=language, gl=country)
    return list(dict.fromkeys(re.findall(r"/store/apps/details\?id=([\w.]+)", page)))


def spec_queries():
    appendix = SPEC.read_text(encoding="utf-8").split("## Appendix", 1)[1]
    for name, market in MARKETS.items():
        line = re.search(rf"^- {name}, [^:]*: (.*)\.$", appendix, re.M).group(1)
        for query in line.split(", "):
            yield query, *market


def rank():
    if APP not in search("bakalendar", "en-US", "US"):
        sys.exit("The app was not found for its own name: Google Play may have changed its page.")
    queries = list(spec_queries())
    # Few at a time, so as not to be blocked.
    with ThreadPoolExecutor(max_workers=4) as pool:
        results = list(pool.map(lambda query: search(*query), queries))
    rows = []
    for (query, _, country), apps in zip(queries, results):
        if not apps:
            sys.exit(f"No results could be read for '{query}' ({country}).")
        position = apps.index(APP) + 1 if APP in apps else ""
        rows.append([country, query, position, len(apps), " ".join(apps[:5])])
        print(f"{country} {query}: {position or 'absent'} of {len(apps)}")
    target = ROOT / f"docs/store/rank-{datetime.date.today()}.csv"
    target.parent.mkdir(exist_ok=True)
    with target.open("w", newline="", encoding="utf-8") as file:
        writer = csv.writer(file, lineterminator="\n")
        writer.writerow(["country", "query", "position", "results", "first_five"])
        writer.writerows(rows)
    found = sum(1 for row in rows if row[2])
    print(f"\nPresent in {found} of {len(rows)} searches. Saved in {target.relative_to(ROOT)}")


def public_listing(language, country):
    page = fetch("apps/details", id=APP, hl=language, gl=country)
    data = re.search(r"AF_initDataCallback\(\{key: 'ds:5', hash: '[^']*', data:(.*?), sideChannel", page, re.S)
    app = json.loads(data.group(1))[1][2]
    # Field 12 is only filled when Google shows an automatic translation.
    text = html.unescape(re.sub(r"<br\s*/?>", "\n", app[72][0][1]))
    return app[0][0], html.unescape(app[73][0][1]), text, bool(app[12])


def listing():
    spec = SPEC.read_text(encoding="utf-8")
    failed = False
    for heading, markets in LISTINGS.items():
        section = re.split(r"^### ", spec.split(f"\n### {heading} ", 1)[1], maxsplit=1, flags=re.M)[0]
        blocks = re.findall(r"```text\n(.*?)\n```", section, re.S)
        for language, country in markets:
            title, short, text, automatic = public_listing(language, country)
            checks = {
                "title": title == blocks[0],
                "short description": short == blocks[1],
                "full description": text.strip() == blocks[2],
                "no automatic translation": not automatic,
            }
            for name, ok in checks.items():
                print(f"{language} {name}: {'ok' if ok else 'DIFFERENT'}")
                failed |= not ok
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    commands = {"rank": rank, "listing": listing}
    if len(sys.argv) != 2 or sys.argv[1] not in commands:
        sys.exit(__doc__)
    commands[sys.argv[1]]()
