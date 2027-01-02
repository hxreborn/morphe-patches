/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bubblelevel.misc.shield

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

internal val keepSensorValuesPatch = patch {
    execute {
        ShiftSensorValueFingerprint.method.addInstruction(0, "return p1")
    }
}
