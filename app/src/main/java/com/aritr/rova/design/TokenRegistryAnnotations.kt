package com.aritr.rova.design

/**
 * The lifecycle vocabulary of the canonical token registry (ADR-0039 §4.1.3).
 * Every entry in [RovaTokenRegistry] carries exactly one of these, and
 * `checkTokenRegistryIntegrity` asserts that its required fields are present.
 *
 * Presence, never sufficiency: whether a mint's justification is *adequate* is a
 * judgement discharged by the independent reviewer of §4.4.4, not by a gate
 * (§8.3.1).
 *
 * Retention is SOURCE — these records exist for the gate and the reader, and
 * carry no runtime or APK cost.
 */

/**
 * A seeded canonical entry: a value taken unchanged from a frozen specification
 * (§4.1.1). Seeding is not minting — the frozen specification that already carries
 * the value is its justification, so no mint record is required (§4.1.2).
 *
 * @param spec the frozen specification the value is taken from
 * @param version that specification's version at the time of seeding
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class Seed(
    val spec: String,
    val version: String,
)

/**
 * A minted canonical entry: a value admitted because migration to an existing
 * entry was not available (§4.3.2). The parameters are items (a)-(f) of §4.4.1,
 * in clause order.
 *
 * @param property the property from §2.2.1 and the proposed canonical name
 * @param surfaces the consuming surface or surfaces, named
 * @param nearestEntry every existing candidate considered, and why each fails
 * @param rationale why the value is required, what its absence costs, what it forecloses
 * @param migration the statement required by §4.4.5
 * @param gateScope the statement required by §5.3.1, or why none is required
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class Mint(
    val property: String,
    val surfaces: String,
    val nearestEntry: String,
    val rationale: String,
    val migration: String,
    val gateScope: String,
)

/**
 * An alias: a name, never a value (§4.2.1). It resolves directly to one canonical
 * entry and carries that entry's value unchanged — which, expressed in Kotlin as a
 * bare reference, is true by construction rather than by assertion.
 *
 * @param kind LEGACY, MIGRATION or DEPRECATED (§4.2.5)
 * @param target the canonical entry this name resolves to; never another alias (§4.2.3)
 * @param source the specification or package the name is imported from
 * @param expires the expiry condition — mandatory for MIGRATION, which is never
 *   permanent (§4.2.7); left empty for the other two kinds
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class Alias(
    val kind: String,
    val target: String,
    val source: String,
    val expires: String = "",
)
