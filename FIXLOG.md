# FIXLOG

Platform: Spigot (Bukkit API) — original targets **1.8.8+** (`plugin.yml` has no `api-version`, class major 52 = Java 8)
Java target: **8** (source/target 1.8)
Build: Maven `pom.xml` added (fallback: `build.sh`)

## Inventory (Phase 0)

| Item | Finding |
|---|---|
| Platform | Bukkit/Spigot (`org.bukkit.*` only, no NMS, no `net.minecraft.server`, no `io.papermc`) |
| API version | No `api-version` in `plugin.yml`; original `pom.properties` says `spigot-api` and `MANIFEST` says `Build-Jdk-Spec: 1.8` |
| Java | class major 52 -> Java 8 |
| Dependencies | none beyond the server API (no Vault, no ProtocolLib, no shaded libs) |
| Resources | `plugin.yml` + `config.yml` present in `resources/`; both are shipped verbatim |
| Obfuscation | none — original class/field/method names intact (debug info also present) |
| Decompiler | **JADX** (the `/* JADX WARN: ... */` headers and the `Method not decompiled` stub) |
| Original jar | not in the repo, but **all original `.class` files are** under `resources/com/wish/` — used as the bytecode oracle |

Method-level diffs were checked against the original classes for all 10 classes; every method except
`RedstoneBlocker.<init>` was confirmed byte-for-byte equivalent logic, so only that one was rewritten.

## Build setup

- Added `pom.xml` (groupId/artifactId/version taken from `resources/META-INF/maven/.../pom.properties`):
  Java 8, `spigot-api` (provided), `sourceDirectory = sources`, resources from `resources/` with
  filtering **off**, `META-INF/` and stale `com/**` `.class` files excluded from the jar.
- Added `build.sh`: offline build path (ECJ batch compiler + Python zip packaging) for machines without
  Maven/Maven Central access. Produces `build/RedstoneGuard-1.0.1.jar`.
- Added `.gitignore` for `build/`, `target/`, `*.log`.

## Fixes

1. **[confirmed] `RedstoneBlocker.java` — `RedstoneBlocker(RedstoneGuard)` reconstructed from bytecode.**
   The decompiler emitted
   `throw new UnsupportedOperationException("Method not decompiled: ...")`
   (649 bytes of original bytecode). That is a *runtime* failure: `RedstoneGuard.registerRedstoneBlocker()`
   runs from `onEnable()`, so the plugin would have thrown and disabled itself at startup.
   Rebuilt instruction-by-instruction from `resources/com/wish/RedstoneBlocker.class`:
   - config reads in original order: `blocks.threshold.GLOBAL` (default 3), `block_effect`,
     `block_period` (3000), `block_effect_data`, `chunks.threshold` (1024),
     `tracking.block_id_format` (`%x%/%y%/%z%`), `tracking.chunk_id_format` (`%x%/%z%`),
     `effects.offset.{x,y,z}` (0.5 / 0.0 / 0.5)
   - `new RedstoneCache(config)`, `new NotificationManager(plugin)`
   - loop over `config.getConfigurationSection("blocks.threshold").getKeys(false)`, reading each
     threshold, mapping the 7 known keys to `MaterialHelper` fields (`switch` on the key string)
   - the whole loop wrapped in the original `try { ... } catch (IllegalArgumentException e) {}`
     (exception table: pc 263–640 -> handler 643, catch type `java/lang/IllegalArgumentException`)
   - replaced the 8 `/* JADX WARN: Removed duplicated region ... */` comments with one short note
   Verified: method/field signature set of the rebuilt class is **identical** to the original, and the
   first 103 instructions (every config read and both sub-object constructions) are identical to the
   original; remaining differences are javac-vs-ECJ `switch`-lowering only (semantically equivalent).

2. **[confirmed] `NotificationManager.java` — `merge` lambda restored as `Integer::sum`.**
   Decompiled form was `(v0, v1) -> { return Integer.sum(v0, v1); }`; the original constant pool holds a
   `LambdaMetafactory` bootstrap whose implementation handle is `java/lang/Integer.sum:(II)I`, i.e. a
   method reference. Rewritten to `Integer::sum`. Behaviour identical; only synthetic lambda names differ
   now (`lambda$1`/`lambda$2` from ECJ vs `lambda$notifyStaff$0/1`), which no caller can observe.

No other source change was needed. Everything else compiled as-is and matches the original classes.

## Stubs / TODO(decompile-fix)

- None. No method is stubbed and no `UnsupportedOperationException` remains.

## Runtime verification (Phase 4) — done

Server used: **Spigot 1.11.2** (real server jar, Java 11 runtime; 1.8.8 was not available offline).
The plugin builds against the 1.8.8-era API surface, which is unchanged through 1.13.2.

| Check | Result |
|---|---|
| `Loading RedstoneGuard v1.0.1` / `Enabling RedstoneGuard v1.0.1` | OK, no `InvalidPluginException` |
| `RedstoneGuard has been successfully enabled!` | OK |
| `/rg` statistics output | OK — `Block Period: 2000ms`, `Global Threshold: 2`, cache status printed |
| `/rg reload` | OK — `configuration reloaded successfully!` |
| `/rg bogus` | OK — `Unknown argument: bogus` |
| `stop` / `onDisable` | OK — clean shutdown, no exceptions |
| Default `config.yml` generated | OK, matches `resources/config.yml` |
| Threshold table actually populated | OK — probe read the live field: 7 entries <br>`REDSTONE_BLOCK->3, DISPENSER->3, REDSTONE_WIRE->2, DROPPER->3, REDSTONE_TORCH_ON->4, DIODE->2, REDSTONE_COMPARATOR->4` (matches `config.yml`) |
| Redstone blocking behaviour | OK — synthetic `BlockRedstoneEvent`s on a `REDSTONE_WIRE` block with `blocks.threshold.REDSTONE_WIRE: 2`: first 3 activations pass, from the 4th on `setNewCurrent(0)` (blocked) and counters increment (`totalActivated=5 totalBlocked=3`) |

Caution about the `Chunk` test: `Chunk.getX()`/`getZ()` resolved as `Block`-typed methods in the
decompile, which is the original code (`toXYZId(Chunk)`), so it was left untouched.

## Unverified

- **No player was online** during the tests, so these paths ran but with no player context:
  `RedstoneGuard.bypass` permission handling, the notification broadcast to staff
  (`NotificationManager.notifyStaff`), and `%player%` substitution (falls back to `Desconocido`).
- **`PistonBlockListener`** (`max_piston_push = 4`) was not fired by a real piston.
- **Visual effects** (`block_effect: SMOKE`) were not observed client-side.
- **Not tested on actual 1.8.8**: the class files target Java 8 and use only 1.8-era API, but the runtime
  verification ran on 1.11.2 because a 1.8.8 server jar was not reachable from this sandbox.
- **`plugin.yml` has no `api-version`** — correct for the legacy line; on 1.13+ servers Bukkit will
  assume the legacy material API, which is what `MaterialHelper` was written for.
