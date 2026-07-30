# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Vanilla Core is a Minecraft Paper/Spigot plugin (26.2+, Java 25+, no legacy version support) for Vanilla survival servers, providing PvP balance tweaks, custom mechanics, and built-in essentials commands (teleport, homes, warps, kits, social) so servers don't need extra plugins. Modrinth slug: `smpwatchdog` (project ID `GH4H8ndx`). WorldGuard is an optional `softdepend` (Mob Manager region bypass).

## Build & Run

Requires **JDK 25** on `PATH`/`JAVA_HOME` — the compiler, shade plugin, and ProGuard all need it to read Paper 26.2's class files (major version 69). Check with `java -version` before building; if the default JDK is older, prefix the command with a `JAVA_HOME`/`PATH` override pointing at a JDK 25 install.

```bash
mvn clean package              # standard build -> target/vanilla-core-<version>.jar
mvn clean package -Pobfuscate  # release build with ProGuard obfuscation (final jar has -final suffix)
```

There are no automated tests in this repo (no `src/test` sources) — validation is done by loading the jar on a real Paper server. `paper-test-server/` is a local, git-ignored Paper 26.2 server for manual testing; the plugin's runtime data folder is `paper-test-server/plugins/VanillaCore/` (`config.yml`, `messages.yml`, `homes.yml`, `warps.yml`, `teleports.yml`, `kits-data.yml`, `data/`). Deleting those files is how you reset to shipped defaults.

Docs site (Docusaurus, deployed by `.github/workflows/deploy-docs.yml`):

```bash
cd docs && npm ci && npm start   # dev server
cd docs && npm run build         # production build (CI runs this on Node 20)
```

Releases: publishing a GitHub Release triggers `.github/workflows/modrinth-publish.yml`, which builds from source, reads the version from `pom.xml`, and extracts that version's section from `CHANGELOG.md` as the Modrinth changelog. **The `CHANGELOG.md` section heading must match the `pom.xml` version or the publish fails.**

## Architecture

### Feature auto-discovery

Every gameplay feature implements `feature.Feature` (usually by extending `feature.BaseFeature`) and lives in the flat package `com.tejaslamba.vanillacore.features`. `manager.FeatureManager.loadFeatures()` scans that package via reflection/jar-entry walking at startup, instantiates every concrete `Feature` (requires a public no-arg constructor), and calls `onEnable`. **To add a new feature, drop a class directly in `features/` implementing `Feature` — no manual registration is needed.** Each feature owns:
- `getConfigPath()` → its `features.<key>` section in `config.yml`, checked for `.enabled`
- `getListener()` → an optional Bukkit `Listener` registered/unregistered automatically on enable/disable/toggle
- `getMenuItem()`/`getMenuLore()`/`onLeftClick`/`onRightClick`/`getDisplayOrder()` → its tile in the paginated `/smp` GUI (default behavior in `BaseFeature` just toggles `.enabled` in config and reloads)

`BaseFeature` also checks `isRemotelyDisabled()` (via `CDNManager`, a kill-switch fetched from `https://vanillacore.tejaslamba.com/cdn/manifest.json`) and maintenance mode before allowing toggles.

**ProGuard constraint:** `proguard.conf` keeps `features.*` class names precisely because `FeatureManager` finds them by reflection. Any *new* reflection-based lookup elsewhere in the codebase will silently break in `-Pobfuscate` builds unless a matching `-keep` rule is added. (Note: the `-keep` for `com.tejaslamba.vanillacore.Main` is stale — the main class is `VanillaCorePlugin`.)

### Listeners vs. Features

Bukkit event listeners live in `listener/` (one `[Feature]Listener` per feature/system) and are either returned by a `Feature.getListener()` or registered directly in `VanillaCorePlugin.onEnable()` for non-feature systems (teleport, kits, social, chat input, menu clicks, update notifications).

### Managers own state and config

Cross-cutting systems are managers under `manager/` (plus a few in their own packages: `database/`, `social/`, `itemlimiter/`, `enchantlimiter/`, `enderchestlimiter/`, `infiniterestock/`, `ritual/`), all instantiated once in `VanillaCorePlugin.onEnable()` and exposed via getters on the plugin instance (`plugin.getXManager()`, or `VanillaCorePlugin.getInstance()`). Key ones:
- `ConfigManager` — loads/saves `config.yml`; feature enabled-state and all tunables read through `plugin.getConfigManager().get().getBoolean/getString/...`
- `MessageManager` — loads `messages.yml`; **all player-facing text goes through it**, never hardcoded strings. Use `msg.sendPrefixed(sender, "path.to.key", "placeholder", value, ...)` / `get(path, replacements...)`; `MessageManager.parse(raw)` for a MiniMessage string. Placeholders are varargs name/value pairs, so a new message key needs both the `messages.yml` entry and matching placeholder names at the call site.
- `MenuConfigManager` / `MenuManager` / `menu/` — drive the paginated `/smp` GUI. Menus are read from a bundled `menus.yml` **resource** (`plugin.getResource("menus.yml")`) — it is intentionally not written to the data folder, so GUI layout is not server-editable; there is a read-only fallback to `plugins/VanillaCore/menus.yml` if one exists.
- Sub-GUI clicks are routed by `listener/MenuClickListener` on a `menu.GuiHolder` string id (e.g. `"mob-manager-settings"`) → handler in `listener/menu/`. A new sub-GUI needs both a `GuiHolder` id and an entry in that handler map.
- `CommandManager` — registers all commands from `command/` and their tab completion; several command classes back many command names (e.g. one `TeleportCommand` serves `/tpa`, `/spawn`, `/back`, `/tp`…). A new command needs an entry in `CommandManager.registerDefaults()` **and** a `commands:` block in `plugin.yml`.
- `ChatInputManager` — one-shot chat prompts for GUI flows (`requestInput(player, handler)`), consumed by `ChatInputListener`
- `CooldownManager` — shared cooldown map (milliseconds) with periodic async cleanup
- `DatabaseManager` — SQLite (via shaded `sqlite-jdbc`) backing store, primarily for social features
- `CDNManager` — polls the remote manifest for per-feature kill-switch / maintenance-mode flags and Modrinth update checks

### Config-driven, hot-reloadable

Nearly every feature is disabled by default and toggled purely through `config.yml`. `/smp reload [all|config|messages|menus|features]` re-reads the selected module and calls `reload()` on every feature/manager without a server restart — when adding config keys, read them through `ConfigManager` on demand (or re-read them in `reload()`) rather than caching at startup only.

## Conventions (from `.github/copilot-instructions.md`)

- **No comments in production code** — use clean, self-documenting names instead.
- New features go in `com.tejaslamba.vanillacore.features`; listeners in `com.tejaslamba.vanillacore.listener`, named `[Feature]Listener`.
- All features must be config-toggleable; document new config keys with comments in `config.yml` itself (comments belong in config, not code).
- Permission nodes follow `smp.[command].[subcommand]`; add tab completion for all arguments.
- Use `ConcurrentHashMap`/thread-safe collections for any shared state; use async scheduling for heavy work; early-return in hot event handlers.
- **Always update `CHANGELOG.md`** (Keep a Changelog format, `[Unreleased]` section) when making changes.
- **Always update the docs site** (`docs/docs/`, Docusaurus — the live wiki at https://vanillacore.tejaslamba.com) when adding/changing a feature; new feature pages go in `docs/docs/features/` and must also be added to `docs/sidebars.js`. `MODRINTH.md` stays minimal and links to the wiki.
- Never hallucinate features in docs/changelog — cross-reference actual source in `src/main/java/com/tejaslamba/vanillacore/`.
