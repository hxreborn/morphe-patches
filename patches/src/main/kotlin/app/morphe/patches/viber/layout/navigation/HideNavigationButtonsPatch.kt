/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MINIMUM_HOME_TAB_COUNT = 2

private const val HOME_TAB_CLASS = "Lapp/hxreborn/extension/viber/settings/HomeTab;"

private enum class HomeTab(vararg val ids: Int) {
    CALLS(1, 7),
    CHATGPT(11, 12),
    EXPLORE(2),
    MARKETPLACE(8),
    PAY(5),
    SHORTICA(10),
}

@Suppress("unused")
val hideNavigationButtonsPatch: Patch = patch(
    name = "Hide navigation buttons",
    description = "Hides the chosen tabs from the bottom bar.",
) {
    compatibleWith(AppCompatibilities.VIBER)

    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("hideNavigationButtons", hideNavigationButtonsPatch)
        mutableClassDefBy(VIBER_SETTINGS_CLASS).replaceStub(
            "homeTab",
            2,
            HomeTab.entries.joinToString("") { tab ->
                tab.ids.joinToString("") { id ->
                    """
                        const v0, $id
                        if-eq p0, v0, :${tab.name.lowercase()}
                    """
                }
            } + """
                const/4 v0, 0x0
                return-object v0
            """ + HomeTab.entries.joinToString("") { tab ->
                """
                    :${tab.name.lowercase()}
                    sget-object v0, $HOME_TAB_CLASS->${tab.name}:$HOME_TAB_CLASS
                    return-object v0
                """
            },
        )

        val buildHomeTabs = BuildHomeTabsFingerprint.match()
        val (visibilityCall, _) = buildHomeTabs.instructionMatches
        val tabVisibilityMethod = visibilityCall.instruction.getReference<MethodReference>()!!
        buildHomeTabs.method.apply {
            findInstructionIndicesReversedOrThrow {
                opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>() == tabVisibilityMethod
            }.forEach { index ->
                val tabId = getInstruction<FiveRegisterInstruction>(index).registerD
                val shown = getInstruction<OneRegisterInstruction>(index + 1).registerA
                addInstructions(
                    index + 2,
                    """
                        invoke-static { v$tabId, v$shown }, $VIBER_SETTINGS_CLASS->showTab(IZ)Z
                        move-result v$shown
                    """,
                )
            }
        }

        homeTabCountRangeFingerprint(tabVisibilityMethod.definingClass).match().let { range ->
            val (minimumCount, _) = range.instructionMatches
            val register = (minimumCount.instruction as OneRegisterInstruction).registerA
            range.method.replaceInstruction(minimumCount.index, "const/4 v$register, $MINIMUM_HOME_TAB_COUNT")
        }
        InflateHomeTabsFingerprint.match().let { inflation ->
            val (_, minimumCount, _) = inflation.instructionMatches
            val register = (minimumCount.instruction as OneRegisterInstruction).registerA
            inflation.method.replaceInstruction(minimumCount.index, "const/4 v$register, $MINIMUM_HOME_TAB_COUNT")
        }

    }
}
