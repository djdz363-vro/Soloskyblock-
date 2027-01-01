# Block Scanner 0.1.1 — Minecraft 1.8.9 Forge

A client-side Forge mod for capturing a four-corner polygonal area and exporting it as WorldEdit-compatible MCEdit schematic tiles. It is separate from the SoloSkyblock server plugin.

## What it captures

- Block IDs and metadata inside the selected four-corner area.
- Tile-entity NBT (for example, chest contents and sign text).
- Large areas as multiple 128 × 128 horizontal schematic tiles.
- A top-down map, individual layer view, block-count list, and block inspection when clicking the preview.
- Chunk scan progress, missing-chunk markers, and a nearest-missing-chunk hint.

## What it does not capture

- Free-standing entities such as villagers, armor stands, monsters, or custom NPCs. The export writes an empty \`Entities\` list.
- Server-created inventory/menu GUIs, their click behavior, commands, permissions, or plugin logic.
- Chunks that have not already been loaded by the client. The scanner does not force-load chunks or send scan data to the server.

A schematic is only a block-layout snapshot, not a complete world/server replica. NPC/entity and custom GUI capture would need separate formats and capture workflows.

## Controls

1. Install Forge \`1.8.9-11.15.1.2318\` and use a Java 8 runtime.
2. Copy \`blockscanner-0.1.1.jar\` into the active profile's \`mods/\` directory.
3. Join the target world and press **K**.
4. Walk to each of the four corners of the area and click **Add corner (here)**. Corners may be added in any order; use **Undo corner** to remove the latest one.
5. Optionally enable **Full height** to scan Y=0..255. Otherwise the player Y positions at the four corners define the vertical range.
6. Press **Start**. Red sections indicate chunks the client has not loaded. Walk toward them; the scanner checks again automatically.
7. Switch between **Top**, **Layer**, and **Blocks** views. In map views, click a position to inspect its block.
8. Enter a name and press **Save**.

The scanner uses sparse section storage and pauses if its estimated scan data exceeds one quarter of the JVM maximum heap. Save the current scan, then clear it before starting another large scan.

## Schematic output

Files are saved under \`.minecraft/schematics/<name>/\`. Each non-empty 128 × 128 horizontal tile is written as \`x<offset>_z<offset>.schematic\`, with WorldEdit offset tags so the tiles can be placed together. Empty tiles are omitted. Test all tiles in a disposable world before pasting into a live island.

The legacy schematic block byte array preserves vanilla 1.8.9 block IDs, but it cannot reliably represent modded block IDs above 255.

## Build

Requires JDK 17 to run Gradle 8.8; the Loom toolchain resolver obtains the Java 8 compiler toolchain used by the mod. From this project directory:

\`\`\`bash
gradle --no-daemon clean build
\`\`\`

Output: \`build/libs/blockscanner-0.1.1.jar\`.

The repository GitHub Actions workflow builds the remapped Forge JAR and uploads it as the \`BlockScanner-0.1.1\` artifact. A successful CI build is not a substitute for an in-game Forge 1.8.9 test.
