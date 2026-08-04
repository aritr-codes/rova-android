package com.aritr.rova.gradle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenRegistryRulesTest {

    private fun src(relPath: String, body: String) =
        SourceFile(relPath, body.split("\n"), body)

    /** Wraps [body] in the registry file shell at the canonical path. */
    private fun reg(body: String) = listOf(
        src(
            "app/src/main/java/com/aritr/rova/design/RovaTokenRegistry.kt",
            """
            package com.aritr.rova.design

            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.unit.dp

            object RovaTokenRegistry {

            ${body.trimIndent().prependIndent("    ")}
            }
            """.trimIndent(),
        )
    )

    private fun run(files: List<SourceFile>) =
        RovaGateRules.run("checkTokenRegistryIntegrity", files)

    // ─── A8 — the registry must exist ─────────────────────────────────────────

    @Test
    fun tokenRegistryIntegrity_missingFileReturnsMessage() {
        assertEquals(
            "checkTokenRegistryIntegrity: RovaTokenRegistry.kt missing",
            run(emptyList()),
        )
    }

    @Test
    fun tokenRegistryIntegrity_unrelatedFilesOnlyStillReportsMissing() {
        val files = listOf(src("app/src/main/java/com/aritr/rova/ui/theme/RovaTokens.kt", "val x = 1.dp"))
        assertTrue(run(files)!!.startsWith("checkTokenRegistryIntegrity: RovaTokenRegistry.kt missing"))
    }

    // ─── M1a shape — an empty registry is valid ───────────────────────────────

    @Test
    fun tokenRegistryIntegrity_passesOnEmptyRegistry() {
        assertNull(run(reg("")))
    }

    // ─── A2–A5 — a well-formed seed plus legacy alias ─────────────────────────

    @Test
    fun tokenRegistryIntegrity_passesOnSeedAndAlias() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(kind = "LEGACY", target = "trustSheetCornerRadius", source = "warnings-recovery.html")
            val sheetRadius = trustSheetCornerRadius
            """
        )
        assertNull(run(files))
    }

    // ─── A7 — every admissible literal form, no false positives ───────────────

    @Test
    fun tokenRegistryIntegrity_passesOnEveryLiteralForm() {
        val files = reg(
            """
            @Seed(spec = "player-core.html", version = "1.0")
            val a = 16.dp

            @Seed(spec = "player-core.html", version = "1.0")
            val b = 12.5.dp

            @Seed(spec = "player-core.html", version = "1.0")
            val c = (-22).dp

            @Seed(spec = "player-core.html", version = "1.0")
            val d = 10.sp

            @Seed(spec = "player-core.html", version = "1.0")
            val e = 0.94f

            @Seed(spec = "player-core.html", version = "1.0")
            val f = .45f

            @Seed(spec = "player-core.html", version = "1.0")
            val g = 300

            @Seed(spec = "player-core.html", version = "1.0")
            val h = Color(0xFF0B0D14)

            @Seed(spec = "player-core.html", version = "1.0")
            val i = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

            @Seed(spec = "player-core.html", version = "1.0")
            val j: Dp = 18.dp

            @Seed(spec = "library-bento.html", version = "3.3.1")
            val k = Color(1f, 1f, 1f, 0.94f)

            @Seed(spec = "library-bento.html", version = "3.3.1")
            val l = Color(6, 3, 8).copy(alpha = 0.62f)

            @Seed(spec = "library-bento.html", version = "3.3.1")
            val m = Color(6, 3, 8).copy(alpha = .35f)
            """
        )
        assertNull(run(files))
    }

    // ─── Accepted colour decision 2026-07-21 — .copy(alpha) only on a literal receiver ─

    @Test
    fun tokenRegistryIntegrity_failsOnCopyAlphaWithHexReceiver() {
        // The hex-receiver variant (base conversion + inert alpha byte) was NOT adopted.
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val pinned = Color(0xFF060308).copy(alpha = 0.62f)
            """
        )
        assertTrue(run(files)!!.contains("canonical value is not a literal form"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnCopyAlphaOnNamedColor() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val pinned = Color.White.copy(alpha = 0.94f)
            """
        )
        assertTrue(run(files)!!.contains("canonical value is not a literal form"))
    }

    // ─── A1/A6 — every val is an entry and carries one lifecycle annotation ───

    @Test
    fun tokenRegistryIntegrity_failsOnUnannotatedVal() {
        val msg = run(reg("val orphan = 16.dp"))
        assertTrue(msg!!.contains("no lifecycle annotation"))
        assertTrue(msg.contains("RovaTokenRegistry.kt:"))
        assertTrue(msg.contains("val orphan = 16.dp"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnDuplicateName() {
        val files = reg(
            """
            @Seed(spec = "library-bento.html", version = "3.3.1")
            val tileRadius = 14.dp

            @Seed(spec = "player-core.html", version = "1.0")
            val tileRadius = 18.dp
            """
        )
        assertTrue(run(files)!!.contains("duplicate registry name 'tileRadius'"))
    }

    // ─── A5 — a seeded entry names its frozen-specification source ────────────

    @Test
    fun tokenRegistryIntegrity_failsOnSeedWithBlankSpec() {
        val files = reg(
            """
            @Seed(spec = "", version = "1.0")
            val a = 16.dp
            """
        )
        assertTrue(run(files)!!.contains("@Seed missing non-blank 'spec'"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnSeedWithoutVersion() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html")
            val a = 16.dp
            """
        )
        assertTrue(run(files)!!.contains("@Seed missing non-blank 'version'"))
    }

    // ─── A4 — a minted entry carries items (a)–(f) ────────────────────────────

    @Test
    fun tokenRegistryIntegrity_passesOnCompleteMint() {
        val files = reg(
            """
            @Mint(
                property = "radius; playerPanelRadius",
                surfaces = "ui/screens/player",
                nearestEntry = "trustSheetCornerRadius 26.dp — 8dp coarser than the frozen panel",
                rationale = "absence would leave the panel unresolvable; forecloses a 20dp rung",
                migration = "no existing value is rendered redundant",
                gateScope = "n/a — package already in declared scope",
            )
            val playerPanelRadius = 18.dp
            """
        )
        assertNull(run(files))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnMintMissingNearestEntry() {
        val files = reg(
            """
            @Mint(
                property = "radius; playerPanelRadius",
                surfaces = "ui/screens/player",
                rationale = "absence would leave the panel unresolvable",
                migration = "no existing value is rendered redundant",
                gateScope = "n/a",
            )
            val playerPanelRadius = 18.dp
            """
        )
        assertTrue(run(files)!!.contains("@Mint missing non-blank 'nearestEntry'"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnMintWithBlankMigration() {
        val files = reg(
            """
            @Mint(
                property = "radius; playerPanelRadius",
                surfaces = "ui/screens/player",
                nearestEntry = "trustSheetCornerRadius 26.dp — too coarse",
                rationale = "absence would leave the panel unresolvable",
                migration = "",
                gateScope = "n/a",
            )
            val playerPanelRadius = 18.dp
            """
        )
        assertTrue(run(files)!!.contains("@Mint missing non-blank 'migration'"))
    }

    // ─── A3 — alias records its required fields ───────────────────────────────

    @Test
    fun tokenRegistryIntegrity_failsOnAliasMissingTarget() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(kind = "LEGACY", source = "warnings-recovery.html")
            val sheetRadius = trustSheetCornerRadius
            """
        )
        assertTrue(run(files)!!.contains("@Alias missing non-blank 'target'"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnMigrationAliasWithoutExpiry() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(kind = "MIGRATION", target = "trustSheetCornerRadius", source = "ui/warnings")
            val legacySheetRadius = trustSheetCornerRadius
            """
        )
        assertTrue(run(files)!!.contains("@Alias(kind = MIGRATION) missing non-blank 'expires'"))
    }

    @Test
    fun tokenRegistryIntegrity_passesOnMigrationAliasWithExpiry() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(
                kind = "MIGRATION",
                target = "trustSheetCornerRadius",
                source = "ui/warnings",
                expires = "A2 adoption",
            )
            val legacySheetRadius = trustSheetCornerRadius
            """
        )
        assertNull(run(files))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnUnknownAliasKind() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(kind = "TEMPORARY", target = "trustSheetCornerRadius", source = "x")
            val sheetRadius = trustSheetCornerRadius
            """
        )
        assertTrue(run(files)!!.contains("@Alias kind must be LEGACY, MIGRATION or DEPRECATED"))
    }

    // ─── A2 — alias resolves to a declared canonical entry, one hop ───────────

    @Test
    fun tokenRegistryIntegrity_failsOnAliasChain() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(kind = "LEGACY", target = "trustSheetCornerRadius", source = "warnings-recovery.html")
            val sheetRadius = trustSheetCornerRadius

            @Alias(kind = "LEGACY", target = "sheetRadius", source = "warnings-recovery.html")
            val radius = sheetRadius
            """
        )
        assertTrue(run(files)!!.contains("is itself an alias (one hop only)"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnAliasToUndeclaredName() {
        val files = reg(
            """
            @Alias(kind = "LEGACY", target = "nowhere", source = "warnings-recovery.html")
            val sheetRadius = nowhere
            """
        )
        assertTrue(run(files)!!.contains("is not a declared registry entry"))
    }

    @Test
    fun tokenRegistryIntegrity_failsWhenAliasTargetDisagreesWithReference() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Seed(spec = "library-bento.html", version = "3.3.1")
            val libraryTileRadius = 14.dp

            @Alias(kind = "LEGACY", target = "libraryTileRadius", source = "warnings-recovery.html")
            val sheetRadius = trustSheetCornerRadius
            """
        )
        assertTrue(run(files)!!.contains("does not match the referenced entry"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnAliasWithLiteralValue() {
        val files = reg(
            """
            @Seed(spec = "warnings-recovery.html", version = "1.0")
            val trustSheetCornerRadius = 26.dp

            @Alias(kind = "LEGACY", target = "trustSheetCornerRadius", source = "warnings-recovery.html")
            val sheetRadius = 26.dp
            """
        )
        assertTrue(run(files)!!.contains("alias value must be a bare reference to a canonical entry"))
    }

    // ─── A7 — no derived or referenced canonical value ────────────────────────

    @Test
    fun tokenRegistryIntegrity_failsOnComputedValue() {
        val files = reg(
            """
            @Seed(spec = "player-core.html", version = "1.0")
            val doubled = 16.dp * 2
            """
        )
        assertTrue(run(files)!!.contains("canonical value is not a literal form"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnReferencedCanonicalValue() {
        val files = reg(
            """
            @Seed(spec = "player-core.html", version = "1.0")
            val base = 16.dp

            @Seed(spec = "player-core.html", version = "1.0")
            val copied = base
            """
        )
        assertTrue(run(files)!!.contains("canonical value is not a literal form"))
    }

    @Test
    fun tokenRegistryIntegrity_failsOnFunctionCallValue() {
        val files = reg(
            """
            @Seed(spec = "player-core.html", version = "1.0")
            val mixed = lerp(16.dp, 20.dp, 0.5f)
            """
        )
        assertTrue(run(files)!!.contains("canonical value is not a literal form"))
    }

    // ─── House substrate — comments cannot hide a violation, no opt-out ───────

    @Test
    fun tokenRegistryIntegrity_blockCommentDoesNotHideViolation() {
        val files = reg("/* hidden */ val orphan = 16.dp")
        assertTrue(run(files)!!.contains("no lifecycle annotation"))
    }

    @Test
    fun tokenRegistryIntegrity_hasNoOptOutMarker() {
        val files = reg("val orphan = 16.dp // token-registry-opt-out: convenience")
        assertTrue(run(files)!!.contains("no lifecycle annotation"))
    }

    // ─── A11 — the gate never asserts that an entry has a consumer ────────────

    @Test
    fun tokenRegistryIntegrity_passesOnEntryWithNoConsumer() {
        val files = reg(
            """
            @Seed(spec = "player-editing.html", version = "1.0")
            val editingTrackHeight = 44.dp
            """
        )
        assertNull(run(files))
    }

    // ─── Report shape ─────────────────────────────────────────────────────────

    @Test
    fun tokenRegistryIntegrity_reportsEveryOffenderWithLineAndClause() {
        val files = reg(
            """
            val first = 16.dp

            val second = 18.dp
            """
        )
        val msg = run(files)!!
        assertTrue(msg.startsWith("ADR-0039 §8.2"))
        assertTrue(msg.contains("Offenders:\n"))
        assertTrue(msg.contains("val first = 16.dp"))
        assertTrue(msg.contains("val second = 18.dp"))
    }
}
