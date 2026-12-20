/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.datalake.misc.mocklocation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val allowMockLocationsPatch = patch(
    name = "Allow mock locations",
    description = "Removes the Developer Mode Enabled prompt and the mock location warning.",
) {
    compatibleWith(AppCompatibilities.DATALAKE)
    dependsOn(removePairipProtectionPatch)

    execute {
        MockLocationCheckFingerprint.method.returnEarly(false)

        (DevelopmentSettingsReadFingerprint.matchAll(1..2) + MockedLocationFlagFingerprint.match()).forEach { match ->
            val moveResult = match.instructionMatches.last()
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA
            match.method.replaceInstruction(moveResult.index, "const/4 v$register, 0x0")
        }
    }
}
