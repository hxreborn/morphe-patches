/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.medal.download

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val removeWatermarkPatch = patch(
    name = "Remove watermark",
    description = "Saves downloaded clips without the Medal logo, creator tag or closing card.",
) {
    compatibleWith(AppCompatibilities.MEDAL)

    execute {
        listOf(DownloadClipFingerprint, DownloadClipAndGetAppIntentFingerprint).forEach(::useCleanUrl)
    }
}

private fun useCleanUrl(fingerprint: Fingerprint) {
    val match = fingerprint.match()
    val index = match.instructionMatches.single().index
    val clip = match.method.getInstruction<FiveRegisterInstruction>(index).registerC
    match.method.replaceInstruction(
        index,
        "invoke-virtual { v$clip }, $CLIP_CLASS->getContentUrl()Ljava/lang/String;",
    )
}
