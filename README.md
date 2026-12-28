# Aegis Chronicles

**Minecraft Forge mod for Minecraft 1.20.1**  
Mod ID: `aegischronicles` · Project version on `main`: `1.0.1` · Java 17

Aegis Chronicles adds superhero-inspired equipment to Minecraft: four armour collections and signature items.

## Compatibility

- Minecraft Java Edition **1.20.1**
- **Minecraft Forge** 47.3.10 or newer in the 1.20.1 line
- **Java 17**
- Not compatible with Fabric or NeoForge builds.

## Content on the current main branch

- Armour sets inspired by Iron Man, Captain America, Thor and Doctor Doom.
- Stormbreaker and Vibranium Shield items.
- A dedicated creative tab.
- Brazilian Portuguese and English translations.
- Set effects and abilities implemented in the source.

Experimental changes in open pull requests are not part of the stable branch until merged and tested.

## Installation

1. Install Minecraft 1.20.1 and a compatible Forge 47.x profile.
2. Launch the Forge profile once, then close the game.
3. Place the official release JAR in the instance's `mods` folder.
4. Launch the Forge profile.

Use the JAR attached to an official release. GitHub's **Source code** ZIP is not a mod file.

## Controls

The ability key is named **Ability do conjunto**. View or change it in Options → Controls and resolve any key conflicts.

## Build from source

Requirements: JDK 17 and internet access for Gradle dependencies.

```bash
gradle wrapper --gradle-version 8.8 --distribution-type bin
./gradlew build
```

The JAR is generated in `build/libs/`. A GitHub Actions artifact is a test build, not a published CurseForge release.

## Release validation

CI success confirms compilation only. Rendering, armour fit, gameplay, multiplayer synchronisation and dedicated-server startup require in-game testing. See [RELEASE_TESTING.md](RELEASE_TESTING.md).

## Rights and third-party intellectual property

Original code, artwork and branding contributed to this project are reserved by their respective authors. Free download does not automatically grant permission to sell, repackage, redistribute modified copies or claim authorship of those original materials. Distribution remains subject to CurseForge's current platform terms.

This is an unofficial fan-made project. Marvel-related characters, names, marks and designs remain the property of their respective rights holders. This project is not affiliated with, endorsed by or sponsored by Marvel, Disney or any related company, and claims no ownership of their intellectual property.
