# Trident Reforged

**Makes the trident a truly useful late-game ranged weapon.**

Trident Reforged improves the vanilla trident without taking away what makes it unique. It makes Impaling useful against all mobs, helps Loyalty tridents survive falling into the void, and offers optional faster returns.

## Features

### Improved Impaling

- Impaling can affect **all mobs**, rather than only its vanilla aquatic targets.
- Adds **+1.5 damage per enchantment level** to thrown tridents by default.
- The bonus does not apply to melee attacks.
- The damage bonus and target behavior can be customized.

### Loyalty Void Protection

- A thrown trident with Loyalty starts its normal vanilla return when it reaches **Y = -60**.
- An additional safeguard prevents a Loyalty trident from being removed by the void before **Y = -200**.
- Tridents without Loyalty and other entities are not affected by this safeguard.
- Void protection can be disabled in the configuration.

### Accelerated Return

- Optionally doubles the trident's return acceleration.
- Can accelerate every Loyalty return, or only a return triggered after the trident falls into the void.
- The two acceleration modes are mutually exclusive.

## Configuration

Settings are stored in `config/trident_reforged.json` and are created automatically on first launch.

| Setting | Options | Default |
|---|---|---|
| `impalingDamagePerLevel` | `1.0`, `1.5`, `2.0`, `2.5` | `1.5` |
| `impalingAffectsAllEntities` | `true` / `false` | `true` |
| `loyaltyVoidproof` | `true` / `false` | `true` |
| `acceleratedReturn` | `true` / `false` | `false` |
| `acceleratedReturnAfterVoid` | `true` / `false` | `false` |

You can edit the JSON file manually or use the in-game settings screen provided by **Mod Menu**. Mod Menu is optional; the mod's configuration file works without it. Settings changed through the Mod Menu screen are saved immediately. After manually editing the JSON file, restart the game or server to reload the configuration.

In singleplayer, the integrated server and client share the same running instance and configuration. On a dedicated server, gameplay settings must be configured on the server. The Mod Menu screen is client-side and does not edit a dedicated server's configuration remotely.

## Requirements

- Minecraft Java Edition **26.3**
- Fabric Loader **0.20.1** or newer
- Fabric API **0.168.0+26.3** or compatible version for the target Minecraft release
- Java **25**
- [Mod Menu](https://modrinth.com/mod/modmenu) is optional and only needed for the in-game configuration screen.

The mod is intended to be installed on both the client and the server in multiplayer.

## Building from source

This project includes a Windows build helper, so a separately installed Gradle distribution or an IDE is not required.

1. Install **Java 25** and make sure `java -version` reports version 25.
2. Extract or clone this repository.
3. Run `build.bat` on Windows.
4. After a successful build, the mod JAR will be located in `build/libs/`.

The build helper downloads Gradle 9.9.1 on its first run and verifies the downloaded distribution. You can also build with Gradle 9.9.1 directly by running `gradle build` from the project directory.

## License

No license has been selected for this repository yet. Unless a license is added, the source code remains subject to the default copyright rules; do not assume that it is available for reuse, modification, or redistribution.

## Credits

Created by **Phrenzye**, with extensive AI assistance during implementation, debugging, configuration, and documentation.
