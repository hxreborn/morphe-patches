/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.liapp

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch

val disableLiappTamperAlertPatch = patch {
    execute {
        val match = LiappTamperAlertFingerprint.match()
        val (_, showAlert, _) = match.instructionMatches
        match.method.replaceInstruction(showAlert.index, "nop")
    }
}
