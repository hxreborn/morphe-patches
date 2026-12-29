/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wattpad.misc.dashes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val OUTSIDE_TAGS = "(?![^<>]*>)"

@Suppress("unused")
val keepLongDashesPatch = patch(
    name = "Keep long dashes",
    description = "Stops long dashes in your chapters from turning into hyphens when you save or publish.",
) {
    compatibleWith(AppCompatibilities.WATTPAD)

    execute {
        chapterUploadFingerprints.forEach { fingerprint ->
            val textResult = fingerprint.instructionMatches.last()
            val textRegister = textResult.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.addInstructions(
                textResult.index + 1,
                """
                    if-eqz v$textRegister, :no_text
                    ${encodeDash(textRegister, "\\u2014", "&#8212;")}
                    ${encodeDash(textRegister, "\\u2013", "&#8211;")}
                    :no_text
                """,
            )
        }
    }
}

private fun encodeDash(textRegister: Int, dash: String, entity: String) = """
    const-string t0, "$dash$OUTSIDE_TAGS"
    const-string t1, "$entity"
    invoke-virtual { v$textRegister, t0, t1 }, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v$textRegister
"""
