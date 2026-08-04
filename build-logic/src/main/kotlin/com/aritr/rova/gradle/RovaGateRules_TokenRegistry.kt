package com.aritr.rova.gradle

/**
 * checkTokenRegistryIntegrity — ADR-0039 §8.2 row 3.
 *
 * Scope: the single canonical registry file, matched by relPath suffix
 * `design/RovaTokenRegistry.kt`. Missing file => return message (REQUIRE shape,
 * mirroring checkVaultExporterNoPublicPublish).
 *
 * Comment handling: detection on f.strippedLines (CommentStripper); offenders are
 * REPORTED from the raw line. This gate has NO opt-out marker — ADR-0039 §8.3.3
 * forbids bypassing it.
 *
 * Asserted (structure and presence only, never sufficiency — §8.3.1):
 *   - every `val` in the file is a registry entry carrying exactly one lifecycle
 *     annotation, @Seed / @Mint / @Alias (§3.1.1)
 *   - no duplicate canonical name (§3.1.1)
 *   - @Seed names its frozen-specification source and version (§4.1.2)
 *   - @Mint carries items (a)-(f) of §4.4.1, each non-blank
 *   - @Alias carries kind / target / source, and `expires` when kind is MIGRATION
 *     (§4.2.4, §4.2.7); kind is one of LEGACY / MIGRATION / DEPRECATED (§4.2.5)
 *   - an alias initializer is a bare reference to a declared canonical entry, and
 *     that reference agrees with the recorded target (§4.2.1) and is not itself an
 *     alias (§4.2.3, one hop)
 *   - a canonical initializer is a literal form, never derived or referenced, so a
 *     seeded value cannot be re-expressed (§4.1.2) and the registry cannot become a
 *     second source (§3.1.1)
 *
 * NOT asserted, recorded per §8.1.3 so the limit is never mistaken for coverage:
 *   - §4.2.8 (a migration alias past expiry WHILE it holds consumers) and §4.5.2
 *     (a NEW citation of a deprecated name) both require consuming source, which is
 *     outside this gate's declared scope. Both are vacuous while the registry holds
 *     no alias and no deprecated entry.
 *   - Entry consumption is never asserted in either direction: a frozen
 *     specification may seed an entry that no surface consumes (ADR-0039 §4.1.1
 *     seeds from the union of frozen specifications regardless of implementation).
 */

private val REGISTRY_VAL = Regex("""^\s*val\s+(\w+)\s*(?::\s*[^=]+)?=\s*(.+?)\s*$""")
private val REGISTRY_ANNOTATION = Regex("""^\s*@(Seed|Mint|Alias)\s*\(""")
private val REGISTRY_ANNOTATION_ARG = Regex("""(\w+)\s*=\s*"([^"]*)"""")
private val REGISTRY_BARE_REF = Regex("""^\w+$""")

/**
 * The admissible canonical value forms — one per property class named in
 * ADR-0039 §2.2.1. A value outside this set is derived, and a derived value is a
 * re-expression the registry may not hold (§4.1.2).
 *
 * Over-media colour has three shapes: an opaque packed hex `Color(0x…)`; the exact
 * 0-1 float quad `Color(<f>,<f>,<f>,<f>)` for a colour whose every channel is 0 or
 * 255; and — for a colour with a channel that is neither 0 nor 255 —
 * `Color(<int>,<int>,<int>).copy(alpha = <f>)`, where every operand is an authored
 * literal (accepted colour decision 2026-07-21). The `.copy` receiver must be the
 * literal integer-triple constructor, never an identifier: that keeps
 * `<identifier>.copy(...)` a re-expression the gate still rejects.
 */
private val REGISTRY_LITERAL_FORMS = listOf(
    Regex("""^\(?-?\d+(\.\d+)?\)?\.dp$"""),
    Regex("""^\(?-?\d+(\.\d+)?\)?\.sp$"""),
    Regex("""^-?(\d+)?\.?\d+f$"""),
    Regex("""^\d+$"""),
    Regex("""^Color\(0x[0-9A-Fa-f]{6,8}\)$"""),
    // over-media colour, every channel 0 or 255: exact 0-1 float components
    // (accepted colour decision, clause 1 — the channel's 0-1 equivalent is a literal, transcribed).
    Regex(
        """^Color\(\s*-?(\d+)?\.?\d+f\s*,\s*-?(\d+)?\.?\d+f\s*,""" +
            """\s*-?(\d+)?\.?\d+f\s*,\s*-?(\d+)?\.?\d+f\s*\)$"""
    ),
    // over-media colour, a channel neither 0 nor 255: integer-triple receiver + exact alpha
    // (accepted colour decision 2026-07-21). Construction, not derivation — every operand is an
    // authored literal. The receiver MUST be the literal Color(int,int,int) constructor, so
    // Color.White.copy(...) and <identifier>.copy(...) stay non-literal; exactly one named alpha arg.
    Regex(
        """^Color\(\s*\d{1,3}\s*,\s*\d{1,3}\s*,\s*\d{1,3}\s*\)""" +
            """\.copy\(\s*alpha\s*=\s*-?(\d+)?\.?\d+f\s*\)$"""
    ),
    Regex(
        """^CubicBezierEasing\(\s*-?(\d+)?\.?\d+f\s*,\s*-?(\d+)?\.?\d+f\s*,""" +
            """\s*-?(\d+)?\.?\d+f\s*,\s*-?(\d+)?\.?\d+f\s*\)$"""
    ),
)

private val REGISTRY_ALIAS_KINDS = setOf("LEGACY", "MIGRATION", "DEPRECATED")

/** Items (a)-(f) of ADR-0039 §4.4.1, in clause order. */
private val REGISTRY_MINT_ITEMS =
    listOf("property", "surfaces", "nearestEntry", "rationale", "migration", "gateScope")

/** One parsed `val` declaration: its name, initializer and lifecycle annotation. */
private data class RegistryEntry(
    val idx: Int,
    val name: String,
    val initializer: String,
    val kind: String?,
    val args: Map<String, String>,
)

/**
 * The annotation immediately preceding the `val` at [valIdx], as (kind, argsText).
 * Walks back over blank lines and over the continuation lines of a multi-line
 * annotation; stops at the object header, a closing brace or the previous entry, so
 * one entry can never inherit another's record.
 */
private fun registryAnnotationFor(f: SourceFile, valIdx: Int): Pair<String, String>? {
    var j = valIdx - 1
    val limit = maxOf(0, valIdx - 24)
    while (j >= limit) {
        val line = f.strippedLine(j)
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            j--
            continue
        }
        val match = REGISTRY_ANNOTATION.find(line)
        if (match != null) {
            return match.groupValues[1] to (j until valIdx).joinToString(" ") { f.strippedLine(it) }
        }
        if (trimmed == "}" || trimmed.endsWith("{") || REGISTRY_VAL.containsMatchIn(line)) return null
        j--
    }
    return null
}

internal fun ruleTokenRegistryIntegrity(files: List<SourceFile>): String? {
    val suffix = "design/RovaTokenRegistry.kt"
    val rf = files.firstOrNull { it.relPath.replace('\\', '/').endsWith(suffix) }
        ?: return "checkTokenRegistryIntegrity: RovaTokenRegistry.kt missing"

    val entries = rf.lines.indices.mapNotNull { idx ->
        val match = REGISTRY_VAL.find(rf.strippedLine(idx)) ?: return@mapNotNull null
        val annotation = registryAnnotationFor(rf, idx)
        RegistryEntry(
            idx = idx,
            name = match.groupValues[1],
            initializer = match.groupValues[2],
            kind = annotation?.first,
            args = annotation?.second
                ?.let { text -> REGISTRY_ANNOTATION_ARG.findAll(text).associate { it.groupValues[1] to it.groupValues[2] } }
                .orEmpty(),
        )
    }

    val kindByName = entries.filter { it.kind != null }.associate { it.name to it.kind }
    val offenders = mutableListOf<Pair<Int, String>>()
    val seen = mutableSetOf<String>()

    fun requireArg(e: RegistryEntry, name: String, label: String) {
        if (e.args[name].orEmpty().isBlank()) offenders += e.idx to "$label missing non-blank '$name'"
    }

    for (e in entries) {
        if (!seen.add(e.name)) offenders += e.idx to "duplicate registry name '${e.name}'"

        when (e.kind) {
            "Seed" -> {
                requireArg(e, "spec", "@Seed")
                requireArg(e, "version", "@Seed")
            }

            "Mint" -> REGISTRY_MINT_ITEMS.forEach { requireArg(e, it, "@Mint") }

            "Alias" -> {
                if (e.args["kind"] !in REGISTRY_ALIAS_KINDS) {
                    offenders += e.idx to "@Alias kind must be LEGACY, MIGRATION or DEPRECATED"
                }
                requireArg(e, "target", "@Alias")
                requireArg(e, "source", "@Alias")
                if (e.args["kind"] == "MIGRATION" && e.args["expires"].orEmpty().isBlank()) {
                    offenders += e.idx to "@Alias(kind = MIGRATION) missing non-blank 'expires'"
                }
            }

            else -> offenders += e.idx to "no lifecycle annotation (@Seed / @Mint / @Alias)"
        }

        if (e.kind == "Alias") {
            if (!REGISTRY_BARE_REF.matches(e.initializer)) {
                offenders += e.idx to "alias value must be a bare reference to a canonical entry"
            } else {
                val target = e.args["target"].orEmpty()
                when {
                    target.isNotBlank() && target != e.initializer ->
                        offenders += e.idx to
                            "@Alias target '$target' does not match the referenced entry '${e.initializer}'"

                    e.initializer !in kindByName ->
                        offenders += e.idx to
                            "@Alias target '${e.initializer}' is not a declared registry entry"

                    kindByName[e.initializer] == "Alias" ->
                        offenders += e.idx to
                            "@Alias target '${e.initializer}' is itself an alias (one hop only)"
                }
            }
        } else if (REGISTRY_LITERAL_FORMS.none { it.matches(e.initializer) }) {
            offenders += e.idx to "canonical value is not a literal form"
        }
    }

    if (offenders.isNotEmpty()) {
        val report = offenders
            .sortedBy { it.first }
            .joinToString("\n") { (idx, reason) ->
                "  ${rf.relPath}:${idx + 1}: $reason — ${rf.lines[idx].trim()}"
            }
        return "ADR-0039 §8.2: the canonical token registry is structurally invalid. Every entry " +
            "carries exactly one lifecycle record (@Seed / @Mint / @Alias) with its required fields, " +
            "every alias is a one-hop bare reference to a declared canonical entry, and every " +
            "canonical value is a literal form — a derived or referenced value re-expresses a seeded " +
            "value (§4.1.2) and makes the registry a second source (§3.1.1).\nOffenders:\n$report"
    }
    return null
}
