#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
: "${JSON_JAR:?Set JSON_JAR to a trusted org.json jar on your machine}"
dir="$root/app/build/profile-api-tests"
mkdir -p "$dir"
javac -encoding UTF-8 -cp "$JSON_JAR" -d "$dir" "$root/tests/support/com/meranoli/beta/BuildConfig.java" "$root/app/src/main/java/com/meranoli/beta/ProfileApi.java" "$root/tests/com/meranoli/beta/ProfileApiCheck.java"
java -cp "$dir:$JSON_JAR" com.meranoli.beta.ProfileApiCheck
