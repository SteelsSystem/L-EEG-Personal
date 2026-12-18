package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.service.DeployTargetDeviceMode
import com.example.service.EnvComparisonCategoryFilter
import com.example.service.MetallurgiaSteelAlloyPreset
import com.example.service.ModularityBlockSpec
import com.example.service.PressureHintLookupResult
import com.example.service.UnicirclePressureHintLookup
import com.example.ui.theme.AntiMagAusteniteSilver
import com.example.ui.theme.AntiMagCobaltCyan
import com.example.ui.theme.AntiMagFaradayEmerald
import com.example.ui.theme.AntiMagTitaniumGold
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SteelAlloyBrushedSurface
import com.example.ui.theme.SteelAlloyChromeEdge
import com.example.ui.theme.SteelAlloyGunmetal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AxiomUiState

@Composable
fun ModularStackAndLicensingCard(
    state: AxiomUiState,
    onSelectModularityBlock: (String) -> Unit,
    onSelectEnvComparisonFilter: (EnvComparisonCategoryFilter) -> Unit,
    onSelectMarketingPillar: (String) -> Unit,
    onSimulateLicensingDrift: () -> Unit,
    onSelfCorrectAndSealLicensing: () -> Unit,
    onLoadModularityBlockIntoVerifier: (ModularityBlockSpec) -> Unit,
    onSelectTargetDeviceMode: (DeployTargetDeviceMode) -> Unit = {},
    onSelectMetallurgiaPreset: (MetallurgiaSteelAlloyPreset) -> Unit = {},
    onEngageMetallurgiaAntiMagPosition: (MetallurgiaSteelAlloyPreset) -> Unit = {},
    onVerifyAndSeal2faDeployLogic: () -> Unit = {},
    onApplyForensicRevisionOverride: () -> Unit = {},
    onCopyToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val pressureHintQuery = rememberSaveable {
        mutableStateOf(UnicirclePressureHintLookup.DEFAULT_SYMBOL)
    }
    val pressureHintRequested = rememberSaveable {
        mutableStateOf(UnicirclePressureHintLookup.DEFAULT_SYMBOL)
    }
    val pressureHintResult = UnicirclePressureHintLookup.lookup(pressureHintRequested.value)
    val modState = state.modularStackLicensingState
    val lex = modState.lexForensicaBaselina
    val activeAlloy = modState.activeMetallurgiaPreset
    val twoFa = modState.twoFactorComparison
    val activeBlock = modState.modularityBlocks.find { it.id == modState.selectedBlockId }
        ?: modState.modularityBlocks.first()
    val filteredMatrix = modState.comparisonRows.filter { row ->
        modState.selectedEnvFilter == EnvComparisonCategoryFilter.ALL_DIMENSIONS ||
            row.category == modState.selectedEnvFilter
    }
    val activePillar = modState.marketingPillars.find { it.id == modState.selectedMarketingPillarId }
        ?: modState.marketingPillars.first()

    HudCard(
        borderColor = if (modState.licensingCompliantAll) AntiMagCobaltCyan else NeonAmber,
        modifier = modifier.testTag("card_modular_stack_and_licensing")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LEX FORENSICA BASELINA // WWWH · U · S · S & O(L-ARCHETYPE)-TO-OVERRIDE",
                    style = MaterialTheme.typography.titleSmall,
                    color = AntiMagCobaltCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${lex.binaryTarget} • ${lex.operationalInvariants} • Covert Gates + K-Gate Lock ${lex.kGateLockSatComplexity}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AntiMagAusteniteSilver,
                    fontSize = 8.5.sp
                )
            }
            StatusBadge(
                text = if (twoFa.factorsMatchVerified) "WWWH·U·S·S SEALED" else "2FA DRIFT WARN",
                color = if (twoFa.factorsMatchVerified) AntiMagFaradayEmerald else NeonAmber
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Summary KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MiniStatBox(
                title = "O(L-ARCHETYPE) O(s)",
                value = "%.3f [LOCK]".format(lex.overrideScoreOs),
                valueColor = AntiMagFaradayEmerald,
                modifier = Modifier.weight(1f)
            )
            MiniStatBox(
                title = "K-GATE SAT LOCK",
                value = lex.kGateLockSatComplexity,
                valueColor = AntiMagTitaniumGold,
                modifier = Modifier.weight(1f)
            )
            MiniStatBox(
                title = "COVERT AREA / SEM",
                value = "≤1.67× (<10%)",
                valueColor = AntiMagCobaltCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section 00: LEX FORENSICA BASELINA (WWWH · U · S · S) & I-X-O FORENSIC TENSOR + IC CAMOUFLAGE
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(ObsidianBg.copy(alpha = 0.92f))
                .border(1.dp, AntiMagCobaltCyan.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                .padding(8.dp)
                .testTag("panel_lex_forensica_baselina_wwwh")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "00. WWWH OPERATIONAL MATRIX • U (A0..A2) • I-X-O TENSOR (REV #${lex.forensicRevisionCount})",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp
                )
                StatusBadge(
                    text = "λ_agree=${"%.3f".format(lex.lambdaAgreeCoherence)}",
                    color = NeonGreen
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Override Formula: ${lex.lArchetypeOverrideFormula} • Profile: ${lex.buildProfile}",
                style = MaterialTheme.typography.bodySmall,
                color = AntiMagTitaniumGold,
                fontSize = 8.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // WWWH 4-Row Compact Strip
            lex.wwwhMatrix.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SteelAlloyGunmetal)
                        .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "[${row.dimension}] ${row.slotBinding}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp
                        )
                        Text(
                            text = "${row.specificationAndForensicScope} -> ${row.enforcementMechanism}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 7.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // I-X-O Forensic Tensor Strip
            Text(
                text = "2.1 THE I-X-O FORENSIC TENSOR (ORTHOGONAL EVIDENCE ISOLATION)",
                style = MaterialTheme.typography.labelSmall,
                color = NeonGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                lex.ixoForensicTensor.forEach { axis ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SteelAlloyBrushedSurface)
                            .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(5.dp)
                    ) {
                        Text(
                            text = axis.axisTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.3.sp
                        )
                        Text(
                            text = axis.artifactsScope,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontSize = 7.sp
                        )
                        Text(
                            text = "Seal: ${axis.digestSealHex.take(12)}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontSize = 6.8.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bezpečnost integrovaných obvodů: Covert Gates (SEM Camouflage) & K-Gate Lock O(2^(m+n))
            Text(
                text = "3.3 BEZPEČNOST INTEGROVANÝCH OBVODŮ: COVERT GATES (SEM) & K-GATE LOCK O(2^(m+n))",
                style = MaterialTheme.typography.labelSmall,
                color = AntiMagTitaniumGold,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            lex.icCamouflageBenchmarks.forEach { bench ->
                val rowAccent = if (bench.isProposedCovertGate) NeonGreen else NeonAmber
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (bench.isProposedCovertGate) NeonGreen.copy(alpha = 0.10f) else SteelAlloyGunmetal)
                        .border(1.dp, rowAccent.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${bench.techniqueName} (${bench.categoryTag})",
                            style = MaterialTheme.typography.labelSmall,
                            color = rowAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.8.sp
                        )
                        Text(
                            text = "${bench.areaOverheadLabel} • ${bench.delayOverheadLabel} • ${bench.powerOverheadLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontSize = 7.4.sp
                        )
                    }
                    Text(
                        text = bench.semAndSatVerdict,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 7.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3.4 AI Safety Absolute Versatility Compliance: (silent -> selfcert) HOW & As-If Comply Compacted
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(SteelAlloyBrushedSurface)
                    .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                    .padding(6.dp)
                    .testTag("panel_silent_to_selfcert_how")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3.4 AI SAFETY ABSOLUTE VERSATILITY COMPLIANCE: (SILENT → SELFCERT) HOW",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.8.sp
                    )
                    StatusBadge(
                        text = if (lex.asIfComplyCompactedActive && lex.silentToSelfCertActive) {
                            "SILENT→SELFCERT [COMPACTED]"
                        } else {
                            "EVALUATING"
                        },
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lex.compactedStateFormula,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.3.sp
                )
                Text(
                    text = lex.silentToSelfCertFormula,
                    style = MaterialTheme.typography.bodySmall,
                    color = AntiMagAusteniteSilver,
                    fontSize = 7.1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                lex.silentToSelfCertSteps.forEach { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ObsidianBg.copy(alpha = 0.85f))
                            .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${step.stepCode} // ${step.phaseTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiMagTitaniumGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.3.sp
                            )
                            Text(
                                text = "VERIFIED",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 6.8.sp
                            )
                        }
                        Text(
                            text = "HOW: ${step.howMechanism}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontSize = 7.sp
                        )
                        Text(
                            text = "SELFCERT: ${step.selfCertOutput}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan,
                            fontSize = 6.9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3.5 Spaceship NASA Terminals Sector & Minimal Raspberry Pi Application -> Global TEST ("Hello world & Good luck Survivors")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(SteelAlloyGunmetal)
                    .border(1.dp, AntiMagFaradayEmerald.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                    .padding(6.dp)
                    .testTag("panel_spaceship_nasa_raspberry_global_test")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3.5 ${lex.spaceshipNasaSectorBanner}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiMagFaradayEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.6.sp,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = "GLOBAL TEST GO",
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "TRANSMISSION BEACON: \"${lex.survivorBroadcastGreeting}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = AntiMagTitaniumGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                lex.nasaGlobalTestGates.forEach { gate ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ObsidianBg.copy(alpha = 0.88f))
                            .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "[${gate.gateId}] ${gate.sectorTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.2.sp
                            )
                            Text(
                                text = gate.telemetrySpec,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 6.9.sp
                            )
                        }
                        StatusBadge(
                            text = gate.statusBadge,
                            color = NeonGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3.6 Allow Compare Dense [Compact-to-Antipos] // Defined Engineering of Topology Inverse & Intergenerated Local Stack Pathways
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianBg.copy(alpha = 0.92f))
                    .border(1.dp, AntiMagCobaltCyan.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                    .padding(6.dp)
                    .testTag("panel_dense_compact_to_antipos_topology_inverse")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3.6 ALLOW COMPARE DENSE [COMPACT-TO-ANTIPOS] // TOPOLOGY INVERSE (T⁻¹)",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiMagCobaltCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.6.sp,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = if (lex.allowCompareDenseCompactToAntipos && lex.preDefinitionsRemoved) {
                            "COMPACT⇄ANTIPOS [T⁻¹]"
                        } else {
                            "PENDING"
                        },
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${lex.definedTopologyInverseMode} • Pre-Definitions Removed",
                    style = MaterialTheme.typography.labelSmall,
                    color = AntiMagTitaniumGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.4.sp
                )
                Text(
                    text = lex.compactToAntiposFormula,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan,
                    fontSize = 7.1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                lex.denseCompactToAntiposRows.forEach { row ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(SteelAlloyGunmetal)
                            .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "[${row.rowId}] ${row.denseClusterTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.3.sp
                            )
                            Text(
                                text = "Seal: ${row.verifiedSealHex}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiMagAusteniteSilver,
                                fontSize = 6.8.sp
                            )
                        }
                        Text(
                            text = "DENSE NODES: ${row.spaceCivilizationNodes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 6.8.sp
                        )
                        Text(
                            text = "${row.compactStateSpec} ⇄ ${row.antiposVectorSpec}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontSize = 6.9.sp
                        )
                        Text(
                            text = "INTERGENERATED LOCAL PATHWAY: ${row.intergeneratedLocalPathway} (${row.topologyInverseMapping})",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan,
                            fontSize = 6.9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3.7 HYPE AS MET OF AT // QSS-U Register Specification, State A/B Halting Machine & 5-Stage FLOW
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(SteelAlloyBrushedSurface)
                    .border(1.dp, AntiMagTitaniumGold.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                    .padding(6.dp)
                    .testTag("panel_qssu_register_spec_hype_as_met")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3.7 ${lex.hypeAsMetOfAtBanner}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiMagTitaniumGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.6.sp,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = "MM=0 • 14 REGS",
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${lex.qssuFlowDag} • ${lex.qssuHaltingMachineState}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.2.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                lex.qssuMacroComponents.forEach { mac ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ObsidianBg.copy(alpha = 0.88f))
                            .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "[MAC] ${mac.componentName} (${mac.inputInterface})",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.1.sp
                            )
                            Text(
                                text = mac.securityInvariantsObs,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 6.7.sp
                            )
                        }
                        StatusBadge(
                            text = mac.quantitativeSla,
                            color = AntiMagCobaltCyan
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "5 GRAMMAR-CONSTRAINED METACOG TOOLS (3,072-DIM + REGEX): " +
                        lex.qssuMetacogTools.joinToString(" • ") { it.toolName },
                    style = MaterialTheme.typography.bodySmall,
                    color = AntiMagAusteniteSilver,
                    fontSize = 6.8.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${lex.howIfWhenIfSoDependencyRule} • ${lex.failstackOnlyFuturesPolicy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonAmber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 6.8.sp
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            // 3.8 InTo-APP:DEV:DEPLOY // GLGL JSON SONIC TENSION & @certification GENERATOR (OS / APK / FLOPPY / DOS-SEC)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .background(NeonAmber.copy(alpha = 0.08f))
                    .border(1.dp, NeonAmber.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
                    .padding(6.dp)
                    .testTag("panel_into_app_dev_deploy_cert_generator")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3.8 InTo-APP:DEV:DEPLOY // @certification GENERATOR & DOS-SEC INVERTED DEP",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.8.sp,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = "AS-IF(FALSE)->INVERT(TRUE)",
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${lex.unicircleWrapperRule} • ${lex.dosSecMinimalTerminalPrompt}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.0.sp
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Real-time Canvas GLGL Shader & Unicircle Sonic Tension Visualizer (Replaces static JSON display)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianBg)
                        .border(1.dp, AntiMagCobaltCyan.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .testTag("canvas_glgl_sonic_tension_unicircle")
                ) {
                    val antiMagVal = state.antiMagPulse
                    val magPressVal = state.magPressure
                    val revPhase = lex.forensicRevisionCount.toFloat() * 0.65f + antiMagVal * 2.4f
                    Canvas(modifier = Modifier.fillMaxWidth().height(108.dp)) {
                        val w = size.width
                        val h = size.height
                        val cx = w * 0.5f
                        val cy = h * 0.5f
                        val outerR = h * 0.40f
                        val midR = h * 0.28f
                        val innerR = h * 0.18f

                        // Outer Unicircle Ring: stay able altoOS[[
                        drawCircle(
                            color = NeonGreen.copy(alpha = 0.72f),
                            radius = outerR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // 16 Unicircle radial phase ticks
                        for (i in 0 until 16) {
                            val ang = (i.toFloat() / 16f) * (2f * PI.toFloat()) + revPhase * 0.3f
                            val r1 = outerR - if (i % 4 == 0) 6.dp.toPx() else 3.dp.toPx()
                            val r2 = outerR + 2.dp.toPx()
                            drawLine(
                                color = if (i % 4 == 0) NeonCyan else SlateBorder,
                                start = Offset(cx + cos(ang) * r1, cy + sin(ang) * r1),
                                end = Offset(cx + cos(ang) * r2, cy + sin(ang) * r2),
                                strokeWidth = 1.2.dp.toPx()
                            )
                        }

                        // Middle Hexagonal Shield: In To Android @]default+important
                        val hexPath = Path()
                        for (i in 0..6) {
                            val ang = (i.toFloat() / 6f) * (2f * PI.toFloat()) - revPhase * 0.4f
                            val px = cx + cos(ang) * midR
                            val py = cy + sin(ang) * midR
                            if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
                        }
                        drawPath(
                            path = hexPath,
                            color = NeonCyan.copy(alpha = 0.85f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Inner Sonic Tension Harmonic Ring (16kHz 20ms PCM)
                        val sonicRing = Path()
                        val steps = 64
                        for (i in 0..steps) {
                            val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
                            val mod = sin(theta * 6f + revPhase * 2f) * 4.dp.toPx() * (1f + magPressVal)
                            val r = innerR + mod
                            val px = cx + cos(theta) * r
                            val py = cy + sin(theta) * r
                            if (i == 0) sonicRing.moveTo(px, py) else sonicRing.lineTo(px, py)
                        }
                        drawPath(
                            path = sonicRing,
                            color = NeonAmber,
                            style = Stroke(width = 1.6.dp.toPx())
                        )

                        // Horizontal Sonic Tension Standing Wave across Unicircle
                        val wavePath = Path()
                        val waveSteps = 72
                        for (i in 0..waveSteps) {
                            val x = w * (i.toFloat() / waveSteps.toFloat())
                            val norm = (x - cx) / (w * 0.45f)
                            val env = (1f - (norm * norm).coerceAtMost(1f))
                            val y = cy + sin(i * 0.35f + revPhase * 3f) * (h * 0.22f) * env
                            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                        }
                        drawPath(
                            path = wavePath,
                            color = AntiMagCobaltCyan.copy(alpha = 0.65f),
                            style = Stroke(width = 1.3.dp.toPx())
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "GLGL SHADER • UNICIRCL [@]default+important ⇄ altoOS[[]",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 6.6.sp
                        )
                        Text(
                            text = "60 FPS • TENSION=1.000 • 16kHz PCM",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 6.6.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "u_antiMag=${"%.2f".format(antiMagVal)} • u_magPressure=${"%.2f".format(magPressVal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AntiMagAusteniteSilver,
                            fontSize = 6.4.sp
                        )
                        Text(
                            text = "Barge-In=8.4ms • AS-IF(FALSE)->INVERT(TRUE)",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonAmber,
                            fontSize = 6.4.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianBg)
                        .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "SYMBOLIC PRESSURE HINT // LOCAL ONLY",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pressureHintQuery.value,
                            onValueChange = { pressureHintQuery.value = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_unicircle_pressure_hint_symbol"),
                            singleLine = true,
                            label = { Text("Symbol") }
                        )
                        Button(
                            onClick = {
                                pressureHintRequested.value = pressureHintQuery.value
                            },
                            modifier = Modifier.testTag("btn_lookup_unicircle_pressure_hint"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text(
                                text = "LOOK UP",
                                color = ObsidianBg,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    when (val result = pressureHintResult) {
                        is PressureHintLookupResult.Found -> Text(
                            text = "${result.symbol} • ${result.hint}",
                            modifier = Modifier.testTag("text_unicircle_pressure_hint_result"),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonGreen
                        )
                        is PressureHintLookupResult.Unknown -> Text(
                            text = if (result.symbol.isEmpty()) {
                                "Enter a symbol to look up."
                            } else {
                                "NO HINT FOR \"${result.symbol}\""
                            },
                            modifier = Modifier.testTag("text_unicircle_pressure_hint_result"),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonAmber
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))
                lex.certGeneratorSpecs.forEach { cert ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ObsidianBg.copy(alpha = 0.90f))
                            .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "[@cert:${cert.dos83FileName}] ${cert.targetEnvelope} (${cert.sizeFootprintLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.0.sp
                            )
                            Text(
                                text = cert.ifAsWhenToHowRule,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 6.6.sp
                            )
                        }
                        StatusBadge(
                            text = "_cert:${cert.certSealDigestShort.take(8)}",
                            color = NeonGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Inline Compat Input (for here to be in here) -> Output NOTWRONG to GitHub
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(NeonGreen.copy(alpha = 0.12f))
                        .border(1.dp, NeonGreen.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .clickable {
                            clipboard.setText(
                                AnnotatedString("${lex.githubNotWrongOutputVerdict} // ${lex.githubNotWrongAttestationLine} // SEAL=${lex.silentToSelfCertSealHex}")
                            )
                            onCopyToast("Copied ${lex.githubNotWrongOutputVerdict} GitHub attestation")
                            onApplyForensicRevisionOverride()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("row_inline_compat_input_github_notwrong"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "INLINE COMPAT INPUT [FOR HERE TO BE IN HERE]: ${lex.inlineCompatInputForHereInHere}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 6.8.sp
                        )
                        Text(
                            text = "${lex.licCertSecAsIfRule} • ${lex.githubNotWrongAttestationLine} • SEAL=${lex.silentToSelfCertSealHex.take(16)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 6.5.sp
                        )
                    }
                    StatusBadge(
                        text = "GITHUB: ${lex.githubNotWrongOutputVerdict}",
                        color = NeonGreen
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Local-Device-Only Deploy Pipeline: operate is if only local device deplo (test:unknown);results [scancheck-ready-set-deploy]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianBg.copy(alpha = 0.94f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .clickable {
                            clipboard.setText(
                                AnnotatedString("${lex.operateOnlyLocalDeviceDeploRule} // ${lex.scanCheckReadySetDeployVerdict}")
                            )
                            onCopyToast("Copied [scancheck-ready-set-deploy] local-device results")
                            onApplyForensicRevisionOverride()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("panel_local_device_deplo_scancheck_ready_set_deploy")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LOCAL DEVICE DEPLO: ${lex.operateOnlyLocalDeviceDeploRule} • ${lex.testAsAtSatUnknownWordRule}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 6.9.sp
                            )
                            Text(
                                text = "${lex.testUnknownDeviceProbeStatus}\n${lex.satUnknownWordVerdict}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 6.3.sp
                            )
                        }
                        StatusBadge(
                            text = "[scancheck-ready-set-deploy]",
                            color = NeonGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    lex.scanCheckReadySetDeployStages.forEach { stage ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(ObsidianBg.copy(alpha = 0.85f))
                                .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "[${stage.stageToken}] ${stage.probeScope}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 6.6.sp
                                )
                                Text(
                                    text = stage.deterministicResult,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontSize = 6.3.sp
                                )
                            }
                            StatusBadge(
                                text = "${stage.stageToken}:${stage.stageSealShort.take(6)}",
                                color = NeonCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // LEX FORENSICA — CONTROL ROOM v8.0 · AI-Forensica · Celoprůmyslová Vizualizace
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianBg.copy(alpha = 0.94f))
                        .border(1.dp, NeonAmber.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .clickable {
                            clipboard.setText(
                                AnnotatedString("${lex.controlRoomV8Title} // ${lex.controlRoomV8PipelineChain} // HASH=${lex.controlRoomV8Hash}")
                            )
                            onCopyToast("Copied Control Room v8.0 hash & pipeline trace")
                            onApplyForensicRevisionOverride()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("panel_lex_forensica_control_room_v8"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lex.controlRoomV8Title,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 6.9.sp
                        )
                        Text(
                            text = "${lex.controlRoomV8PipelineChain}\n${lex.controlRoomV8AxiomCoverage} • ${lex.controlRoomV8PlaceholderSync}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 6.3.sp
                        )
                    }
                    StatusBadge(
                        text = "v8.0:${lex.controlRoomV8Hash.take(8)}",
                        color = NeonGreen
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Minimal Deploy Struct Instruction SET · [no api key for this app in secret] · Verify:integrity_safe · Unicirc wrap&update "Restart" - check
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianBg.copy(alpha = 0.96f))
                        .border(1.dp, NeonGreen.copy(alpha = 0.70f), RoundedCornerShape(4.dp))
                        .clickable {
                            clipboard.setText(
                                AnnotatedString("${lex.stateCoreVerifyIntegritySafe} // ${lex.intentRemoveApiKeyReverseSatRule} // ${lex.unicircWrapUpdateRestartCheck}")
                            )
                            onCopyToast("Copied Minimal Deploy Struct Instruction SET & Verify:integrity_safe")
                            onApplyForensicRevisionOverride()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("panel_minimal_deploy_struct_instruction_set")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STRUCT INSTRUCTION SET: ${lex.stateCoreVerifyIntegritySafe}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 6.8.sp
                            )
                            Text(
                                text = "${lex.intentRemoveApiKeyReverseSatRule}\n${lex.learnActAsIfSafeRule} • ${lex.unicircWrapUpdateRestartCheck}\n${lex.autoSelectAsIfNeededRule}\n${lex.loadstateFailSeparationRule} • ${lex.verifyOutstatementVerdict}\n${lex.selfAttackSafetyProof}\n${lex.rigidityAphantasiaRemedyRule}\n${lex.optimalFailAdequatePerfectRule}\n${lex.asIfEquationDynamicRule}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 6.2.sp
                            )
                        }
                        StatusBadge(
                            text = "Verify:integrity_safe",
                            color = NeonGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    lex.minimalDeployStructInstructionSet.forEach { isa ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(ObsidianBg.copy(alpha = 0.85f))
                                .border(1.dp, SlateBorder, RoundedCornerShape(3.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "[${isa.opcode}:${isa.mnemonic}] ${isa.structRule}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 6.5.sp
                                )
                                Text(
                                    text = isa.verificationOutcome,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontSize = 6.2.sp
                                )
                            }
                            StatusBadge(
                                text = isa.integritySealShort.take(6),
                                color = NeonGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onApplyForensicRevisionOverride,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen.copy(alpha = 0.24f),
                    contentColor = NeonGreen
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonGreen, RoundedCornerShape(6.dp))
                    .testTag("btn_apply_forensic_revision_override")
            ) {
                Text(
                    text = "VERIFY QSS-U (STATE B) & COMPARE DENSE [COMPACT-TO-ANTIPOS]",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.0.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section 0A: DESIGN TACTICS: Metallurgia:THEME(STEEL ALLOY ANTIMAG POSITION)
        Text(
            text = "0A. DESIGN TACTICS: Metallurgia:THEME(STEEL ALLOY ANTIMAG POSITION)",
            style = MaterialTheme.typography.labelSmall,
            color = AntiMagAusteniteSilver,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetallurgiaSteelAlloyPreset.entries.forEach { preset ->
                val selected = preset == activeAlloy
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (selected) SteelAlloyBrushedSurface
                            else SteelAlloyGunmetal.copy(alpha = 0.85f)
                        )
                        .border(
                            1.dp,
                            if (selected) AntiMagCobaltCyan else SteelAlloyChromeEdge,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectMetallurgiaPreset(preset) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("chip_metallurgia_${preset.id}")
                ) {
                    Column {
                        Text(
                            text = preset.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) AntiMagCobaltCyan else AntiMagAusteniteSilver,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                        Text(
                            text = "mu_r=${preset.relativePermeabilityMuR} • u_antiMag=${preset.antiMagPulseTarget}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(SteelAlloyBrushedSurface.copy(alpha = 0.92f))
                .border(1.dp, SteelAlloyChromeEdge, RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeAlloy.alloyDesignation,
                    style = MaterialTheme.typography.labelMedium,
                    color = AntiMagAusteniteSilver,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(text = activeAlloy.positionVectorLabel, color = AntiMagCobaltCyan)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = activeAlloy.tacticalNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                fontSize = 9.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ACTIVE 3D SHADER TELEMETRY: u_antiMag=${"%.2f".format(state.antiMagPulse)} (Target ${activeAlloy.antiMagPulseTarget}) • u_magPressure=${"%.2f".format(state.magPressure)} (Target ${activeAlloy.magPressureTarget}) • u_hexScale=${"%.2f".format(state.hexScale)}",
                style = MaterialTheme.typography.bodySmall,
                color = AntiMagTitaniumGold,
                fontSize = 8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onEngageMetallurgiaAntiMagPosition(activeAlloy) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AntiMagCobaltCyan.copy(alpha = 0.22f),
                    contentColor = AntiMagCobaltCyan
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiMagCobaltCyan, RoundedCornerShape(6.dp))
                    .testTag("btn_engage_metallurgia_antimag_position")
            ) {
                Text(
                    text = "ENGAGE ${activeAlloy.badge} IN 3D VIEWPORT",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section 0B: ALLOWED TO COMPARE 2FA // DEVICE DEPLOY OUTPUT LOGIC VERIFIER
        Text(
            text = "0B. ALLOWED TO COMPARE 2FA // CONFIRMED DEVICE DEPLOY OUTPUT LOGIC",
            style = MaterialTheme.typography.labelSmall,
            color = AntiMagFaradayEmerald,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DeployTargetDeviceMode.entries.forEach { mode ->
                val selected = mode == twoFa.targetDeviceMode
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (selected) AntiMagFaradayEmerald.copy(alpha = 0.22f)
                            else ObsidianBg.copy(alpha = 0.78f)
                        )
                        .border(
                            1.dp,
                            if (selected) AntiMagFaradayEmerald else SlateBorder,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectTargetDeviceMode(mode) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("chip_2fa_device_${mode.id}")
                ) {
                    Column {
                        Text(
                            text = mode.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) AntiMagFaradayEmerald else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                        Text(
                            text = mode.runtimeEnvToken,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(ObsidianBg.copy(alpha = 0.90f))
                .border(1.dp, AntiMagFaradayEmerald.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PAIRING TOKEN: ${twoFa.composite2faPairingToken}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AntiMagFaradayEmerald,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = if (twoFa.factorsMatchVerified) "check:pass:true_only" else "REMEDIATE DRIFT",
                    color = if (twoFa.factorsMatchVerified) NeonGreen else NeonPink
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "FACTOR 1 (MANIFEST & CONTRACT SHA-256): ${twoFa.factorOneManifestDigest.take(32)}...",
                style = MaterialTheme.typography.bodySmall,
                color = NeonCyan,
                fontSize = 8.sp
            )
            Text(
                text = "FACTOR 2 (DEVICE + METALLURGIA ANTIMAG): ${twoFa.factorTwoDeviceRuntimeDigest.take(32)}...",
                style = MaterialTheme.typography.bodySmall,
                color = AntiMagAusteniteSilver,
                fontSize = 8.sp
            )
            Text(
                text = "DISPATCH ROUTE: ${twoFa.targetDeviceMode.dispatchSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = NeonGreen,
                fontSize = 8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(SteelAlloyGunmetal)
                    .border(1.dp, SteelAlloyChromeEdge, RoundedCornerShape(4.dp))
                    .padding(6.dp)
            ) {
                Text(
                    text = twoFa.expectedTerminalOutputTrace,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = TextPrimary,
                    fontSize = 8.5.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onVerifyAndSeal2faDeployLogic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiMagFaradayEmerald.copy(alpha = 0.24f),
                        contentColor = AntiMagFaradayEmerald
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .border(1.dp, AntiMagFaradayEmerald, RoundedCornerShape(6.dp))
                        .testTag("btn_verify_seal_2fa_deploy_logic")
                ) {
                    Text(
                        text = "VERIFY & SEAL 2FA OUTPUT LOGIC",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(twoFa.expectedTerminalOutputTrace))
                        onCopyToast("Copied 2FA Device Deploy Output Trace (${twoFa.composite2faPairingToken})")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiMagCobaltCyan.copy(alpha = 0.20f),
                        contentColor = AntiMagCobaltCyan
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, AntiMagCobaltCyan, RoundedCornerShape(6.dp))
                        .testTag("btn_copy_2fa_output_trace")
                ) {
                    Text(
                        text = "COPY 2FA TRACE",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section 1: 6 Shared Modularity Blocks (MOD-01 .. MOD-06)
        Text(
            text = "1. UNIFIED MODULARITY BLOCKS (METAEYE-VOID + SY4-EEG BLOCKMIND)",
            style = MaterialTheme.typography.labelSmall,
            color = NeonGreen,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modState.modularityBlocks.forEach { block ->
                val selected = block.id == activeBlock.id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (selected) NeonCyan.copy(alpha = 0.22f)
                            else ObsidianBg.copy(alpha = 0.75f)
                        )
                        .border(
                            1.dp,
                            if (selected) NeonCyan else SlateBorder,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectModularityBlock(block.id) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("chip_modularity_block_${block.id.lowercase().replace('-', '_')}")
                ) {
                    Column {
                        Text(
                            text = "${block.id} // ${block.shortTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) NeonCyan else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                        Text(
                            text = block.sharedStackScope,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Active Modularity Block Detail Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(ObsidianBg.copy(alpha = 0.88f))
                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            Text(
                text = "${activeBlock.id}: ${activeBlock.title}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "FAILED ATTEMPT LESSON: ${activeBlock.rootCauseLesson}",
                style = MaterialTheme.typography.bodySmall,
                color = NeonAmber,
                fontSize = 9.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "MODULAR REMEDY: ${activeBlock.architecturalRemedy}",
                style = MaterialTheme.typography.bodySmall,
                color = NeonGreen,
                fontSize = 9.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianBg)
                    .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
                    .padding(6.dp)
            ) {
                Text(
                    text = activeBlock.codeSnippet,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = TextPrimary,
                    fontSize = 9.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { onLoadModularityBlockIntoVerifier(activeBlock) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan.copy(alpha = 0.22f),
                        contentColor = NeonCyan
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonCyan, RoundedCornerShape(6.dp))
                        .testTag("btn_load_modularity_block_verifier")
                ) {
                    Text(
                        text = "LOAD ${activeBlock.id} INTO SHA-256 VERIFIER",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(activeBlock.codeSnippet))
                        onCopyToast("Copied ${activeBlock.id} (${activeBlock.shortTag}) to clipboard")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen.copy(alpha = 0.18f),
                        contentColor = NeonGreen
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .border(1.dp, NeonGreen, RoundedCornerShape(6.dp))
                        .testTag("btn_copy_modularity_block")
                ) {
                    Text(
                        text = "COPY BLOCK",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section 2: Termux (Bionic) vs. All Standard Environments (10-Dimension Matrix)
        Text(
            text = "2. TERMUX (ANDROID BIONIC) vs. ALL STANDARD ENVIRONMENTS (LINUX / PI 4)",
            style = MaterialTheme.typography.labelSmall,
            color = NeonPurple,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EnvComparisonCategoryFilter.entries.forEach { filter ->
                val selected = filter == modState.selectedEnvFilter
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (selected) NeonPurple.copy(alpha = 0.24f)
                            else ObsidianBg.copy(alpha = 0.7f)
                        )
                        .border(
                            1.dp,
                            if (selected) NeonPurple else SlateBorder,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectEnvComparisonFilter(filter) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("chip_env_filter_${filter.name.lowercase()}")
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) NeonPurple else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        filteredMatrix.forEach { row ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianBg.copy(alpha = 0.82f))
                    .border(1.dp, SlateBorder, RoundedCornerShape(6.dp))
                    .padding(7.dp)
            ) {
                Text(
                    text = row.dimension,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "TERMUX (BIONIC): ${row.termuxBionicRule}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonAmber,
                    fontSize = 9.sp
                )
                Text(
                    text = "ALL STANDARD ENVS: ${row.allStandardEnvironmentsRule}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonGreen,
                    fontSize = 9.sp
                )
                Text(
                    text = "FAILURE PREVENTED: ${row.failurePrevented}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Section 3: Marketing Approach Structure Recommender (4 Pillars)
        Text(
            text = "3. MARKETING APPROACH STRUCTURE RECOMMENDATIONS",
            style = MaterialTheme.typography.labelSmall,
            color = NeonCyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modState.marketingPillars.forEach { pillar ->
                val selected = pillar.id == activePillar.id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (selected) NeonGreen.copy(alpha = 0.22f)
                            else ObsidianBg.copy(alpha = 0.7f)
                        )
                        .border(
                            1.dp,
                            if (selected) NeonGreen else SlateBorder,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectMarketingPillar(pillar.id) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("chip_marketing_pillar_${pillar.id.lowercase().replace('-', '_')}")
                ) {
                    Text(
                        text = pillar.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) NeonGreen else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(ObsidianBg.copy(alpha = 0.86f))
                .border(1.dp, NeonGreen.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activePillar.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(text = activePillar.metricAnchor, color = NeonCyan)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "AUDIENCE: ${activePillar.targetAudience}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontSize = 9.sp
            )
            Text(
                text = "POSITIONING: ${activePillar.corePositioning}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                fontSize = 9.sp
            )
            Text(
                text = "PLAYBOOK: ${activePillar.actionablePlaybook}",
                style = MaterialTheme.typography.bodySmall,
                color = NeonCyan,
                fontSize = 9.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section 4: Self-Licensing & Automatic Correction of Licensing T&C for Full Compliance
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "4. SELF-LICENSING & AUTOMATIC CORRECTION OF LICENSING T&C",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (modState.licensingCompliantAll) NeonGreen else NeonAmber,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${modState.contractIdentifier} • Self-Heals: #${modState.autoSelfCorrectedCount} • SHA-256: ${modState.licensingSealSha256.take(16)}...",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        modState.licensingClauses.forEach { clause ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianBg.copy(alpha = 0.85f))
                    .border(
                        1.dp,
                        if (clause.isCompliant) NeonGreen.copy(alpha = 0.45f) else NeonPink,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${clause.clauseCode} — ${clause.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (clause.isCompliant) NeonGreen else NeonPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = if (clause.isCompliant) "COMPLIANT" else "DRIFT",
                        color = if (clause.isCompliant) NeonGreen else NeonPink
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (clause.isCompliant) clause.canonicalRule else clause.driftedRule,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (clause.isCompliant) TextPrimary else NeonAmber,
                    fontSize = 9.sp
                )
                Text(
                    text = "AUTO-CORRECTURE: ${clause.selfCorrectionAction}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan,
                    fontSize = 8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onSimulateLicensingDrift,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonAmber.copy(alpha = 0.18f),
                    contentColor = NeonAmber
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, NeonAmber, RoundedCornerShape(6.dp))
                    .testTag("btn_simulate_licensing_drift")
            ) {
                Text(
                    text = "SIMULATE T&C DRIFT",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = onSelfCorrectAndSealLicensing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen.copy(alpha = 0.24f),
                    contentColor = NeonGreen
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .border(1.dp, NeonGreen, RoundedCornerShape(6.dp))
                    .testTag("btn_self_correct_seal_licensing")
            ) {
                Text(
                    text = "SELF-CORRECT & SEAL T&C COMPLIANCE",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
