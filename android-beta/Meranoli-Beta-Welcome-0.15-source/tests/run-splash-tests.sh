#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
dir="$root/app/build/splash-tests"
mkdir -p "$dir"
javac -encoding UTF-8 -d "$dir" "$root/app/src/main/java/com/meranoli/beta/SplashGeometry.java" "$root/tests/com/meranoli/beta/SplashGeometryCheck.java"
java -cp "$dir" com.meranoli.beta.SplashGeometryCheck
