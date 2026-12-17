/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.speechhighlight

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SPEECH_HIGHLIGHT = "Lapp/hxreborn/extension/readera/speech/highlight/SpeechHighlight;"

@Suppress("unused")
val spokenSentenceHighlightColorPatch = patch(
    name = "Spoken sentence highlight color",
    description = "Adds a Spoken sentence highlight color row to the hxreborn patches menu. " +
        "Read aloud paints the sentence it speaks in Stock, Yellow, Green, Blue or Pink.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch(
            "Spoken sentence highlight color",
            "Read aloud paints the sentence it speaks in Stock, Yellow, Green, Blue or Pink",
        )

        val segment = SpeechSegmentFingerprint.matchAll(1..1).single().classDef.type
        val draw = speechHighlightFingerprint(segment).matchAll(1..1).single()
        val colorLoad = draw.instructionMatches.single()
        val register = colorLoad.getInstruction<OneRegisterInstruction>().registerA
        draw.method.addInstructions(
            colorLoad.index + 1,
            """
                invoke-static {v$register}, $SPEECH_HIGHLIGHT->argb(I)I
                move-result v$register
            """,
        )
    }
}
