# GoldStairs

A Fabric mod for Minecraft Java 26.3. Use `/goldstairs` to receive a special gold-looking block. Placing it creates a three-wide, nine-step birch staircase in the direction you are facing.

## Requirements
- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.170.0+26.3
- Java 25

## Build
Run `sh ./gradlew build` (Windows: `gradlew.bat build`). The launcher downloads Gradle 9.9.4 on first use. The mod JAR is created in `build/libs/`.

## GitHub Actions
Pushes to `main` and manual workflow dispatch run the Gradle build. The workflow uploads the distributable JAR as the `goldstairs-1.0.0` artifact.

## Use
1. Install Fabric Loader and Fabric API for Minecraft 26.3.
2. Put `goldstairs-1.0.0.jar` into your `.minecraft/mods` folder.
3. Launch the Fabric profile.
4. Run `/goldstairs`, then place the received block.

The special block clears the staircase's approach and headroom before building. Blocks and container contents in that exact area are removed without drops. Back up important worlds before using it.
