# Block Scanner — Minecraft 1.8.9 Forge

A separate client-side Forge mod for scanning a rectangular Minecraft 1.8.9 area and exporting an MCEdit `.schematic` file. It does not alter the SoloSkyblock server plugin.

## What it captures

- Block IDs and metadata for scanned positions.
- Tile-entity NBT (for example, chest contents and sign text).
- A schematic that can be tested in a disposable world or pasted with a compatible WorldEdit version.

## What it does not capture

- Free-standing entities such as villagers, armor stands, monsters, or custom NPCs. The current schematic export writes an empty `Entities` list.
- Server-created inventory/menu GUIs, their click behavior, commands, permissions, or plugin logic.
- Server state outside the client-loaded chunks. The scanner does not request or force-load chunks; walk through an area to have the client load it, then resume the scan.

A future capture tool should export entities/NPCs to a separate sidecar (type, relative position/rotation, equipment, visible name, and available entity NBT) and capture GUIs independently (window title, slot layout, displayed items/lore/NBT, and reference screenshots). These should be reviewed before re-creating/spawning them. A `.schematic` is only a block-layout snapshot, not a complete server/world replica.

## Controls

1. Install Forge `1.8.9-11.15.1.2318` and Java 8 runtime.
2. Copy the built `blockscanner-1.0.0.jar` into the active profile's `mods/` directory.
3. Join the target world and press **K**.
4. Set Corner 1 and Corner 2, or set one then move and set the other.
5. Optionally enable **Full height** to scan Y=0..255.
6. Press **Start**. Red columns mean the client has not loaded that chunk yet; approach them and press **Resume** when ready.
7. Enter a file name and press **Save**. Files are written into `.minecraft/schematics/`.
8. Test the schematic in a disposable world before using it on a live island.

The scanner limits each horizontal dimension to 1,024 blocks and the total scan to 4,000,000 block positions. Split larger areas into sections. In this 1.8.9 target, vanilla block IDs fit the legacy schematic byte format; do not expect modded block IDs above 255 to survive the export.

## Build

Requires JDK 17 to run Gradle 8.8; the build toolchain resolver obtains the Java 8 compiler toolchain used by the mod. From this project directory:

```bash
gradle --version
gradle --no-daemon clean build
```

Output: `build/libs/blockscanner-1.0.0.jar`.

The repository GitHub Actions workflow builds this project and uploads the JAR as the `BlockScanner-1.0.0` artifact. A successful CI build is not a substitute for an in-game Forge 1.8.9 test.


## Build verification

The `Build Block Scanner` GitHub Actions workflow is configured to run on changes to this tool on the `block-scanner` branch. It uploads the remapped Forge JAR as `BlockScanner-1.0.0` when the Gradle build completes successfully. A completed upload and a successful in-game Forge 1.8.9 test are separate verification steps.
