package com.aritr.rova.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The canonical design token registry — the sole source for every property named
 * in ADR-0039 §2.2.1 (radius, control height, spacing, ink alpha, scrim alpha,
 * motion duration, motion easing, minimum type size, over-media colour), across
 * every repository surface (§2.3.1).
 *
 * **One form.** This file is the canonical artifact (§3.1.2). No second form
 * exists, so nothing is generated from it and nothing is hand-maintained beside
 * it — a hand-maintained second form would be a second source, which §3.1.1
 * forbids (§3.1.3).
 *
 * **Entry grammar**, enforced by `checkTokenRegistryIntegrity`:
 * - every entry carries exactly one lifecycle record — [Seed], [Mint] or [Alias]
 * - a canonical value is a literal form (`16.dp`, `10.sp`, `0.94f`, a duration in
 *   milliseconds, `Color(0x…)`, `Color(<f>,<f>,<f>,<f>)`,
 *   `Color(<int>,<int>,<int>).copy(alpha = <f>)`, `CubicBezierEasing(…)`). It is
 *   never computed and never references another entry: a derived value
 *   re-expresses a seeded value, which §4.1.2 forbids
 * - an alias is a bare reference to a canonical entry, so it carries that entry's
 *   value unchanged (§4.2.1) and resolves in one hop (§4.2.3) by construction
 *
 * **Placement.** This registry lives outside every surface package deliberately.
 * It is, by definition, composed entirely of literals for the properties §2.2.1
 * names; were it to sit inside a package that later enters the declared scope of
 * Appendix B, the literal gate of §8.2 would have to carve it out by allowlist.
 *
 * **Seeded at M1b (this registry version).** The entries below are the bounded
 * re-derivation of the frozen-specification union — library-bento.html (v3.3.1),
 * warnings-recovery.html (v1.0) and the player-*.html family (646e2e46) — under
 * the accepted inclusion/exclusion criteria (§4.1.1), independently reviewed and
 * owner-approved as a versioned implementation artifact. No entry re-expresses a
 * value; every value is transcribed unchanged from its named frozen spec.
 *
 * The seed is governed by three owner decisions:
 * - **G1** — the entry set is a mechanical replay of the accepted criteria, not a
 *   new classification. Over-media colour follows each spec's own designation
 *   (library "media-relative", warnings "FAMILY 3 · LOCKED PINNED / OVER-MEDIA",
 *   player "FAMILY 1 · OVER-MEDIA INK"); §2.2.2 default-excludes any colour a spec
 *   does not designate over-media (locked severity, timeline geometry, themed
 *   identity). "Motion duration" is the period of an actual animation
 *   (`spinnerPeriod`), never a behavioural timeout (auto-hide, loading-grace, …),
 *   per the accepted §2.2.2 boundary.
 * - **G2** — when a name and value are declared identically by more than one spec,
 *   the `@Seed` source is the highest in the fixed precedence
 *   library-bento > warnings-recovery > player; the others contribute no entry.
 * - **G3** — a colour value-collision seeds one entry per value, and every member
 *   carries its G2-source family prefix (`library…` / `trust…`); a collided
 *   property has no bare name.
 *
 * Entries are added under §4 (seeding, minting) and retired under §4.5. No
 * specification, surface package or implementation owns a token; they are
 * consumers only (§3.2.2).
 */
object RovaTokenRegistry {

    // ── library-bento.html (v3.3.1) ────────────────────────────────────────────

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val rSm = 10.dp

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val rMd = 14.dp

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val rTile = 16.dp

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val rLg = 18.dp

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val rSheet = 26.dp

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val fill1 = 0.05f

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val fill2 = 0.08f

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val press = 0.12f

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val hairline = 0.06f

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val chromeSolid = 0.94f

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val tMicro = 120

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val tSmall = 200

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val tContainer = 300

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val tExit = 220

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val easeStd = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val easeSpring = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val libraryMediaInk = Color(1f, 1f, 1f, 0.95f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val libraryMediaInkDim = Color(1f, 1f, 1f, 0.68f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val libraryMediaEdge = Color(1f, 1f, 1f, 0.10f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val libraryMediaEdgeTop = Color(1f, 1f, 1f, 0.08f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val mediaScrim = Color(6, 3, 8).copy(alpha = 0.62f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val mediaDim = Color(6, 3, 8).copy(alpha = 0.35f)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val mediaSeam = Color(0xFF060308)

    @Seed(spec = "library-bento.html", version = "3.3.1")
    val scrim = Color(0f, 0f, 0f, 0.5f)

    // ── warnings-recovery.html (v1.0) ──────────────────────────────────────────

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val rPill = 999.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val target = 48.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val s1 = 4.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val s2 = 8.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val s3 = 12.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val s4 = 16.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val s5 = 20.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val s6 = 24.dp

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val pinContainerAlpha = 0.94f

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val sevChipFillPct = 0.20f

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val trustMediaInk = Color(1f, 1f, 1f, 0.94f)

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val trustMediaInkDim = Color(1f, 1f, 1f, 0.48f)

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val trustMediaEdge = Color(1f, 1f, 1f, 0.08f)

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val trustMediaEdgeTop = Color(1f, 1f, 1f, 0.12f)

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val mediaInkBody = Color(1f, 1f, 1f, 0.55f)

    @Seed(spec = "warnings-recovery.html", version = "1.0")
    val pinSurface = Color(0xFF0B0D14)

    // ── player-core.html (646e2e46) ────────────────────────────────────────────

    @Seed(spec = "player-core.html", version = "646e2e46")
    val rBar = 2.dp

    @Seed(spec = "player-core.html", version = "646e2e46")
    val glyph = 48.dp

    @Seed(spec = "player-core.html", version = "646e2e46")
    val edgeMargin = 16.dp

    @Seed(spec = "player-core.html", version = "646e2e46")
    val glyphGap = 24.dp

    @Seed(spec = "player-core.html", version = "646e2e46")
    val glyphFill = Color(1f, 1f, 1f, 0.10f)

    @Seed(spec = "player-core.html", version = "646e2e46")
    val glyphFillPress = Color(1f, 1f, 1f, 0.16f)

    // ── player-states.html (646e2e46) ──────────────────────────────────────────

    @Seed(spec = "player-states.html", version = "646e2e46")
    val errCardPad = 22.dp

    @Seed(spec = "player-states.html", version = "646e2e46")
    val spinnerPeriod = 900
}
