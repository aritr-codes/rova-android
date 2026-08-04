# ADR-0039 M1b — canonical seed derivation (registry version: initial)

**Status:** reviewed (independent falsification, GO) · seeded into `RovaTokenRegistry.kt`.
**Nature:** a versioned *implementation artifact* (§3.1.4, §7.2.5), not governance. It records the bounded re-derivation required by owner decision **G1**. It creates no second source: the registry is the sole canonical artifact; this file is an auditable record of how the seed was mechanically produced from the frozen union under the accepted criteria.

## Inputs

- **Frozen-specification union** (§4.1.1): `library-bento.html` (v3.3.1), `warnings-recovery.html` (v1.0), the `player-*.html` family (commit `646e2e46`). Untracked design docs (`home-*`, `product-foundation`, `system-d-iconography`) are **not** frozen/committed and are excluded from the union.
- **Accepted inclusion rule (RF2, five criteria):** a declaration seeds iff (1) literal value; (2) property within §2.2.1; (3) not overwritten by the spec's runtime before render; (4) not a per-specimen/per-theme rebinding; (5) not specimen "stage chrome".
- **Accepted method:** *the specification is authoritative about its own content — self-designation governs.* Over-media colour = colours in a section the spec self-designates over-media (`media-relative`, `FAMILY 3 · LOCKED PINNED / OVER-MEDIA`, `FAMILY 1 · OVER-MEDIA INK`). §2.2.2 default-excludes any colour not so designated (locked severity, timeline geometry, themed identity).
- **Accepted representations:** `color-mix(X n%, transparent)` → an ink/scrim **alpha** = n/100; a duration → one integer-millisecond value (`.3s ≡ 300`); over-media colour → `Color(<f>,<f>,<f>,<f>)` (channels 0/255), `Color(<int>,<int>,<int>).copy(alpha = <f>)` (channel ≠ 0/255), or opaque `Color(0x…)`.
- **G1 / G2 / G3** owner decisions (fixed).

## Result — 48 canonical entries, 0 aliases, 0 mints

**Non-colour (32).** Source by **G2** precedence (library > warnings > player):
- Radius: `rSm` 10 · `rMd` 14 · `rTile` 16 · `rLg` 18 · `rSheet` 26 (library); `rPill` 999 (warnings — library does not declare it); `rBar` 2 (player).
- Control height: `target` 48 (warnings); `glyph` 48 (player).
- Spacing: `s1`–`s6` 4/8/12/16/20/24 (warnings); `edgeMargin` 16, `glyphGap` 24 (player); `errCardPad` 22 (player-states).
- Ink/scrim alpha: `fill1` .05 · `fill2` .08 · `press` .12 · `hairline` .06 · `chromeSolid` .94 (library); `pinContainerAlpha` .94, `sevChipFillPct` .20 (warnings).
- Motion duration: `tMicro` 120 · `tSmall` 200 · `tContainer` 300 · `tExit` 220 (library); `spinnerPeriod` 900 (player-states).
- Motion easing: `easeStd` (.2,.8,.2,1) · `easeSpring` (.34,1.56,.64,1) (library).
- Minimum type size: **0** — no `:root` type token exists in any frozen spec.

**Over-media colour (16).** Four value-collisions namespaced by **G3** (family prefix from the G2 source; no bare name for a collided property):

| property | library | warnings/trust | player | entries |
|---|---|---|---|---|
| media-ink | .95 | .94 | .94 (dup) | `libraryMediaInk` .95, `trustMediaInk` .94 |
| media-ink-dim | .68 | .48 | .48 (dup) | `libraryMediaInkDim` .68, `trustMediaInkDim` .48 |
| media-edge | .10 | .08 | — | `libraryMediaEdge` .10, `trustMediaEdge` .08 |
| media-edge-top | .08 | .12 | .12 (dup) | `libraryMediaEdgeTop` .08, `trustMediaEdgeTop` .12 |

Non-collision (bare, G2 source): `mediaInkBody` .55 (trust) · `pinSurface` #0B0D14 (trust) · `mediaScrim` `Color(6,3,8).copy(.62)` (library) · `mediaDim` `Color(6,3,8).copy(.35)` (library) · `mediaSeam` #060308 (library) · `scrim` `Color(0,0,0,.5)` (library) · `glyphFill` .10 (player) · `glyphFillPress` .16 (player).

## Documented exclusions (self-designation + §2.2.2 default)

- **Locked severity** (`sev-hard/soft/escalating/advisory`, `sev-cta-ink`): warnings `FAMILY 2 · LOCKED SEVERITY` — locked but not over-media-designated. Excluded.
- **Timeline geometry** (`bar-track/fill/fill-scrub/tick`) and **scrim gradients** (`scrim-top/bottom`): player `FAMILY 2 · SCRIM + GEOMETRY` — geometry is not over-media-designated; gradients also fail the literal criterion. Excluded.
- **Themed identity** (`bg*`, `surface*`, `accent*`, `tHigh`, `glass`, `edge`, `media-progress`, …) and **specimen `stage-*` chrome**: excluded (criteria 4, 5).
- **Behavioural timings** (`auto-hide`, `poster-ceiling`, `loading-grace`, `resume-cue-dwell`, `seek-delta`, `dbl-tap-window`): outside §2.2.1 per the accepted B-4 boundary — "motion duration" is the period of an actual animation (`spinnerPeriod`), never a timeout. Excluded.
- **`color-mix` colour-over-colour** (`accent-text`, `danger-text`): not a colour-over-transparent alpha; excluded (colour-decision clause 3).

## Verification

Independent falsification review (fresh context): **GO**, zero Required Fixes — every value byte-exact to its spec line, every G2 source and G3 collision confirmed. Gate `checkTokenRegistryIntegrity` GREEN on the seeded file; `:app:compileDebugKotlin` GREEN. Gate count unchanged (49).
