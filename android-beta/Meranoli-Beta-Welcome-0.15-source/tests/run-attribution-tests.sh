#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="${TMPDIR:-/tmp}/meranoli-attribution-tests-$$"
mkdir -p "$out"
javac -encoding UTF-8 -d "$out" app/src/main/java/com/meranoli/beta/AttributionChoice.java tests/com/meranoli/beta/AttributionChoiceCheck.java
java -cp "$out" com.meranoli.beta.AttributionChoiceCheck
