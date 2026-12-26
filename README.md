<p align="center"><img src="src/main/resources/assets/sneak-addons/icon.png" width="128" alt="Sneak addons icon"></p>

# Sneak addons

Small client-side additions to Minecraft sneaking, by **F4ress** and **AKOMU WORKS**.

## Features

- **Sneak in GUIs.** Keep sneaking, or start and stop sneaking, while your inventory, a chest, a furnace or any other container is open.
- **Switch sneak mode with a key.** Turn vanilla "Toggle Sneak" on or off without opening the options. Default key: **K** (change it in Options → Controls → Key Binds → Sneak addons).

### How sneaking in a GUI works

| Sneak mode | Behaviour with a container open |
|---|---|
| Hold | You sneak while the sneak key is held. |
| Toggle | Tap the sneak key to switch sneaking. Shift-clicking items does not switch it. |

New sneak presses are ignored while you type in a text field (anvil, creative search), ride something (it would dismount you) or fly (it would make you descend).

**Known limitation:** the recipe book search box is not detected as a text field, so holding Shift there also sneaks in hold mode.

Some servers with strict anti-cheat may not allow input while a GUI is open. Check the server rules.

## Requirements

| | |
|---|---|
| Minecraft | 1.19 to 26.4.1 (one jar per version) |
| Loader | Fabric Loader (latest recommended) |
| Dependency | Fabric API |
| Java | 17 up to 1.20.4, 21 for 1.20.5 to 1.21.11, 25 for 26.x |

Client-side only. The server does not need the mod.

## Installation

1. Install Fabric Loader for your Minecraft version.
2. Put Fabric API and the Sneak addons jar matching your version (`+mc<version>` in the file name) from [Releases](https://github.com/F4ress01/Sneak-addons/releases) into your `mods` folder.

## Tested

CI compiles every supported version. The in-game tests run on 1.21.11 only, so other versions have not been play-tested.

## Building

```sh
./gradlew build                # jar in build/libs, runs unit tests
./gradlew runClientGameTest    # in-game tests (starts a real client)
./gradlew runClient            # start a development client
```

The default target is 1.21.11. Other versions need `-Pminecraft_version`, `-Pfabric_api_version` and matching Java and Loom; see the `versions` job in `.github/workflows/build.yml`. Version-specific code is in `src/compat`.

## Releasing

1. Set `mod_version` in `gradle.properties` and add a matching `## [x.y.z]` section to `CHANGELOG.md`.
2. Merge to `main`. When the build and in-game tests pass, CI creates a **draft** release.
3. Review it under Releases and click **Publish release**.

## Roadmap

NeoForge and Forge. The sneaking rules live in the `core` package, which has no Minecraft or Fabric imports, so ports can reuse it.

## License

[MIT](LICENSE)
