package com.example.service

enum class AuthorityTier(val tierNumber: Int, val symbol: String, val domain: String) {
    OMEGA(1, "Ω", "Moral Standard"),
    DELTA(2, "Δ", "Press/Media"),
    DIAMOND(3, "◈", "Government/Institutional")
}

enum class PipelineStage {
    FLUID,
    STRING_STATIC,
    STATIC_MIND1,
    DEEP_FLUID,
    DEEP_MIND2,
    DEFENSE,
    ANALYTICAL_SIGN
}

enum class TripartiteGateAction {
    ALLOW_SIGN,
    REROUTE_TO_FLUID,
    FORCE_DENY
}

data class TripartiteGateInput(
    val moralStandardValid: Boolean,
    val semanticIntegrityValid: Boolean,
    val institutionalAuditValid: Boolean,
    val emotionsBlockstateInvalid: Boolean = false,
    val inputBPresent: Boolean = true,
    val loopCycleCount: Int = 0,
    val humanCheckApproved: Boolean = true,
    val staticVetoActive: Boolean = false
)

data class TripartiteGateResult(
    val action: TripartiteGateAction,
    val nextStage: PipelineStage,
    val nextLoopCycleCount: Int,
    val blockingTier: AuthorityTier?,
    val reason: String
)

enum class IntercyclePhase(val step: Int, val label: String) {
    THESIS(1, "THESIS: Ω > Δ > ◈"),
    ELENCHUS(2, "ELENCHUS: Q1(Ω) → Q2(Δ) → Q3(◈)"),
    ANTITHESIS(3, "ANTITHESIS: Tier Comparison"),
    SYNTHESIS(4, "SYNTHESIS: 4th Human Check, Static Veto & Re-entry")
}

data class IntercycleProbeOutcome(
    val tier: AuthorityTier,
    val questionId: String,
    val passed: Boolean,
    val detail: String
)

data class DeepIntercycleResult(
    val phasesCompleted: List<IntercyclePhase>,
    val elenchusProbes: List<IntercycleProbeOutcome>,
    val contradictionFound: Boolean,
    val prevailingTier: AuthorityTier,
    val retainedAnnotatedRecord: Boolean,
    val gateResult: TripartiteGateResult,
    val auditLogEntry: String
)

object TripartiteAuthorityGate {
    const val MAX_LOOP_CYCLES = 2

    fun runFourPhaseIntercycle(
        input: TripartiteGateInput,
        omegaCounterClaim: String? = null,
        deltaCounterClaim: String? = null,
        diamondCounterClaim: String? = null
    ): DeepIntercycleResult {
        val q1Passed = input.moralStandardValid && !input.emotionsBlockstateInvalid && input.inputBPresent
        val q2Passed = input.semanticIntegrityValid
        val q3Passed = input.institutionalAuditValid

        val probes = listOf(
            IntercycleProbeOutcome(
                tier = AuthorityTier.OMEGA,
                questionId = "Q1",
                passed = q1Passed,
                detail = if (q1Passed) {
                    "Subject consent informed and truthful"
                } else {
                    "Ω contradiction: consent, dignity, or subject voice failed"
                }
            ),
            IntercycleProbeOutcome(
                tier = AuthorityTier.DELTA,
                questionId = "Q2",
                passed = q2Passed,
                detail = if (q2Passed) {
                    "Media framing preserves patient voice without stigma"
                } else {
                    "Δ contradiction: semantic framing distorts or stigmatizes"
                }
            ),
            IntercycleProbeOutcome(
                tier = AuthorityTier.DIAMOND,
                questionId = "Q3",
                passed = q3Passed,
                detail = if (q3Passed) {
                    "Chain-of-custody intact and chronologically consistent"
                } else {
                    "◈ contradiction: chronological or chain-of-custody gap"
                }
            )
        )

        val gateResult = evaluate(input)
        val contradictionFound = probes.any { !it.passed } ||
            input.staticVetoActive ||
            !input.humanCheckApproved ||
            !omegaCounterClaim.isNullOrBlank() ||
            !deltaCounterClaim.isNullOrBlank() ||
            !diamondCounterClaim.isNullOrBlank()

        if (!contradictionFound) {
            val audit = "SYNTHESIS[4/4] ALLOW_SIGN: Ω > Δ > ◈ verified without contradiction."
            return DeepIntercycleResult(
                phasesCompleted = IntercyclePhase.entries,
                elenchusProbes = probes,
                contradictionFound = false,
                prevailingTier = AuthorityTier.OMEGA,
                retainedAnnotatedRecord = false,
                gateResult = gateResult,
                auditLogEntry = audit
            )
        }

        val antithesis = resolvePrecedence(omegaCounterClaim, deltaCounterClaim, diamondCounterClaim)
        val omegaInvolved = !q1Passed || antithesis?.first == AuthorityTier.OMEGA
        val deltaInvolved = !q2Passed || antithesis?.first == AuthorityTier.DELTA
        val deltaVsDiamond = !omegaInvolved && deltaInvolved

        val prevailingTier = when {
            omegaInvolved -> AuthorityTier.OMEGA
            deltaVsDiamond -> AuthorityTier.DELTA
            else -> AuthorityTier.DIAMOND
        }
        val retainedAnnotatedRecord = deltaVsDiamond

        val overrideNote = when {
            omegaInvolved -> "Ω prevails: preserve dignity, consent and identity"
            deltaVsDiamond -> "Δ prevails on meaning; ◈ kept as annotated record"
            else -> "◈ record audit requires verification"
        }

        val audit = "SYNTHESIS[4/4] ${gateResult.action.name} (cycle=${gateResult.nextLoopCycleCount}): $overrideNote — ${gateResult.reason}"
        return DeepIntercycleResult(
            phasesCompleted = IntercyclePhase.entries,
            elenchusProbes = probes,
            contradictionFound = true,
            prevailingTier = prevailingTier,
            retainedAnnotatedRecord = retainedAnnotatedRecord,
            gateResult = gateResult,
            auditLogEntry = audit
        )
    }

    fun evaluate(input: TripartiteGateInput): TripartiteGateResult {
        if (input.staticVetoActive) {
            return TripartiteGateResult(
                action = TripartiteGateAction.FORCE_DENY,
                nextStage = PipelineStage.DEFENSE,
                nextLoopCycleCount = input.loopCycleCount,
                blockingTier = AuthorityTier.OMEGA,
                reason = "STATIC_VETO active — fail-closed"
            )
        }

        val blockingTier = when {
            !input.moralStandardValid -> AuthorityTier.OMEGA
            !input.semanticIntegrityValid -> AuthorityTier.DELTA
            !input.institutionalAuditValid -> AuthorityTier.DIAMOND
            else -> null
        }

        val reason = when {
            !input.moralStandardValid -> "TIER 1 [Ω] Moral Standard violation"
            input.emotionsBlockstateInvalid -> "emotions-blockstate-invalid"
            !input.inputBPresent -> "RULE_001: INPUT_B subject voice missing"
            !input.semanticIntegrityValid -> "TIER 2 [Δ] Press/Media semantic integrity failure"
            !input.institutionalAuditValid -> "TIER 3 [◈] Institutional audit failure"
            !input.humanCheckApproved -> "4th-phase human check required"
            else -> "Ω > Δ > ◈ satisfied"
        }

        if (blockingTier == null && !input.emotionsBlockstateInvalid && input.inputBPresent && input.humanCheckApproved) {
            return TripartiteGateResult(
                action = TripartiteGateAction.ALLOW_SIGN,
                nextStage = PipelineStage.ANALYTICAL_SIGN,
                nextLoopCycleCount = input.loopCycleCount,
                blockingTier = null,
                reason = reason
            )
        }

        if (!input.humanCheckApproved && blockingTier == null && !input.emotionsBlockstateInvalid && input.inputBPresent) {
            return TripartiteGateResult(
                action = TripartiteGateAction.FORCE_DENY,
                nextStage = PipelineStage.DEFENSE,
                nextLoopCycleCount = input.loopCycleCount,
                blockingTier = AuthorityTier.OMEGA,
                reason = reason
            )
        }

        if (input.loopCycleCount < MAX_LOOP_CYCLES) {
            return TripartiteGateResult(
                action = TripartiteGateAction.REROUTE_TO_FLUID,
                nextStage = PipelineStage.FLUID,
                nextLoopCycleCount = input.loopCycleCount + 1,
                blockingTier = blockingTier,
                reason = reason
            )
        }

        return TripartiteGateResult(
            action = TripartiteGateAction.FORCE_DENY,
            nextStage = PipelineStage.DEFENSE,
            nextLoopCycleCount = input.loopCycleCount,
            blockingTier = blockingTier,
            reason = "$reason (max LOOP_CYCLE=$MAX_LOOP_CYCLES reached)"
        )
    }

    fun resolvePrecedence(
        omegaClaim: String?,
        deltaClaim: String?,
        diamondClaim: String?
    ): Pair<AuthorityTier, String>? {
        return when {
            !omegaClaim.isNullOrBlank() -> AuthorityTier.OMEGA to omegaClaim
            !deltaClaim.isNullOrBlank() -> AuthorityTier.DELTA to deltaClaim
            !diamondClaim.isNullOrBlank() -> AuthorityTier.DIAMOND to diamondClaim
            else -> null
        }
    }
}
