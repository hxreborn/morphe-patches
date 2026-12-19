/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.greeting

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekGreetingExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CUSTOM_GREETING_CLASS = "Lapp/hxreborn/extension/deepseek/greeting/CustomGreeting;"

private const val GREETING_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/greeting/GreetingRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val customHomeGreetingPatch: Patch = patch(
    name = "Custom home greeting",
    description = "Replaces the greeting on the empty chat home with your own text. " +
        "Keeps the stock greeting while the text is empty.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekGreetingExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customGreeting", customHomeGreetingPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCustomGreetingRow", GREETING_ROW_CLASS)
        val match = WelcomeGreetingFingerprint.match()
        val (_, greetingWrite) = match.instructionMatches
        val greetingRegister = (greetingWrite.instruction as TwoRegisterInstruction).registerA
        match.method.addInstructionsAtControlFlowLabel(
            greetingWrite.index,
            """
                invoke-static { v$greetingRegister }, $CUSTOM_GREETING_CLASS->replace(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$greetingRegister
            """,
        )
    }
}
