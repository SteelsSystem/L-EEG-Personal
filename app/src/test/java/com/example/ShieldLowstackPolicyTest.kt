package com.example

import com.example.service.LogicGrant
import com.example.service.PressureHintLookupResult
import com.example.service.ShieldDualSecurityInput
import com.example.service.ShieldLowstackPolicy
import com.example.service.TripartiteGateAction
import com.example.service.TripartiteGateInput
import com.example.service.UnicirclePressureHintLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShieldLowstackPolicyTest {
    private val passingGate = TripartiteGateInput(
        moralStandardValid = true,
        semanticIntegrityValid = true,
        institutionalAuditValid = true,
        humanCheckApproved = true,
        staticVetoActive = false
    )

    @Test
    fun `rejects path traversal and non-local schemes on local plane`() {
        assertTrue(ShieldLowstackPolicy.isLocalPathSecured("sqlite:///data/user/0/com.example/spect.db"))
        assertFalse(ShieldLowstackPolicy.isLocalPathSecured("/sdcard/../etc/passwd"))
        assertFalse(ShieldLowstackPolicy.isLocalPathSecured("https://example.com/payload"))
    }

    @Test
    fun `enforces allowlisted https without userinfo for optional online egress`() {
        assertFalse(ShieldLowstackPolicy.isOnlineUrlSecured("https://discoveryprovider.audius.co/v1/tracks", allowOnlineEgress = false))
        assertTrue(ShieldLowstackPolicy.isOnlineUrlSecured("https://discoveryprovider.audius.co/v1/tracks", allowOnlineEgress = true))
        assertFalse(ShieldLowstackPolicy.isOnlineUrlSecured("http://discoveryprovider.audius.co/v1/tracks", allowOnlineEgress = true))
        assertFalse(ShieldLowstackPolicy.isOnlineUrlSecured("https://user:pass@discoveryprovider.audius.co/v1/tracks", allowOnlineEgress = true))
        assertFalse(ShieldLowstackPolicy.isOnlineUrlSecured("https://untrusted.example.com/api", allowOnlineEgress = true))
    }

    @Test
    fun `dual secured gate fails closed on secret intent keys or static veto`() {
        val secretVerdict = ShieldLowstackPolicy.evaluateDualSecured(
            ShieldDualSecurityInput(
                localPath = "sqlite:///spect_room.db",
                allowOnlineEgress = false,
                intentExtrasKeys = setOf("GEMINI_API_KEY", "safe_tab"),
                gateInput = passingGate
            )
        )
        assertFalse(secretVerdict.dualSecured)
        assertEquals(listOf("GEMINI_API_KEY"), secretVerdict.sanitizedForbiddenKeys)

        val vetoedOnline = ShieldLowstackPolicy.evaluateDualSecured(
            ShieldDualSecurityInput(
                localPath = "sqlite:///spect_room.db",
                onlineUrl = "https://discoveryprovider.audius.co/v1/tracks/search?query=hex",
                allowOnlineEgress = true,
                gateInput = passingGate.copy(staticVetoActive = true)
            )
        )
        assertFalse(vetoedOnline.dualSecured)
        assertFalse(vetoedOnline.onlineEgressAllowed)
        assertEquals(TripartiteGateAction.FORCE_DENY, vetoedOnline.gateResult.action)
        assertTrue(vetoedOnline.grantedCapabilities.isEmpty())
    }

    @Test
    fun `retro 7 hunt hint grants read-only hint capability without escalating egress or signing`() {
        val localWithRetroHint = ShieldLowstackPolicy.evaluateDualSecured(
            ShieldDualSecurityInput(
                localPath = "sqlite:///spect_room.db",
                allowOnlineEgress = false,
                gateInput = passingGate,
                requestedHintSymbol = UnicirclePressureHintLookup.RETRO_HUNT_SYMBOL
            )
        )
        assertTrue(localWithRetroHint.dualSecured)
        assertEquals(
            PressureHintLookupResult.Found(
                symbol = UnicirclePressureHintLookup.RETRO_HUNT_SYMBOL,
                hint = UnicirclePressureHintLookup.RETRO_HUNT_HINT
            ),
            localWithRetroHint.hintResult
        )
        assertEquals(
            setOf(LogicGrant.PRESSURE_HINT_READ, LogicGrant.LOCAL_PATH_ACCESS, LogicGrant.ANALYTICAL_SIGN),
            localWithRetroHint.grantedCapabilities
        )

        val unknownVetoed = ShieldLowstackPolicy.evaluateDualSecured(
            ShieldDualSecurityInput(
                localPath = "sqlite:///spect_room.db",
                allowOnlineEgress = false,
                gateInput = passingGate.copy(staticVetoActive = true),
                requestedHintSymbol = UnicirclePressureHintLookup.RETRO_HUNT_SYMBOL
            )
        )
        assertFalse(unknownVetoed.dualSecured)
        assertTrue(unknownVetoed.grantedCapabilities.isEmpty())
    }
}
