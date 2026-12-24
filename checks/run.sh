#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/checks
java -m jdk.compiler/com.sun.tools.javac.Main --release 17 -d build/checks app/src/main/java/dev/justtalk/{Format,Guard}.java checks/Checks.java
java -cp build/checks dev.justtalk.Checks
