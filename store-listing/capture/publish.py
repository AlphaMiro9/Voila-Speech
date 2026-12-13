#!/usr/bin/env python3
"""Writes fastlane/metadata/android from a rendered store-listing folder: texts and compressed screenshots.

publish.py <rendered store-listing dir>   needs ImageMagick (convert); see docs/store-images.md
"""
import json
import os
import subprocess
import sys

src = sys.argv[1]
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
meta = os.path.join(root, "fastlane", "metadata", "android")
listing = os.path.join(root, "store-listing")
CARDS = ("01-keyboard", "02-languages", "03-emoji", "04-everywhere", "05-private")
LIMITS = {"title": 50, "shortDescription": 80, "fullDescription": 4000}
FILES = {"title": "title.txt", "shortDescription": "short_description.txt", "fullDescription": "full_description.txt"}

for locale in json.load(open(os.path.join(listing, "studio.json")))["locales"]:
    words = json.load(open(os.path.join(listing, locale, "listing.json"), encoding="utf-8"))
    shots = os.path.join(meta, locale, "images", "phoneScreenshots")
    os.makedirs(shots, exist_ok=True)
    for key, limit in LIMITS.items():
        if len(words[key]) > limit:
            sys.exit(f"{locale}: {key} has {len(words[key])} characters, {limit} allowed")
        with open(os.path.join(meta, locale, FILES[key]), "w", encoding="utf-8") as f:
            f.write(words[key].rstrip("\n") + "\n")
    for i, card in enumerate(CARDS, 1):
        target = os.path.join(shots, f"{i}.jpg")
        subprocess.run(["convert", os.path.join(src, locale, "phone", card + ".jpg"), "-sampling-factor", "4:2:0",
                        "-strip", "-interlace", "JPEG", "-quality", "80", target], check=True)
        old = os.path.join(shots, f"{i}.png")
        if os.path.exists(old):
            os.remove(old)
