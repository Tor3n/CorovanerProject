# Character preview map

**Current implementation, 2026-11-22.** Only `mountinPass.world.json` and its Tiled
dependencies remain. This is an engineering fixture for `previewCharacter`, not
an approved visual target for the future game map.

`CharacterPreviewAssets.queue()` loads this world and the protagonist GLB during
normal startup as well as preview startup. AssetManager resolves the chain:

```text
mountinPass.world.json → mountinPass.tmx → six TSX files → six PNG textures
```

The tilesets are `background`, `mountin`, `items1`, `items2`, `trees1`, and `trees2`;
their PNGs remain directly under `assets/`. Preserve filename case and update
Tiled references if these files move.

Run `./gradlew lwjgl3:previewCharacter` from the repository root. The preview
uses `models/protagonist/protagonist.glb` and does not require a campaign catalog.
Other maps and the campaign catalog have been removed; journey actions are disabled.
