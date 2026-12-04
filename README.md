# RedstoneGuard-src

Decompiled source of **RedstoneGuard** — a Bukkit/Spigot plugin (Minecraft Java 1.8.8+) for
redstone and piston activity control.

- `sources/com/wish/` — decompiled Java sources (JADX), repaired so they compile and run
- `resources/` — `plugin.yml`, `config.yml`, and the **original `.class` files** (bytecode oracle)
- `FIXLOG.md` — every fix, with the confirmed/speculative split and the runtime test results

## Build

Preferred (needs Maven + network):

```bash
mvn clean package        # -> target/RedstoneGuard-1.0.1.jar
```

Offline fallback (used when Maven Central is unreachable; needs a Java 17+ runtime, an ECJ jar and a
Spigot server jar):

```bash
JAVA_RUNTIME=/path/to/jre \
ECJ_JAR=/path/to/ecj.jar \
BUKKIT_JAR=/path/to/spigot-1.11.2.jar \
./build.sh               # -> build/RedstoneGuard-1.0.1.jar
```

Target is Java 8; the plugin uses only the legacy (<= 1.13.2) Bukkit API and has no third-party
dependencies.
