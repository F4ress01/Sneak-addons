# Development

## Tested

CI compiles every supported version and starts the game with the mod on each one the test tool supports (not 26.3 and newer, 1.21.9 and a few others, listed in `.github/matrix.py`), checking that it loads and a world can be joined. The behaviour itself (sneaking in GUIs, the settings screen) is tested automatically on Fabric 1.21.11 only.

Pull requests build a small set of versions; `main` builds all of them.

## Building

```sh
./gradlew build                # jar in build/libs, runs unit tests
./gradlew runClientGameTest    # in-game tests (starts a real client)
./gradlew runClient            # start a development client
```

The default target is 1.21.11. Other versions need `-Pminecraft_version`, `-Pfabric_api_version` and matching Java and Loom; see the `versions` job in `.github/workflows/build.yml`. Version-specific code is in `src/compat`. The NeoForge build lives in `neoforge/` (`gradle build` there). Forge needs three toolchains: `forge/legacy` (1.19 to 1.20.1), `forge/fg6` (1.20.2 to 1.20.4) and `forge/fg7` (1.20.6 and newer).

## Re-running one version

- **A version failed in a run:** open the run in the Actions tab and click **Re-run failed jobs** (or the re-run icon next to one job). Only that is built again, and on `main` the draft release is then created.
- **Testing one version by hand:** Actions → Build → **Run workflow**, then choose the loader and type the Minecraft version. This never creates a release.

## Releasing

1. Set `mod_version` in `gradle.properties` and add a matching `## [x.y.z]` section to `CHANGELOG.md`.
2. Merge to `main`. When every build and test passes, CI creates a **draft** release.
3. Review it under Releases and click **Publish release**.

### Modrinth and CurseForge

Publishing a release also uploads the jars, for each site that is set up (Settings → Secrets and variables → Actions):

| Site | Secret | Variable |
|---|---|---|
| Modrinth | `MODRINTH_TOKEN` | `MODRINTH_PROJECT_ID` |
| CurseForge | `CURSEFORGE_TOKEN` | `CURSEFORGE_PROJECT_ID` |

Never put a token in a file in the repository. If an upload stops half way, run the **Publish** workflow again for one site.

