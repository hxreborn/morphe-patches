/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.precisevolume.misc.premium

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks unlimited volume presets, automation, volume shortcuts and the reverb and virtualizer " +
        "effects, and removes ads and the automatic rating prompt.",
) {
    compatibleWith(AppCompatibilities.PRECISE_VOLUME)

    execute {
        ProPreferenceReadFingerprint.matchAll(7..7).forEach { it.overrideLastResult(1) }
        SetProFingerprint.method.addInstruction(0, "const/4 p0, 0x1")
        RatingPromptFingerprint.match().overrideLastResult(0)
    }
}

private fun Match.overrideLastResult(value: Int) {
    val result = instructionMatches.last()
    val register = result.getInstruction<OneRegisterInstruction>().registerA
    method.addInstruction(result.index + 1, "const/4 v$register, $value")
}
