package com.example.service

import java.net.URI
import java.util.Locale

enum class ShieldPlane {
    LOCAL_PATH,
    ONLINE_EGRESS,
    INBOUND_INTENT
}

enum class LogicGrant {
    PRESSURE_HINT_READ,
    LOCAL_PATH_ACCESS,
    ALLOWLISTED_ONLINE_EGRESS,
    ANALYTICAL_SIGN
}

data class ShieldDualSecurityInput(
    val localPath: String,
    val onlineUrl: String? = null,
    val allowOnlineEgress: Boolean = false,
    val intentExtrasKeys: Set<String> = emptySet(),
    val gateInput: TripartiteGateInput,
    val requestedHintSymbol: String? = null
)

data class ShieldDualSecurityVerdict(
    val localPathAllowed: Boolean,
    val onlineEgressAllowed: Boolean,
    val sanitizedForbiddenKeys: List<String>,
    val gateResult: TripartiteGateResult,
    val dualSecured: Boolean,
    val grantedCapabilities: Set<LogicGrant>,
    val hintResult: PressureHintLookupResult?,
    val summary: String
)

object ShieldLowstackPolicy {
    val ALLOWED_ONLINE_HOSTS: Set<String> = setOf("discoveryprovider.audius.co")

    private val FORBIDDEN_INTENT_KEY_TOKENS = listOf(
        "api_key",
        "apikey",
        "secret",
        "token",
        "password",
        "auth_header",
        "bearer"
    )

    fun isLocalPathSecured(path: String): Boolean {
        val trimmed = path.trim()
        if (trimmed.isEmpty() || trimmed.contains("..")) return false
        return LocalOnlyPathsInterconnectService.isPathStrictlyLocal(trimmed)
    }

    fun isOnlineUrlSecured(url: String?, allowOnlineEgress: Boolean): Boolean {
        if (!allowOnlineEgress || url.isNullOrBlank()) return false
        val uri = try {
            URI(url.trim())
        } catch (_: Exception) {
            return false
        }
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (!uri.userInfo.isNullOrBlank()) return false
        val host = uri.host?.lowercase(Locale.US) ?: return false
        return host in ALLOWED_ONLINE_HOSTS
    }

    fun findForbiddenIntentKeys(keys: Iterable<String>): List<String> {
        return keys.filter { key ->
            val lower = key.lowercase(Locale.US)
            FORBIDDEN_INTENT_KEY_TOKENS.any { token -> lower.contains(token) }
        }.sorted()
    }

    fun evaluateDualSecured(input: ShieldDualSecurityInput): ShieldDualSecurityVerdict {
        val localOk = isLocalPathSecured(input.localPath)
        val onlineOk = if (input.allowOnlineEgress) {
            isOnlineUrlSecured(input.onlineUrl, allowOnlineEgress = true)
        } else {
            true
        }
        val forbiddenKeys = findForbiddenIntentKeys(input.intentExtrasKeys)
        val intercycle = TripartiteAuthorityGate.runFourPhaseIntercycle(input.gateInput)
        val gateAllowed = intercycle.gateResult.action == TripartiteGateAction.ALLOW_SIGN
        val dualSecured = localOk && onlineOk && forbiddenKeys.isEmpty() && gateAllowed
        val onlineEgressGranted = input.allowOnlineEgress && onlineOk && forbiddenKeys.isEmpty() && gateAllowed

        val hintResult = input.requestedHintSymbol?.let { UnicirclePressureHintLookup.lookup(it) }
        val grants = buildSet {
            if (!input.gateInput.staticVetoActive && hintResult is PressureHintLookupResult.Found) {
                add(LogicGrant.PRESSURE_HINT_READ)
            }
            if (localOk && forbiddenKeys.isEmpty() && gateAllowed) {
                add(LogicGrant.LOCAL_PATH_ACCESS)
            }
            if (onlineEgressGranted) {
                add(LogicGrant.ALLOWLISTED_ONLINE_EGRESS)
            }
            if (dualSecured) {
                add(LogicGrant.ANALYTICAL_SIGN)
            }
        }

        val summary = buildString {
            append("LOCAL=").append(if (localOk) "SECURED" else "BLOCKED")
            append(" | ONLINE=").append(
                if (!input.allowOnlineEgress) "AIRGAPPED"
                else if (onlineOk) "ALLOWLISTED_HTTPS"
                else "BLOCKED"
            )
            append(" | INTENT_STRIPPED=").append(forbiddenKeys.size)
            append(" | GATE=").append(intercycle.gateResult.action.name)
            append(" | GRANTS=").append(grants.size)
        }

        return ShieldDualSecurityVerdict(
            localPathAllowed = localOk,
            onlineEgressAllowed = onlineEgressGranted,
            sanitizedForbiddenKeys = forbiddenKeys,
            gateResult = intercycle.gateResult,
            dualSecured = dualSecured,
            grantedCapabilities = grants,
            hintResult = hintResult,
            summary = summary
        )
    }
}
