#!/bin/sh
# demo.sh on|off: a tidy status bar (09:41, full battery, no notifications) while capturing
d(){ adb shell am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
if [ "$1" = on ]; then adb shell settings put global sysui_demo_allowed 1; d enter; d clock -e hhmm 0941; d battery -e level 100 -e plugged false; d network -e wifi show -e level 4; d network -e mobile hide; d notifications -e visible false; d status -e alarm hide -e volume hide -e bluetooth hide -e location hide
else d exit; adb shell settings put global sysui_demo_allowed 0; fi
