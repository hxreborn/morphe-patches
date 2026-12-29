/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.prompts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.oneweather.misc.settings.markPatchApplied
import app.morphe.patches.oneweather.misc.settings.patchesSettingsPatch
import app.morphe.patches.oneweather.misc.settings.skipWhenOff
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val NO_PROMPT = "$QUALIFIED_PROMPT_CLASS->NoPrompt:$QUALIFIED_PROMPT_CLASS"

@Suppress("unused")
val hideRatingAndWidgetPromptsPatch: Patch = patch(
    name = "Hide rating and widget prompts",
    description = "Hides the rating dialog and the prompt to add a widget that appear when the app opens.",
) {
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        markPatchApplied("hideRatingAndWidgetPrompts", hideRatingAndWidgetPromptsPatch)
        QualifyingPromptFingerprint.match().let { match ->
            match.instructionMatches.asReversed().forEach { prompt ->
                val register = prompt.getInstruction<OneRegisterInstruction>().registerA
                match.method.addInstructions(
                    prompt.index + 1,
                    """
                        ${skipWhenOff("hide_rating_and_widget_prompts", "show_prompt")}
                        sget-object v$register, $NO_PROMPT
                        :show_prompt
                    """,
                )
            }
        }
    }
}
