# DreamStalker

A psychological-horror Minecraft mod project for **Minecraft 1.20.1**, built with **Minecraft Forge 47.4.10** and **Java 17**.

DreamStalker is built around a hostile entity called **The Stalker** and a staged horror progression. The source project includes player progression data, stalking and learning logic, an aggression system, a custom entity model and renderer, and a separate Nightmare Realm dimension.

> **Development status:** This is a source-code project, not a confirmed finished release. Features listed here are represented in the included source/resources, but they have not necessarily all been verified in a running Minecraft client. Build the project and test it in-game before distributing it.

## Project information

| Item | Value |
| --- | --- |
| Mod ID | `dreamstalker` |
| Display name (`mods.toml`) | `glitched_dream watcher` |
| Project version | `1.0.0` |
| Minecraft version | `1.20.1` |
| Forge dependency in `build.gradle` | `1.20.1-47.4.10` |
| Java version | `17` |
| Gradle distribution configured in wrapper properties | `8.8` |
| Java package | `com.mussy.dreamstalker` |
| Author listed in `mods.toml` | `mussy` |
| License listed in `mods.toml` | `All Rights Reserved` |

## Requirements

- Java Development Kit (JDK) **17**.
- Minecraft **1.20.1** and Minecraft Forge **47.4.10** for running/testing the mod.
- Gradle **8.8**, or the included Gradle Wrapper once its launch scripts have been added.
- An internet connection may be needed the first time Gradle resolves the ForgeGradle plugin and Minecraft/Forge dependencies.

## Features represented in the source project

- **Dream progression:** configurable dream, stalking, and learning phase lengths.
- **Stalker entity:** custom entity, model, renderer, and AI goal classes.
- **Stalking and learning:** code for recording player locations and using stored information in stalking behaviour.
- **Aggression system:** code for later hostile encounters and attacks.
- **Wall-climbing navigation:** custom navigation implementation.
- **Nightmare Realm:** dimension definitions and a custom chunk generator.
- **Bed hiding:** player interaction for hiding under beds.
- **Bleeding and bandages:** bleeding effect, bandage item, and related handling.
- **Medic interaction:** handler for medical-treatment interactions.
- **Anti-cheat handling:** configurable handling for cheat commands and Creative/Spectator mode changes.
- **Configuration:** settings for phase lengths, the bleeding damage threshold, Nightmare Realm survival time, and anti-cheat enablement.

These are descriptions of code/resources present in the archive; they should not be treated as proof that every mechanic is complete or bug-free in-game.

## Default configuration

The common Forge configuration in `ModConfig.java` defines these defaults:

| Setting | Default | Allowed range |
| --- | ---: | ---: |
| `enableAntiCheat` | `true` | `true` / `false` |
| `phase1DreamDays` | `4` in-game days | 1–30 |
| `phase2StalkingDays` | `5` in-game days | 1–30 |
| `phase3LearningDays` | `8` in-game days | 1–30 |
| `heavyDamageBleedThreshold` | `5.0` damage | 1.0–40.0 |
| `nightmareSurviveSeconds` | `60` seconds | 10–300 |

Forge generates the common configuration file when the mod is launched. The exact generated file location depends on the Minecraft instance and Forge environment.

## Build the project

Open a terminal in the project root — the directory containing `build.gradle`.

### Option A: Use an installed Gradle 8.8

If Gradle 8.8 is installed and available on your PATH, run:

```bash
gradle build
```

### Option B: Generate and use the Gradle Wrapper

The archive currently contains:

- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties` (configured for `gradle-8.8-bin.zip`)

The archive does **not** currently contain the `gradlew` or `gradlew.bat` launcher scripts. The Wrapper is therefore not yet ready to run directly from this ZIP.

If you have Gradle 8.8 installed, generate the scripts from the project root with:

```bash
gradle wrapper --gradle-version 8.8 --distribution-type bin
```

After the command succeeds, the project should contain:

```text
gradle/
└── wrapper/
    ├── gradle-wrapper.jar
    └── gradle-wrapper.properties
gradlew
gradlew.bat
```

Then build with the appropriate launcher:

**Linux/macOS/compatible shell:**

```bash
./gradlew build
```

**Windows:**

```bat
gradlew.bat build
```

On Android, use a development environment that can execute Gradle and Java processes; simply placing the Wrapper files in the archive does not itself run the build.

### Build output

If the build succeeds, the compiled mod JAR should be generated in:

```text
build/libs/
```

Check the build output for errors before treating the JAR as ready to use.

## Install the compiled mod

1. Install Minecraft **1.20.1** with the matching Forge version.
2. Build the project and locate the compiled `.jar` in `build/libs/`.
3. Put the compiled mod JAR into that Minecraft instance's `mods` folder.
4. Launch Minecraft using the Forge 1.20.1 profile.

**Do not put the source ZIP or the project folder into the `mods` folder.** Minecraft needs the compiled mod JAR.

## Project structure

```text
DreamStalker-Forge-1.20.1/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── README.md
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── src/
    └── main/
        ├── java/com/mussy/dreamstalker/
        │   ├── HorrorMod.java
        │   ├── PlayerProgressionData.java
        │   ├── AntiCheatHandler.java
        │   ├── BandageAndBleedingHandler.java
        │   ├── HideUnderBedHandler.java
        │   ├── DimensionHandler.java
        │   ├── DreamStageHandler.java
        │   ├── StalkingAndLearningHandler.java
        │   ├── AggressionAttackHandler.java
        │   ├── StalkerEntity.java
        │   ├── StalkerAIGoals.java
        │   ├── StalkerModel.java
        │   ├── StalkerRenderer.java
        │   ├── ClimbableWallNavigation.java
        │   ├── BandageItem.java
        │   ├── BleedingEffect.java
        │   ├── GlitchDeathEffect.java
        │   ├── ModSounds.java
        │   ├── ModItems.java
        │   ├── NightmareChunkGenerator.java
        │   ├── ModConfig.java
        │   ├── MedicInteractionHandler.java
        │   ├── PredatorHuntingGoal.java
        │   └── CustomMeshLoader.java
        └── resources/
            ├── META-INF/mods.toml
            ├── pack.mcmeta
            ├── mod.png
            ├── data/dreamstalker/
            │   ├── dimension/
            │   ├── dimension_type/
            │   └── recipes/
            └── assets/dreamstalker/
                ├── lang/en_us.json
                ├── models/item/
                ├── models/entity/
                ├── textures/entity/
                ├── textures/item/
                └── sounds.json
```

The archive contains **21 Java source files**. Some files declare additional nested classes, so the number of class declarations is higher than the number of Java files.

## Known items to finish/check

- `sounds.json` declares the custom sound events `mock_death` and `glitch_kill`, but matching custom `.ogg` files are not present in the current archive's sounds folder. Add the audio files or update the sound definitions before expecting those custom sounds to play.
- `en_us.json` currently includes a subtitle for `mock_death`, but does not include `subtitles.dreamstalker.glitch_kill`. Add that translation if the `glitch_kill` sound should display a subtitle.
- The Gradle Wrapper launcher scripts (`gradlew` and `gradlew.bat`) are not included yet. Generate them using the command in the build section, or use an installed Gradle 8.8.
- A successful Gradle build and an in-game test are still required to confirm the project compiles and behaves correctly.

## Development notes

- Keep Java source files in `src/main/java/com/mussy/dreamstalker/`.
- Keep models, textures, language files, and sound definitions in `src/main/resources/assets/dreamstalker/`.
- Keep dimension definitions and recipes in `src/main/resources/data/dreamstalker/`.
- Use the mod ID `dreamstalker` consistently in registrations and resource locations.
- Test changes with Minecraft 1.20.1 and Forge 47.4.10.

## Credits

Created by the project author listed in `mods.toml`: **mussy**.
