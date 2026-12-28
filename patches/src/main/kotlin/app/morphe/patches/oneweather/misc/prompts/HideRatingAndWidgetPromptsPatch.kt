/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.prompts

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val NO_PROMPT = "$QUALIFIED_PROMPT_CLASS->NoPrompt:$QUALIFIED_PROMPT_CLASS"

@Suppress("unused")
val hideRatingAndWidgetPromptsPatch = patch(
    name = "Hide rating and widget prompts",
    description = "Hides the rating dialog and the prompt to add a widget that appear when the app opens.",
) {
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        QualifyingPromptFingerprint.match().let { match ->
            match.instructionMatches.forEach { prompt ->
                val register = prompt.getInstruction<OneRegisterInstruction>().registerA
                match.method.replaceInstruction(prompt.index, "sget-object v$register, $NO_PROMPT")
            }
        }
    }
}
