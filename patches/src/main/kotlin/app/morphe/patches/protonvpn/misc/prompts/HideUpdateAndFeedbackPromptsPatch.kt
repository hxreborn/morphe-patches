/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.prompts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonvpn.misc.anchors.isPlayBuild
import app.morphe.patches.protonvpn.misc.restrictions.filterConstructorProperty
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnPromptsExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PROMPTS_PACKAGE = "Lapp/hxreborn/extension/protonvpn/prompts/"
private const val PROMPT_VISIBILITY_CLASS = "${PROMPTS_PACKAGE}PromptVisibility;"
private const val SHOWS_PROMPT = "$PROMPT_VISIBILITY_CLASS->showsPrompt(Z)Z"

@Suppress("unused")
val hideUpdateAndFeedbackPromptsPatch: Patch = patch(
    name = "Hide update and feedback prompts",
    description = "Hides update prompts, review requests, the connection feedback card and What's new.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, protonVpnPromptsExtensionPatch)

    execute {
        fillAppliedPatch(VPN_SETTINGS_CLASS, "hideUpdateAndFeedbackPrompts", hideUpdateAndFeedbackPromptsPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addPromptRows", "${PROMPTS_PACKAGE}PromptRows;")

        filterConstructorProperty(ConnectionFeedbackViewStateToStringFingerprint, "showFeedback", SHOWS_PROMPT)

        WhatsNewLaunchFingerprint.match().run {
            val (isDueCheck) = instructionMatches
            val register = isDueCheck.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                isDueCheck.index,
                """
                    invoke-static { v$register }, $SHOWS_PROMPT
                    move-result v$register
                """,
            )
        }

        if (!isPlayBuild) return@execute

        listOf(StaleVersionPromptEnabledFingerprint, ReviewDueFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    invoke-static { }, $PROMPT_VISIBILITY_CLASS->isHidden()Z
                    move-result t0
                    if-eqz t0, :original
                    sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object t0
                """,
                ExternalLabel("original", 0),
            )
        }

        listOf(updateBannerFingerprint(), updateDotFingerprint()).forEach {
            it.match().run {
                val (availableUpdate) = instructionMatches
                val register = availableUpdate.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(
                    availableUpdate.index + 1,
                    """
                        invoke-static { v$register }, $PROMPT_VISIBILITY_CLASS->visibleUpdate(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$register
                        check-cast v$register, $appUpdateInfoType
                    """,
                )
            }
        }
    }
}
