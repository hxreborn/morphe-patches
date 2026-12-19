/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.greeting.standard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekGreetingExtensionPatch

private const val STANDARD_GREETING_CLASS = "Lapp/hxreborn/extension/deepseek/greeting/StandardGreeting;"

@Suppress("unused")
val showStandardHomeGreetingPatch: Patch = patch(
    name = "Show standard home greeting",
    description = "Shows the standard heading on the empty chat home instead of the rotating greetings.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekGreetingExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("standardHomeGreeting", showStandardHomeGreetingPatch)
        val match = StandardGreetingFingerprint.match()
        val superConstructor = match.instructionMatches.first()
        match.method.addInstructions(
            superConstructor.index + 1,
            """
                invoke-static { p1 }, $STANDARD_GREETING_CLASS->withoutRotating(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )
    }
}
