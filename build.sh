#!/usr/bin/env bash
# Offline build for RedstoneGuard.
#
# Preferred build (needs Maven + network):      mvn -q clean package
# This script is the fallback used when Maven/Maven Central are unavailable: it compiles with the
# Eclipse batch compiler (ECJ) and packages the jar with Python's zipfile.
#
# Requirements:
#   JAVA_RUNTIME  path to a java 17+ runtime (javac not required)
#   ECJ_JAR       path to an Eclipse JDT jar that contains org.eclipse.jdt.internal.compiler.batch.Main
#   BUKKIT_JAR    path to any Spigot/CraftBukkit server jar (its org/bukkit classes are the API)
#
# Example:
#   JAVA_RUNTIME=$HOME/.local/jre ECJ_JAR=ecj.jar BUKKIT_JAR=spigot.jar ./build.sh
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${JAVA_RUNTIME:?set JAVA_RUNTIME to a java 17+ runtime directory}"
: "${ECJ_JAR:?set ECJ_JAR to an Eclipse JDT jar}"
: "${BUKKIT_JAR:?set BUKKIT_JAR to a Spigot/CraftBukkit server jar}"

OUT="$ROOT/build"
CLASSES="$OUT/classes"
STAGE="$OUT/stage"
JAR="$OUT/RedstoneGuard-1.0.1.jar"

rm -rf "$CLASSES" "$STAGE" "$JAR"
mkdir -p "$CLASSES" "$STAGE"

echo "==> compiling"
"$JAVA_RUNTIME/bin/java" -cp "$ECJ_JAR" org.eclipse.jdt.internal.compiler.batch.Main \
    -cp "$BUKKIT_JAR" -source 8 -target 8 -warn:none -d "$CLASSES" \
    "$ROOT"/sources/com/wish/*.java

echo "==> packaging"
cp "$ROOT"/resources/plugin.yml "$ROOT"/resources/config.yml "$STAGE"/
cp -r "$CLASSES"/com "$STAGE"/
python3 - "$STAGE" "$JAR" <<'PY'
import os, sys, zipfile
stage, jar = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as z:
    for root, _dirs, files in os.walk(stage):
        for name in files:
            full = os.path.join(root, name)
            z.write(full, os.path.relpath(full, stage))
print("wrote", jar)
PY

echo "==> done: $JAR"
