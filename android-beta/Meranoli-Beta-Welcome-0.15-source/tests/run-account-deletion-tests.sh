#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
: "${JSON_JAR:?Set JSON_JAR to a trusted org.json jar}"
dir="$root/app/build/account-deletion-tests"
mkdir -p "$dir"
javac -encoding UTF-8 -cp "$JSON_JAR" -d "$dir" "$root/tests/support/com/meranoli/beta/BuildConfig.java" "$root/app/src/main/java/com/meranoli/beta/AccountDeletionApi.java" "$root/tests/com/meranoli/beta/AccountDeletionApiCheck.java"
java -cp "$dir:$JSON_JAR" com.meranoli.beta.AccountDeletionApiCheck
