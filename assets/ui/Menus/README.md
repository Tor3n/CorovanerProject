# Menu UI assets

**Current implementation.** Runtime UI artwork, fonts, cursors, atlas files and editable
art sources live directly in this folder. There are no nested UI asset folders.
Paths used by the game are relative to `assets/` and begin with `ui/Menus/`.

| Files | Purpose |
| --- | --- |
| `01-caravan-painting.png`, `02-hinged-panel.png`, `03-metal-rim.png` | Independent 1920 × 1080 main-menu layers, drawn in this order. |
| `character-creation-components.png` | Rivet-free edit of the supplied blank hardware sheet; reusable regions and thin panel surrounds. |
| `character-creation-inner-rim.png`, `character-creation-steel.png` | Creator-supplied corrected mounting frame and quiet charcoal backing; the perimeter uses `03-metal-rim.png`. |
| `character-creation-footer-button.png` | 239 × 58 rounded enamel button, copied unchanged from the empty assembly's extracted footer-left button. Runtime stretches only its center horizontally. |
| `03-hinge-left-bottom.png`, `05-hinge-right-middle.png` | Creator-supplied transparent hinge cutouts, fitted proportionally on the left and right rails. |
| `button-enamel.png` | Text-free terminal button; labels remain live Scene2D text. |
| `corovaner-ui.atlas`, `corovaner-ui.png` | Shared runtime atlas containing 33 controls, hardware parts and icons. |
| `Manrope-Regular.ttf`, `Manrope-SemiBold.ttf`, `Manrope-OFL.txt` | Current font sources and license. |
| `Splash.png`, `arrowCursor3.png` | Startup artwork and active cursor. |
| `MainModal.png`, `arrowCursor.png`, `frontier-*.ttf` | Retained earlier artwork/fonts; not queued by the current menu. |
| `manifest.json`, `layout.json` | Component metadata and terminal placement reference; file paths are relative to this folder. |
| Individual component PNGs, `.9.png` files and SVG icons | Editable inputs and standalone exports for the shared atlas. |
| `*-native.png`, `hardware.png`, `surfaces.png`, `generation-prompts.json`, `prompts.json` | Preserved generation sources and provenance. |
| `lamp-hover.png` | Earlier standalone lamp export; the runtime uses the atlas's matching lamp-on/lamp-off pair. |

`SplashScreenAssetLoader` calls `MenuAssets.queue()` for the UI and
`CharacterPreviewAssets.queue()` for the retained preview map/model and their
dependencies. No campaign catalog is loaded. `MenuAssets.ROOT` defines the shared
folder, and `MenuAssets.font(id)` identifies a generated font size in AssetManager;
those IDs are not additional TTF files. `MenuTheme` builds styles from loaded assets.
The central AssetManager owns shared textures and fonts. `CreationAssets` exposes
reusable regions and nine-patches from the creation sheet; `MenuTheme` provides
Manrope sizes for its labels, headings and counters. Compact inset surfaces and
vector compass/shield/speech glyphs supplement the supplied kit.

The menu remains centered on its reference canvas with uniform scaling and painted
margins. Labels use Manrope, amber on dark surfaces and espresso on enamel. Lamps
stay visible at rest and switch on for hover/focus. This folder organization changes
no creative requirements or gameplay decisions.

See [runtime behavior and checks](../../../docs/menus/README.md#terminal-main-menu),
[font provenance](../../../docs/menus/manrope.md),
[component kit notes](../../../docs/menus/ui-kit/README.txt), and
[optional integration example](../../../docs/menus/ui-kit/INTEGRATION.txt).
The Java example lives with the kit documentation. Screen concepts, component
sheets and the offline preview live in [UI design concepts](../../../docs/menus/concepts/README.md).

**Current creation assembly, 2026-12-05:** the creator replaced
`character-creation-inner-rim.png` with the corrected 1672 × 941 artwork. Runtime
scales the complete image to the 1920 × 1080 canvas; the old grid remapping was
specific to the superseded image and is removed. The new rim's pixels are unchanged.
Background, frame, controls, content and perimeter remain separate preview layers.

The header plates, category rows, illustration and footer controls are fitted to
the [empty assembly](../../../docs/menus/concepts/Char_cheation_screen/character-creation-empty-assembly.png).
Footer buttons now fill the 58-pixel-high slots in concept coordinates, using the
existing [extracted artwork](../../../docs/menus/concepts/coffe-enamel/extracted-parts/footer-left-button.png)
with its original rounded ends and hardware. This import uses existing PNG bytes,
not newly generated art. Labels and the idle lamp remain separate runtime elements.
The illustration is cropped proportionally inside its opening. The two transparent
hinge assets replace the old opaque `character-creation-hinge.png` at runtime.
