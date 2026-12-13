#!/usr/bin/env python3
"""Captures five screens per language on a phone connected by adb. See docs/store-images.md.

capture.py <out-dir> [resource-locale ...]   e.g. capture.py /tmp/raw fr ar   (none: all that are missing)
"""
import json
import os
import shlex
import subprocess
import sys
import time

PKG = "app.voilaspeech"
IME = PKG + "/.ime.VoiceImeService"
RTL = ("ar", "fa", "iw", "ur")
TAG = {"b+yue": "yue", "in": "id", "iw": "he", "zh": "zh-CN", "pt": "pt-BR"}  # resource folder -> language tag
ENTER_X, ENTER_Y, WIDTH = 898, 2144, 1080  # the Enter key on a 1080x2400 screen; adjust for other phones

out, only = sys.argv[1], sys.argv[2:]
here = os.path.dirname(os.path.abspath(__file__))
languages = json.load(open(os.path.join(here, "languages.json"), encoding="utf-8"))


def sh(*args):
    return subprocess.run(["adb", "shell", " ".join(args)], capture_output=True, text=True).stdout


def shot(store, name):
    if PKG not in sh("dumpsys window | grep mCurrentFocus"):
        sys.exit(f"{store} {name}: another app is in front, stopped")  # never capture anything private
    folder = os.path.join(out, store, "raw", "phone")
    os.makedirs(folder, exist_ok=True)
    png = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout
    with open(os.path.join(folder, name + ".png"), "wb") as f:
        f.write(png)


def start(activity, *extra):
    sh(f"am start --user 0 --activity-clear-task -n {PKG}/{activity}", *extra)


for locale, lang in languages.items():
    store = lang["store"]
    if only and locale not in only:
        continue
    if not only and os.path.exists(os.path.join(out, store, "raw", "phone", "04-everywhere.png")):
        continue
    # a fresh process, without the keyboard running: it would bring the system's language back
    sh(f"am force-stop --user 0 {PKG}")
    sh(f"cmd locale set-app-locales {PKG} --user 0 --locales {TAG.get(locale, locale)}")
    time.sleep(0.5)
    start(".ui.main.MainActivity")
    time.sleep(2.5)
    shot(store, "05-home")
    start(".ui.main.MainActivity", "--ez languages true")
    time.sleep(2.5)
    shot(store, "02-languages")
    sh("ime enable --user 0", IME)
    sh("ime set --user 0", IME)
    time.sleep(0.7)
    note = ("--es title", shlex.quote(lang["title"]), "--es text", shlex.quote(lang["text"]))
    start(".capture.CaptureActivity", *note)
    time.sleep(5.5)  # until the green microphone badge in the status bar is gone
    shot(store, "01-keyboard")
    x = WIDTH - ENTER_X if locale in RTL else ENTER_X
    sh(f"input swipe {x} {ENTER_Y} {x} {ENTER_Y + 2} 900")  # hold Enter: emoji
    time.sleep(1.6)
    shot(store, "03-emoji")
    start(".capture.CaptureActivity", *note)
    time.sleep(2)
    sh(f"am start --user 0 -n {PKG}/.recognizer.RecognizeActivity -a android.speech.action.RECOGNIZE_SPEECH")
    time.sleep(2)
    shot(store, "04-everywhere")
    sh("input keyevent KEYCODE_BACK")
    print(locale, flush=True)
