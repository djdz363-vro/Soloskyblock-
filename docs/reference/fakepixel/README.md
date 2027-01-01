# Fakepixel reference archive

This folder contains the reference media uploaded to `docs/`, reorganized by topic without re-encoding the original files.

## Contents

- `videos/` — the original 19 MP4 recordings, grouped by the screen or gameplay topic shown.
- `screenshots/` — the original 20 JPG screenshots, grouped by topic.
- `frames/videos/` — ten review contact sheets made from eight evenly spaced frames per recording. The sheets are for quick visual navigation; use the original MP4 when a hover state or transition needs closer inspection.
- `frames/screenshots/` — four contact sheets covering all 20 original screenshots.
- `notes/REFERENCE_ANALYSIS.md` — clip-by-clip and screenshot-by-screenshot observations, implementation decisions, and known gaps.

## Review method

All 19 videos (about 8 minutes 12 seconds total) were decoded and sampled at eight evenly spaced points each. All 20 screenshots were also reviewed. The contact sheets preserve the extracted representative frames; they are not a substitute for frame-accurate inspection of the original recordings.

No original video or screenshot was re-encoded or edited during the reorganization. Only their repository paths changed.

## Adding more reference media

Place new MP4s under the most relevant `videos/<topic>/` directory and still images under `screenshots/<topic>/`. Keep the original filename and add a descriptive entry to `notes/REFERENCE_ANALYSIS.md`. Do not put new raw media directly in `docs/`.

## Branch scope

This archive belongs to `wabi-test`. It is reference material, not a declaration that every visible Fakepixel feature is implemented in SoloSkyblock. Source-code changes must continue to be recorded in `docs/FEATURE_INDEX.md`.
