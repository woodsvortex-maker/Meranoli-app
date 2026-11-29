#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="${TMPDIR:-/tmp}/meranoli-attribution-icons-$$"
mkdir -p "$out/com/meranoli/beta"
# Minimal resource IDs for the pure-Java mapping test, not an Android UI test.
cat > "$out/com/meranoli/beta/R.java" <<'RCLASS'
package com.meranoli.beta;
final class R { static final class drawable {
  static final int attribution_color_instagram=1,attribution_color_facebook=2,attribution_color_x=3,
  attribution_color_reddit=4,attribution_color_tiktok=5,attribution_color_youtube=6,
  attribution_color_google=7,survey_openai=8,attribution_color_claude=9,
  attribution_color_googlegemini=10,attribution_family_friends=11;
}}
RCLASS
javac -encoding UTF-8 -d "$out" "$out/com/meranoli/beta/R.java" app/src/main/java/com/meranoli/beta/AttributionChoice.java app/src/main/java/com/meranoli/beta/AttributionIcons.java tests/com/meranoli/beta/AttributionIconsCheck.java
java -cp "$out" com.meranoli.beta.AttributionIconsCheck
rm -rf "$out"
