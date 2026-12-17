package com.example

import com.example.service.AuthorityTier
import com.example.service.PipelineStage
import com.example.service.TripartiteAuthorityGate
import com.example.service.TripartiteGateAction
import com.example.service.TripartiteGateInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TripartiteAuthorityGateTest {
    @Test
    fun `allows signing only when all tripartite tiers and inputB pass`() {
        val result = TripartiteAuthorityGate.evaluate(
            TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = true,
                emotionsBlockstateInvalid = false,
                inputBPresent = true,
                loopCycleCount = 0
            )
        )

        assertEquals(TripartiteGateAction.ALLOW_SIGN, result.action)
        assertEquals(PipelineStage.ANALYTICAL_SIGN, result.nextStage)
        assertNull(result.blockingTier)
    }

    @Test
    fun `invalid emotions blockstate reroutes to FLUID then force-denies after max loops`() {
        val first = TripartiteAuthorityGate.evaluate(
            TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = true,
                emotionsBlockstateInvalid = true,
                loopCycleCount = 0
            )
        )
        assertEquals(TripartiteGateAction.REROUTE_TO_FLUID, first.action)
        assertEquals(PipelineStage.FLUID, first.nextStage)
        assertEquals(1, first.nextLoopCycleCount)

        val maxed = TripartiteAuthorityGate.evaluate(
            TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = true,
                emotionsBlockstateInvalid = true,
                loopCycleCount = TripartiteAuthorityGate.MAX_LOOP_CYCLES
            )
        )
        assertEquals(TripartiteGateAction.FORCE_DENY, maxed.action)
        assertEquals(PipelineStage.DEFENSE, maxed.nextStage)
    }

    @Test
    fun `enforces omega over delta over diamond precedence`() {
        val omegaWins = TripartiteAuthorityGate.resolvePrecedence("consent-first", "media-frame", "record")
        assertEquals(AuthorityTier.OMEGA to "consent-first", omegaWins)

        val deltaWinsOverDiamond = TripartiteAuthorityGate.resolvePrecedence(null, "anti-stigma", "record")
        assertEquals(AuthorityTier.DELTA to "anti-stigma", deltaWinsOverDiamond)

        val diamondFallback = TripartiteAuthorityGate.resolvePrecedence(null, null, "audit-trail")
        assertEquals(AuthorityTier.DIAMOND to "audit-trail", diamondFallback)
    }

    @Test
    fun `four phase intercycle completes all four phases cleanly when no contradiction exists`() {
        val result = TripartiteAuthorityGate.runFourPhaseIntercycle(
            TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = true
            )
        )

        assertEquals(4, result.phasesCompleted.size)
        assertEquals(3, result.elenchusProbes.size)
        assertEquals(false, result.contradictionFound)
        assertEquals(TripartiteGateAction.ALLOW_SIGN, result.gateResult.action)
    }

    @Test
    fun `four phase intercycle lets delta prevail over diamond while retaining annotated record`() {
        val result = TripartiteAuthorityGate.runFourPhaseIntercycle(
            input = TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = false,
                institutionalAuditValid = false
            ),
            deltaCounterClaim = "anti-stigma-voice-preserved",
            diamondCounterClaim = "institutional-log"
        )

        assertEquals(true, result.contradictionFound)
        assertEquals(AuthorityTier.DELTA, result.prevailingTier)
        assertEquals(true, result.retainedAnnotatedRecord)
        assertEquals(TripartiteGateAction.REROUTE_TO_FLUID, result.gateResult.action)
    }

    @Test
    fun `four phase intercycle isolates diamond-only contradiction without delta override`() {
        val result = TripartiteAuthorityGate.runFourPhaseIntercycle(
            input = TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = false
            ),
            diamondCounterClaim = "chain-of-custody-gap"
        )

        assertEquals(true, result.contradictionFound)
        assertEquals(AuthorityTier.DIAMOND, result.prevailingTier)
        assertEquals(false, result.retainedAnnotatedRecord)
        assertEquals(TripartiteGateAction.REROUTE_TO_FLUID, result.gateResult.action)
    }

    @Test
    fun `static veto and missing fourth-phase human check force deny without loop bypass`() {
        val vetoed = TripartiteAuthorityGate.runFourPhaseIntercycle(
            TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = true,
                staticVetoActive = true
            )
        )
        assertEquals(TripartiteGateAction.FORCE_DENY, vetoed.gateResult.action)
        assertEquals(PipelineStage.DEFENSE, vetoed.gateResult.nextStage)

        val unapproved = TripartiteAuthorityGate.runFourPhaseIntercycle(
            TripartiteGateInput(
                moralStandardValid = true,
                semanticIntegrityValid = true,
                institutionalAuditValid = true,
                humanCheckApproved = false
            )
        )
        assertEquals(TripartiteGateAction.FORCE_DENY, unapproved.gateResult.action)
        assertEquals(PipelineStage.DEFENSE, unapproved.gateResult.nextStage)
    }
}
