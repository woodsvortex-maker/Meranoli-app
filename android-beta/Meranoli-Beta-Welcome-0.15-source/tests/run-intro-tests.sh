#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
dir="$root/app/build/intro-tests"
mkdir -p "$dir"
javac -encoding UTF-8 -d "$dir" "$root/app/src/main/java/com/meranoli/beta/IntroRoute.java" "$root/app/src/main/java/com/meranoli/beta/IntroGeometry.java" "$root/tests/com/meranoli/beta/IntroChecks.java"
java -cp "$dir" com.meranoli.beta.IntroChecks
