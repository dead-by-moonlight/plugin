# Dead by Moonlight

**Dead by Moonlight** is a Minecraft (Spigot/Paper) plugin that recreates the asymmetric multiplayer horror game *Dead by Daylight* inside Minecraft.

One player takes the role of the **Killer**, hunting down a team of **Survivors**. The Survivors must cooperate to repair Generators, power the Exit Gates, and escape — while the Killer tries to catch them, hook them, and sacrifice them all to the Entity before they get away.

The plugin is map-driven and highly extensible: server owners build their own arenas in-game, and developers can add their own perks, items, status effects, and world objects through a [public API](#extending-the-plugin).

## Features

- **Asymmetric 1-vs-many gameplay** — one Killer against a team of Survivors, each with their own objectives and handbook.
- **Faithful core mechanics** — Generators, Exit Gates, the Hatch, Hooks, Pallets, vaulting, Totems (Hex & Boon), Chests, skill checks, terror radius, scratch marks, auras, and the Endgame Collapse.
- **Health-state system** — Healthy → Injured → Dying → Hooked, with carrying, wiggling, unhooking, mending, and a three-stage sacrifice.
- **65+ perks** — 35+ Killer perks and 30+ Survivor perks (standard, Hex, and Boon varieties), each fully configurable.
- **Items & rarities** — Medkits and Toolboxes across multiple rarity tiers, found in Chests.
- **Status effects** — Exposed, Exhausted, Broken, Endurance, Haste, Haemorrhage, Mangled, Oblivious, Undetectable, and more.
- **Scoring system** — Bloodpoint-style categories (Altruism, Boldness, Brutality, etc.) and a per-Trial results screen.
- **In-game arena builder** — create and configure maps without leaving Minecraft, using a selection wand and spawn-point tools.
- **Join signs** — clickable signs that report arena status (open / full / in progress / being edited) and let players join.
- **Onboarding** — built-in handbooks, tips, and an advisor to teach new players the ropes.
- **Localization** — all player-facing text lives in language files and is translatable via [Crowdin](https://crowdin.com/).
- **Developer API** — register custom content and listen to in-game events without forking the plugin.

## Requirements

| | |
|---|---|
| **Minecraft / Server** | Spigot or Paper, API version `1.20` |
| **Java** | 21+ |
| **Required dependency** | [ProtocolLib](https://www.spigotmc.org/resources/protocollib.1997/) |
| **Optional dependency** | [Vault](https://www.spigotmc.org/resources/vault.34315/) |

## Installation

1. Download `DeadByMoonlightSpigot_v<version>.jar` (see [Getting the plugin](#getting-the-plugin) below).
2. Install [ProtocolLib](https://www.spigotmc.org/resources/protocollib.1997/) into your server's `plugins/` folder.
3. Drop the Dead by Moonlight jar into `plugins/`.
4. Restart the server. The plugin generates its configuration and language files on first run.

> **Tip:** For the intended experience, players should set their in-game particle setting to **All**.

### Getting the plugin

- **Players / server owners:** download the latest release from the [SpigotMC resource page](https://www.spigotmc.org/resources/dead-by-moonlight.83310/) or from the [GitHub Releases](../../releases) of this repository.
- **Developers:** build it yourself from source — see [Building from source](#building-from-source).

## Getting started

Once the plugin is installed, an admin needs to build at least one **Arena** before players can play.

### Building an arena

```
/dbm creator create <arenaName>    # create a new arena and enter the build session
/dbm creator edit <arenaName>      # re-open an existing arena for editing
```

While in a build session you use the **Selection Wand** and spawn-point tools to place the required elements:

- a **Lobby** spawn point,
- **Survivor** spawn points,
- a **Killer** spawn point,
- **Hooks**,
- two **Exit Levers** (exit gates),
- and **World Objects** (Generators, Totems, Chests, …).

Per-object settings can be tuned by selecting a placed World Object and running:

```
/dbm creator set <key> <value>     # set a global or selected-object config value
/dbm creator finish                # leave the build session
```

> An arena must satisfy all placement requirements (lobby, spawns, hooks, exit levers, minimum/maximum Survivor counts, enough World Object spawn points) before it becomes joinable. The plugin reports anything that's missing.

### Playing

```
/dbm play                          # join the fullest arena that isn't full yet
/dbm join <arenaName>              # join a specific arena
/dbm leave                         # leave the arena / game
```

Inside the lobby, players choose their team (Killer or Survivor) and ready up. Each player can equip up to **4 perks**. New players are handed a **handbook** explaining their role.

### Commands

| Command | Description |
|---|---|
| `/dbm` | Base command |
| `/dbm help` | List all commands |
| `/dbm play` | Join the fullest non-full arena |
| `/dbm join <arena>` | Join a specific arena |
| `/dbm leave` | Leave the arena/game |
| `/dbm list <arenas\|perks\|items\|gamecomponents\|worldobjects\|statuseffects>` | List the installed/available objects of a type |
| `/dbm creator create\|edit <arena>` | Create (if needed) and open an arena for editing |
| `/dbm creator delete <arena>` | Delete an arena (the file is renamed, not erased) |
| `/dbm creator set <key> <value>` | Set a config value in the current build session |
| `/dbm creator finish` | Leave the build session |
| `/dbm admin start` | Force-start the currently joined Trial |

## How it plays

**Survivors** are dropped into the Trial Grounds and must:

1. **Repair Generators** scattered across the map by completing skill checks.
2. Once enough Generators are done, **power and open the Exit Gates** and walk out.
3. Alternatively, if they're the last one alive, escape through the **Hatch**.

Along the way they can heal each other, search Chests for items, cleanse/bless Totems, drop Pallets to stun the Killer, and vault through windows to gain distance.

**The Killer** must stop them by:

1. Chasing Survivors using **scratch marks** and **alerts**, and attacking with **Quick** or **Lunge** attacks.
2. **Downing** Survivors, picking them up, and carrying them to a **Hook**.
3. **Sacrificing** Survivors (three hook stages) before they can repair the Generators and escape.

When the Exit Gates are powered or the Hatch is closed, the **Endgame Collapse** begins — a final countdown after which any remaining Survivors are sacrificed.

A full set of in-game handbooks (one for each role) explains these mechanics to players in detail.

## Extending the plugin

Dead by Moonlight ships with a public, framework-independent API so you can add your own content — perks, items, game components, status effects, and world objects — and react to in-game events, all without forking the plugin.

- **[Dead by Moonlight API](https://github.com/dead-by-moonlight)** — the core API. Implement `PerkCore`, `ItemCore`, `StatusEffectCore`, `WorldObjectCore`, or `GameComponentCore`, bundle them into an `Extension`, and register it in your plugin's `onLoad()`.
- **[Spigot Helper](https://github.com/dead-by-moonlight)** — optional convenience library that bridges the API with Bukkit/Spigot types (turn a `JavaPlugin` into an `Extension`, convert between DBM and Bukkit objects, read config, etc.).
- **[API example plugin](https://github.com/dead-by-moonlight/api-example)** — a worked example that walks through writing and registering a custom perk.

Both libraries are published to the following Maven repository:

```xml
<repository>
    <id>gyongyosi-releases</id>
    <url>https://repo.gyongyosi.dev/releases</url>
</repository>
```

## Building from source

This is a multi-module Maven project. The build is split into the framework-independent **game logic** (`main/`) and the **Spigot** integration (`spigot/`). Since Spigot plugin is the only implementation of the API for now, the framework-independent game logic resides in this project.

### Prerequisites

- JDK 21
- Maven 3.x

### Build

```bash
mvn clean package
```

The runnable, shaded server plugin is produced by the `spigot-package-release` module:

```
spigot/spigot-package-release/target/DeadByMoonlightSpigot_v<version>.jar
```

A separate `spigot-package-debug` module produces a debug build that additionally includes test/debug commands.

### Module overview

| Module | Purpose |
|---|---|
| `main/api-impl` | Implementation of the core API |
| `main/item` | Items (medkits, toolboxes) |
| `main/world-object` | Generators, Hooks, Totems, Chests, Hatch, … |
| `main/perk` | All built-in perks |
| `main/status-effect` | Status effects |
| `main/event` | Event system implementation |
| `main/onboarding` | Handbooks, tips, and the advisor |
| `spigot/spigot-main-impl` | The Bukkit `JavaPlugin` entry point and Spigot glue |
| `spigot/spigot-helper-impl` | Spigot Helper implementation |
| `spigot/spigot-util` | Spigot utilities |
| `spigot/spigot-package-release` | Shaded, distributable release jar |
| `spigot/spigot-package-debug` | Shaded debug jar (with test commands) |

## Localization

All player-facing strings live in YAML language files (`en.yml` and its translated counterparts). Translations are managed through Crowdin — see [`crowdin.yml`](crowdin.yml). Contributions of new translations are welcome.

## Contributing

Contributions are welcome! If you'd like to fix a bug, add a feature, or improve a translation:

1. Open an issue first to discuss larger changes.
2. Fork the repository and create a feature branch.
3. Make sure the project builds (`mvn clean package`) and existing tests pass.
4. Open a pull request describing your change.

For adding gameplay content (perks, items, etc.), prefer building an **Extension** against the [API](#extending-the-plugin) rather than modifying the core where possible.

## License

Dead by Moonlight is released under the **GNU General Public License v3.0**. See [LICENSE.md](LICENSE.md) for the full text.

> *Dead by Daylight* is a trademark of Behaviour Interactive. This project is an unofficial, fan-made recreation and is not affiliated with or endorsed by Behaviour Interactive.
