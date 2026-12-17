/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.misc.copilot

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.OUTLOOK_PATCH_SETTINGS_CLASS
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val NOT_SUPPORTED_STATE = "NotSupported"

private fun Fingerprint.returnWhenCopilotHidden(hiddenResult: (returnType: String) -> String) {
    method.apply {
        addInstructions(
            0,
            """
                invoke-static {}, $OUTLOOK_PATCH_SETTINGS_CLASS->hideCopilot()Z
                move-result t0
                if-eqz t0, :show_copilot
                ${hiddenResult(returnType)}
            """,
            ExternalLabel("show_copilot", getInstruction(0)),
        )
    }
}

private val notSupported = { stateType: String ->
    classDefBy(stateType).fields.singleOrNull { it.name == NOT_SUPPORTED_STATE }
        ?: throw PatchException("$stateType has no $NOT_SUPPORTED_STATE constant")
    """
        sget-object t0, $stateType->$NOT_SUPPORTED_STATE:$stateType
        return-object t0
    """
}

private val unavailable = { _: String ->
    """
        const/4 t0, 0x0
        return t0
    """
}

@Suppress("unused")
val hideCopilotPatch: Patch = patch(
    name = "Hide Copilot",
    description = "Hides Copilot chat, summaries, scheduling and writing help on all accounts, " +
        "regardless of the Copilot setting in Outlook.",
) {
    dependsOn(outlookAppliedPatchesExtensionPatch)
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(fixSignInPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("hideCopilot", hideCopilotPatch)
        CopilotTypeSupportedFingerprint.returnWhenCopilotHidden(notSupported)
        CopilotCapabilitySupportedFingerprint.returnWhenCopilotHidden(notSupported)
        CopilotTypeEnabledFingerprint.returnWhenCopilotHidden(unavailable)
        CopilotCapabilityEnabledFingerprint.returnWhenCopilotHidden(unavailable)
        FullCopilotAccountAvailableFingerprint.returnWhenCopilotHidden(unavailable)
        listOf(scheduleWithCopilotPartnerFingerprint, forwardToCopilotPartnerFingerprint).forEach { partner ->
            val requirement = partner.match()
            val (alwaysOnCall, requirementResult) = requirement.instructionMatches
            val factory = requirement.method.getInstruction<FiveRegisterInstruction>(alwaysOnCall.index).registerC
            val resultRegister = requirementResult.getInstruction<OneRegisterInstruction>().registerA
            requirement.method.addInstructions(
                alwaysOnCall.index,
                """
                    invoke-static {}, $OUTLOOK_PATCH_SETTINGS_CLASS->hideCopilot()Z
                    move-result v$resultRegister
                    if-eqz v$resultRegister, :load_partner
                    invoke-interface {v$factory}, $FEATURE_REQUIREMENT_FACTORY_CLASS->alwaysOff()${requirement.method.returnType}
                    move-result-object v$resultRegister
                    return-object v$resultRegister
                """,
                ExternalLabel("load_partner", requirement.method.getInstruction(alwaysOnCall.index)),
            )
        }
    }
}
