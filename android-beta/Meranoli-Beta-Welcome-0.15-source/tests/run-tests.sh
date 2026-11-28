#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
dir="$root/app/build/tap-tests"
mkdir -p "$dir"
javac -d "$dir" "$root/app/src/main/java/com/meranoli/beta/QuestionHitTest.java" "$root/tests/com/meranoli/beta/QuestionHitTestCheck.java"
java -cp "$dir" com.meranoli.beta.QuestionHitTestCheck
