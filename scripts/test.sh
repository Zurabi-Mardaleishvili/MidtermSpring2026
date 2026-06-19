#!/usr/bin/env sh
set -eu

# Runs the characterization tests through Maven.
mvn -q test
