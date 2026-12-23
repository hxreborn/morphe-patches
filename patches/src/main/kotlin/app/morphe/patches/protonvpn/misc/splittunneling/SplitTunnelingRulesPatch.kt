/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.splittunneling

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonvpn.misc.anchors.propertyReadReferences
import app.morphe.patches.protonvpn.misc.anchors.resourceFieldsPatch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonSplitTunnelingRulesExtensionPatch
import app.morphe.patches.shared.misc.proton.SettingsRowIcon
import app.morphe.patches.shared.misc.proton.SettingsRowSpec
import app.morphe.patches.shared.misc.proton.SettingsRowSummary
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.addSettingsRowMethod
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

private const val SPLIT_TUNNELING_RULES = "Lapp/hxreborn/extension/protonvpn/splittunneling/SplitTunnelingRules;"
private const val SPLIT_TUNNELING_RULE_ROWS = "Lapp/hxreborn/extension/protonvpn/splittunneling/SplitTunnelingRuleRows;"
private const val SPLIT_TUNNELING_RECONNECT = "Lapp/hxreborn/extension/protonvpn/splittunneling/SplitTunnelingReconnect;"
private const val CAPTURE_RESULT_HANDLER = "$SPLIT_TUNNELING_RECONNECT->captureResultHandler(Ljava/lang/Object;)V"
private const val WITH_MATCHING_APPS =
    "${SPLIT_TUNNELING_RULES}->withMatchingApps(Ljava/util/List;)Ljava/util/List;"
private const val RULES_ROW_TITLE = "Rules"
private const val RULES_ROW_CLICK = "${SPLIT_TUNNELING_RULE_ROWS}->rulesRowOnClick(Ljava/lang/Class;)Ljava/lang/Object;"
private const val RULES_ROW_SUMMARY = "${SPLIT_TUNNELING_RULE_ROWS}->rulesRowSummary()Ljava/lang/String;"
private const val APPS_SUMMARY = "${SPLIT_TUNNELING_RULE_ROWS}->appsSummary(Ljava/lang/String;)Ljava/lang/String;"
private const val RULES_ROW_METHOD = "splitTunnelingRulesRow"

private const val ICON_PARAMETER = 1
private const val TITLE_PARAMETER = 2
private const val SUMMARY_PARAMETER = 3
private const val ON_CLICK_PARAMETER = 8
private const val COMPOSER_PARAMETER = 9

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.splittunneling")

private fun addRulesRowAndSummary() {
    val match = IncludedAppsRowFingerprint.match()
    val (summaryCall, includedAppsIcon, rowCall) = match.instructionMatches
    val rowMethod = match.classDef.addSettingsRowMethod(
        match.method,
        rowCall.index,
        TITLE_PARAMETER,
        ON_CLICK_PARAMETER,
        SettingsRowIcon(ICON_PARAMETER, resourceId(ResourceType.DRAWABLE, "ic_proton_sliders")),
        COMPOSER_PARAMETER,
        SettingsRowSpec(
            title = RULES_ROW_TITLE,
            onClickCall = RULES_ROW_CLICK,
            methodName = RULES_ROW_METHOD,
            summary = SettingsRowSummary(SUMMARY_PARAMETER, RULES_ROW_SUMMARY),
            defaultModifier = true,
        ),
    )

    val row = match.method.getInstruction<RegisterRangeInstruction>(rowCall.index)
    val composer = row.startRegister + COMPOSER_PARAMETER
    match.method.addInstructions(rowCall.index + 1, "invoke-static { v$composer }, $rowMethod")

    val summary = match.method.getInstruction<OneRegisterInstruction>(summaryCall.index + 1).registerA
    match.method.addInstructions(
        summaryCall.index + 2,
        """
            invoke-static { v$summary }, $APPS_SUMMARY
            move-result-object v$summary
        """,
    )
}

private fun captureSplitTunnelingResultHandler() {
    val match = SplitTunnelingResultHandlerFingerprint.match()
    val ipsRead = match.instructionMatches.first().index
    val cast = match.method.getInstruction(ipsRead - 1)
    if (cast.opcode != Opcode.CHECK_CAST) {
        throw PatchException("No result handler cast before the read at $ipsRead in ${match.method}")
    }

    val handlerType = cast.getReference<TypeReference>()!!.type
    val handler = (cast as OneRegisterInstruction).registerA
    val handlerMethod = mutableClassDefBy(handlerType).methods.single().name
    mutableClassDefBy(SPLIT_TUNNELING_RECONNECT).replaceStub(
        "invokeResultHandler",
        2,
        """
            check-cast p0, $handlerType
            invoke-interface { p0, p1 }, $handlerType->$handlerMethod(Ljava/lang/Object;)Ljava/lang/Object;
            return-void
        """,
    )
    match.method.addInstructions(
        ipsRead,
        "invoke-static { v$handler }, $CAPTURE_RESULT_HANDLER",
    )
}

@Suppress("unused")
val splitTunnelingRulesPatch: Patch = patch(
    name = "Split tunneling rules",
    description = "Adds category and keyword rules that include or exclude matching apps in split tunneling, " +
        "new installs included. Reconnect to apply a change.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(
        patchesSettingsPatch,
        unlockSplitTunnelingPatch,
        resourceFieldsPatch,
        protonSplitTunnelingRulesExtensionPatch,
    )

    execute {
        markPatchApplied(VPN_SETTINGS_CLASS, "splitTunnelingRules", splitTunnelingRulesPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addSplitTunnelingRuleRows", SPLIT_TUNNELING_RULE_ROWS)

        try {
            addRulesRowAndSummary()
        } catch (ex: PatchException) {
            logger.warning("Skipped the rules row on the split tunneling screen: ${ex.message}")
        }

        try {
            captureSplitTunnelingResultHandler()
        } catch (ex: Exception) {
            logger.warning("Skipped the split tunneling result handler capture: ${ex.message}")
        }

        // Core union: rule matches join the included/excluded list the VPN
        // config reads. Hook EVERY included/excluded read in the matched
        // method, as upstream did for getter calls: the config may read a
        // list again after the fingerprint-matched read, and hooking only
        // the matched reads left that later read sending the manual list
        // alone. The reads may be getter calls or, when R8 inlined the
        // getters, direct field reads whose destination register holds the
        // list with no move-result after it. Handle both. Wrapping a read
        // twice is harmless: withMatchingApps unions into a set. Never let
        // this anchor fail the whole patch.
        try {
            val appsSplitTunneling = appsSplitTunnelingFingerprint().match()
            val readReferences = listOf("includedApps", "excludedApps").flatMap { property ->
                propertyReadReferences(SplitTunnelingSettingsToStringFingerprint, property)
            }.toSet()
            appsSplitTunneling.method.apply {
                val reads = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                    val field = instruction.getReference<FieldReference>()
                    val method = instruction.getReference<MethodReference>()
                    val key = when {
                        instruction.opcode == Opcode.IGET_OBJECT && field != null ->
                            "${field.definingClass}->${field.name}:${field.type}"
                        method != null ->
                            "${method.definingClass}->${method.name}" +
                                "(${method.parameterTypes.joinToString("")})${method.returnType}"
                        else -> null
                    }
                    key in readReferences
                }.map { it.index }
                if (reads.isEmpty()) {
                    throw PatchException("No included/excluded reads found in $this")
                }

                // Resolve and validate every read before inserting anything,
                // so a bad read cannot leave a half-hooked method behind.
                val hooks = reads.map { read ->
                    val instruction = getInstruction(read)
                    if (instruction.opcode == Opcode.IGET_OBJECT) {
                        (instruction as OneRegisterInstruction).registerA to read + 1
                    } else {
                        if (getInstruction(read + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
                            throw PatchException("No result move after the read at $read in $this")
                        }
                        getInstruction<OneRegisterInstruction>(read + 1).registerA to read + 2
                    }
                }
                hooks.asReversed().forEach { (list, insertAt) ->
                    addInstructions(
                        insertAt,
                        """
                            invoke-static { v$list }, $WITH_MATCHING_APPS
                            move-result-object v$list
                        """,
                    )
                }
                logger.info(
                    "Split tunneling rules union hook in ${appsSplitTunneling.classDef.type} " +
                        "${appsSplitTunneling.method.name}: ${reads.size} included/excluded reads hooked $reads",
                )
            }
        } catch (ex: Exception) {
            logger.warning("Skipped the split tunneling rules union hook: ${ex.message}")
        }
    }
}
