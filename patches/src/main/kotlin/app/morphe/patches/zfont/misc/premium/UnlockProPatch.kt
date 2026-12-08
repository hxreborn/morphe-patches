/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.zfont.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features and removes ads.",
) {
    compatibleWith(AppCompatibilities.ZFONT)

    execute {
        NativeStartupFingerprint.match().apply {
            method.removeInstruction(instructionMatches.single().index)
        }
        ProEntitlementFingerprint.method.returnEarly(true)
    }
}
