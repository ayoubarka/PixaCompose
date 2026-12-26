#!/usr/bin/env python3
"""Writes UsPlaceData.kt from GeoNames' list of US ZIP codes.

    curl -O https://download.geonames.org/export/zip/US.zip && unzip US.zip US.txt
    python3 pixacompose-places/tools/us.py US.txt

A mirror of the same file: https://github.com/symerio/postal-codes-data
Left out: army post offices, which have no state in the list, and the Marshall Islands.
One line per state: code|name|city=ZIPs;city=ZIPs. The ZIPs of a city are in base 36, each as the
distance from the one before it.
"""
import collections
import pathlib
import sys

DIGITS = "0123456789abcdefghijklmnopqrstuvwxyz"


def base36(number):
    text = ""
    while True:
        number, rest = divmod(number, 36)
        text = DIGITS[rest] + text
        if not number:
            return text


def steps(zips):
    zips = sorted(zips)
    return " ".join(base36(after - before) for before, after in zip([0] + zips, zips))


names, states = {}, collections.defaultdict(lambda: collections.defaultdict(set))
for line in open(sys.argv[1], encoding="utf-8"):
    _, code, city, state, short = line.split("\t")[:5]
    if short in ("", "MH"):
        continue
    assert not set(city) & set("|=;\"$\\"), city
    names[short] = state
    states[short][city].add(int(code))

lines = []
for short, name in sorted(names.items(), key=lambda pair: pair[1]):
    cities = ";".join(f"{city}={steps(zips)}" for city, zips in sorted(states[short].items()))
    line = f"{short}|{name}|{cities}"
    assert len(line.encode()) < 65_000, f"{short} is too long for one string in a class file"
    lines.append(line)

out = pathlib.Path(__file__).parent.parent / "src/commonMain/kotlin/com/pixamob/pixacompose/places/UsPlaceData.kt"
out.write_text(
    "package com.pixamob.pixacompose.places\n\n"
    "// Written by tools/us.py from GeoNames (https://www.geonames.org), CC BY 4.0. Do not edit.\n"
    "internal val UsPlaceData: List<String> = listOf(\n"
    + "".join(f'    "{line}",\n' for line in lines)
    + ")\n"
)
print(len(lines), "states,", sum(map(len, lines)), "characters")
