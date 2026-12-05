# Coffee-enamel character creation

**Concept art and component studies.** Created during the 2026-10-26 design
iteration and preserved here at the creator's requested path. These files extend
the [UI art direction](../../../design/ui-art-direction.md).

## Images

| File | Native size | Purpose |
| --- | --- | --- |
| [Populated concept](character-creation-concept.png) | 1672 × 941, RGB | Selected composition, example content, character preview and artwork placement. |
| [Component sheet](character-creation-components.png) | 1536 × 1024, RGBA | Seventeen blank hardware studies: five surrounds, vent, selector housing and insert, counter housing, two checkbox surfaces, two brass hinges, two enamel headers and two category-button states. |
| [Thin inner rim](character-creation-inner-rim.png) | 1671 × 941, RGBA | Separate table-like mounting frame with eighteen openings for the header, footer and content sections. |
| [Empty assembly](character-creation-empty-assembly.png) | 1672 × 941, RGB | Latest generated visual assembly with straight panel edges and blank content areas. |

The component sheet and inner rim contain transparent pixels and transparent
frame openings. PNG bytes are preserved from the original generated images.
The populated concept predates the final removal of panel dents; the component
sheet and empty assembly carry the later straight-edge direction.

## Creator-selected direction

- Design around a centered **1920 × 1080** reference composition, following the
  existing uniform-scaling rules. The native image dimensions above remain
  unchanged; these are not 1920 × 1080 production exports.
- Keep distinct full-width header and footer areas inside `03-metal-rim`.
  Put the name field and sex switch in the header.
- On the left, place two rows of four buttons above the character and middle
  content panels. The first row switches Stats, Perks, Skills and Ancestry in
  the middle panel; the second row remains blank for later use.
- Creator spacing correction, 2026-12-05: use equal horizontal and vertical gaps
  between these buttons and the same inset from their surrounding frame. Runtime
  uses one 8-pixel gap in concept coordinates and trims unequal transparent sprite
  margins so the dark and enamel buttons have matching visible spacing.
- Give the persistent character preview and middle content panel separate
  blank enamel header plates. Perks use checkboxes without a Select perk button;
  the Appearance button and the old stat summary above the preview are removed.
- On the right, place points above a vent, with an artwork opening beside them.
  Anchor the description window below this module, using approximately half
  the right content area's height. Omit the Description label.
- Use straight panel rails without dents, notches or raised top ornaments.
  Match the upper-right panel's dark steel and brass finish, retaining separate
  brass side hinges and dark/enamel category-button states.
- Keep labels live: **Manrope**, amber `#D5A451` on dark surfaces and espresso
  `#21160B` on enamel. Generated lettering is only a visual approximation.

## Latest runtime use — 2026-12-05

The creator supplied a corrected 1672 × 941 runtime inner rim and requested another
fit against the empty assembly. The new image is scaled as one continuous surface
to the 1920 × 1080 menu canvas. The old source-grid remapping is removed; it shifted
the corrected dividers out from under the controls. This does not alter the historic
1671 × 941 concept PNG in this directory.

Current implementation enlarges the header and category plates, aligns the vent
and illustration inside their openings, and fills the footer slots with 58-pixel-high
rounded buttons. The new runtime button asset is a byte-identical import of the
existing extracted footer-left button, including its end hardware. The supplied
transparent left/right hinges replace the previous opaque crop. See
[runtime asset notes](../../../../assets/ui/Menus/README.md).

These changes retain the menu-only mockup, live Manrope labels, shared protagonist,
and uniform display scaling. They establish no character rules or campaign content.

Runtime captures from this correction:
[populated screen](character-creation-runtime.png) and
[blank hardware layers](character-creation-runtime-hardware.png).
These are implementation evidence, not new creative references.
Verified with `./gradlew test lwjgl3:characterCreationSmoke lwjgl3:menuPreviewSmoke`;
the creation smoke covers navigation, live name text, placeholder actions, shared
model ownership and captures at 1920 × 1080, 1280 × 720 and 2560 × 1080.

## Earlier runtime direction — 2026-11-24

The creator explicitly requested the inner-rim artwork itself after rejecting
procedural approximations. A byte-identical runtime copy was loaded through
AssetManager, using texture regions to map its openings to the live menu.
This superseded the bitmap exclusion described in the historical notes below;
the December correction above supersedes that particular copy and mapping.

## Scope and validation

Names, statistics, point values, perks, ancestry, effects and the inset painting
in the populated image are illustrative. They do not establish game rules or
a gameplay-map reference. The blank component studies omit that content.

The assembly is a generated visual fit study, not a deterministic composition
of extracted sprites or an in-game screenshot. The sheets are not registered
pixel-for-pixel with one another. Sprite bounds, common-scale normalization,
alpha-edge cleanup, padding and atlas metadata still need production work.

For the original import, all four PNGs were decoded successfully and their copied bytes
checked against their sources. That import did not change runtime files or loaders. The subsequent
[creation mockup](../../character-creation.md) initially used copies of the blank component sheet and inner rim. The creator
then made the **empty assembly** the primary reference, requested rivet removal,
and rejected defects in the inner rim. Runtime now uses cleaned components and
individually layered surrounds instead of that full-screen grid, with live text
and the existing protagonist. Original reference PNGs here remain unchanged.
Runtime assets belong in the flat [runtime UI folder](../../../../assets/ui/Menus/README.md).

![Selected character-creation composition](character-creation-concept.png)

![Latest empty assembly with straight panel edges](character-creation-empty-assembly.png)

![Blank component sheet](character-creation-components.png)

![Separate thin inner mounting rim](character-creation-inner-rim.png)
