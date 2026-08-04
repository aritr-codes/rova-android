package com.aritr.rova.gradle

/**
 * The single home for all 49 gate rules. The first 48 were LIFTED VERBATIM from
 * the former app/build.gradle.kts doLast bodies and return the exact message the
 * old gate threw; checkTokenRegistryIntegrity is originated here (ADR-0039 §8.2)
 * and has no inline predecessor. A rule returns its message, or null to pass.
 * Split into family files (RovaGateRules_*.kt) as it grows; this object only
 * assembles the immutable registry.
 */
object RovaGateRules {

    /** id -> pure rule. Assembled from family maps; immutable, no mutable state. */
    val registry: Map<String, (List<SourceFile>) -> String?> = buildMap {
        put("checkSchedulerNoGetService", ::ruleSchedulerNoGetService)
        put("checkStopNoGetService", ::ruleStopNoGetService)
        put("checkScheduleReceiverNoFgsStart", ::ruleScheduleReceiverNoFgsStart)
        put("checkRecoveryNoDeletion", ::ruleRecoveryNoDeletion)
        put("checkRecoverySegmentRegex", ::ruleRecoverySegmentRegex)
        put("checkScanTriggerSingleSite", ::ruleScanTriggerSingleSite)
        put("checkRecoveryReceiverCounter", ::ruleRecoveryReceiverCounter)
        put("checkAtomicTerminalWriteForbiddenPair", ::ruleAtomicTerminalWriteForbiddenPair)
        put("checkExternalRootShared", ::ruleExternalRootShared)
        put("checkAudioModeFgsTypeMatch", ::ruleAudioModeFgsTypeMatch)
        put("checkFGSStartGuarded", ::ruleFGSStartGuarded)
        put("checkUserStoppedBeforeMerge", ::ruleUserStoppedBeforeMerge)
        put("checkExportTierReadTolerant", ::ruleExportTierReadTolerant)
        put("checkScanFileBoundedWait", ::ruleScanFileBoundedWait)
        put("checkPendingFdModeIsRW", ::rulePendingFdModeIsRW)
        put("checkExportNoCopyToPublicMovies", ::ruleExportNoCopyToPublicMovies)
        put("checkExportCleanupPredicate", ::ruleExportCleanupPredicate)
        put("checkExportIsPendingGuarded", ::ruleExportIsPendingGuarded)
        put("checkExportSetIncludePendingGuarded", ::ruleExportSetIncludePendingGuarded)
        put("checkExportQueryArgMatchPendingGuarded", ::ruleExportQueryArgMatchPendingGuarded)
        put("checkExportPendingVisibilityOnQuery", ::ruleExportPendingVisibilityOnQuery)
        put("checkExportPipelineSingleEntry", ::ruleExportPipelineSingleEntry)
        put("checkSafTargetCommittedBeforeStream", ::ruleSafTargetCommittedBeforeStream)
        put("checkCompletedWriteOnlyFromPerformMerge", ::ruleCompletedWriteOnlyFromPerformMerge)
        put("checkWakeLockBoundedAcquire", ::ruleWakeLockBoundedAcquire)
        put("checkWakeLockHeldRefresh", ::ruleWakeLockHeldRefresh)
        put("checkWakeLockZeroGapRefresh", ::ruleWakeLockZeroGapRefresh)
        put("checkNoHardcodedUiStrings", ::ruleNoHardcodedUiStrings)
        put("checkLocaleConfigNoPseudolocale", ::ruleLocaleConfigNoPseudolocale)
        put("checkUserCopyVocabulary", ::ruleUserCopyVocabulary)
        put("checkA11yAnimationGated", ::ruleA11yAnimationGated)
        put("checkA11yClickableHasRole", ::ruleA11yClickableHasRole)
        put("checkA11yTargetSizeToken", ::ruleA11yTargetSizeToken)
        put("checkPresetNoOrientation", ::rulePresetNoOrientation)
        put("checkNoLegacyModeStrings", ::ruleNoLegacyModeStrings)
        put("checkSetTargetRotationBoundaryOnly", ::ruleSetTargetRotationBoundaryOnly)
        put("checkFrontBackCapabilityGated", ::ruleFrontBackCapabilityGated)
        put("checkAeFpsRangeCapabilityGated", ::ruleAeFpsRangeCapabilityGated)
        put("checkVaultExporterNoPublicPublish", ::ruleVaultExporterNoPublicPublish)
        put("checkRecordSurfaceNoBlur", ::ruleRecordSurfaceNoBlur)
        put("checkGlassSurfaceRoleUsage", ::ruleGlassSurfaceRoleUsage)
        put("checkRecordChromeLockSingleSite", ::ruleRecordChromeLockSingleSite)
        put("checkLibraryNoManifestWrite", ::ruleLibraryNoManifestWrite)
        put("checkSemanticIconNoRawAlpha", ::ruleSemanticIconNoRawAlpha)
        put("checkStatusColorLocked", ::ruleStatusColorLocked)
        put("checkRovaGlyphHome", ::ruleRovaGlyphHome)
        put("checkSingleColorSchemeSource", ::ruleSingleColorSchemeSource)
        put("checkDecimationEncoderOnly", ::ruleDecimationEncoderOnly)
        put("checkTokenRegistryIntegrity", ::ruleTokenRegistryIntegrity)
    }

    fun run(id: String, files: List<SourceFile>): String? {
        val rule = registry[id]
            ?: throw IllegalArgumentException("Unknown gate id: $id")
        return rule(files)
    }
}
