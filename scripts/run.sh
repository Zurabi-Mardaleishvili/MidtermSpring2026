#!/usr/bin/env sh
set -eu

# Builds (if needed) and runs the game through Maven.
# Pass game flags after "--", e.g. scripts/run.sh --bots 3 --games 5 --quiet
mvn -q package -DskipTests
java -jar target/uno-cli.jar "$@"
