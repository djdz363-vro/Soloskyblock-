# Scan Review Uploads

This folder is for schematic exports produced by the Block Scanner mod. It is review/test data only and is not included in the mod JAR.

## What to upload

Upload the complete output folder for each scan, keeping the hub and island separate:

- `hub/` — every `.schematic` tile exported from the full hub scan.
- `island/` — every `.schematic` tile exported from the island scan.

The scanner 0.1.1 export splits large scans into horizontal 128 × 128 tiles. Tile filenames such as `x0_z0.schematic` and `x128_z0.schematic` are significant: keep the original names and include every tile from that scan. Do not rename, flatten, or select only the tiles that look important.

The tiles include WorldEdit offset tags. I will use those offsets to reconstruct the scan as one combined 3D preview and check for gaps, overlaps, malformed tile files, block-data issues, and tile-entity consistency.

## Include scan-completion information

Along with the schematic tiles, include (or send in chat) the final status shown by the scanner when you pressed Save. In particular, report any `chunks MISSING` count. A schematic can be readable and still be incomplete if some client chunks were not loaded during scanning.

A screenshot of the scanner's top-down view is also useful when it shows red/missing areas, but it is optional.

## Review scope

The review will distinguish between:

1. **File integrity** — whether each schematic parses and its dimensions/block arrays are consistent.
2. **Scan completeness** — whether the exported tiles cover the intended selection and whether the scan reported missing chunks.
3. **Visual importance** — whether omitted areas appear to be essential hub/island geometry or can reasonably be ignored for the current reconstruction.

A schematic is a block-layout snapshot. It does not contain free-standing entities/NPCs or server-created menu GUIs.

## Keep uploads organized

Use the `hub/` and `island/` subfolders (create them when uploading). Keep all tiles from one export together under the same scan folder. If you have to split the upload into batches, preserve the folder name and original tile filenames so the batches can be put back together safely.
