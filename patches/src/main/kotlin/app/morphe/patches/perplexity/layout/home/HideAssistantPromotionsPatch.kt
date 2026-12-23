/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideAssistantPromotionsPatch = patch(
    name = "Hide assistant promotions",
    description = "Hides the Perplexity Assistant banner and the assistant setup card from the Home screen.",
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    execute {
        HomeBannerCardFingerprint.method.apply {
            val returnIndexes = listOf(ASSISTANT_BANNER_KEY, SAMSUNG_ASSISTANT_CARD_KEY)
                .map { indexOfFirstInstructionOrThrow(indexOfFirstStringInstructionOrThrow(it), Opcode.RETURN_OBJECT) }
                .sortedDescending()

            returnIndexes.forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructions(index, "const/4 v$register, 0x0")
            }
        }
    }
}
