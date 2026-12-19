/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.layout

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal fun Match.skipSection() {
    val gateIndex = instructionMatches.first().index
    val gateRegister = method.getInstruction<OneRegisterInstruction>(gateIndex).registerA
    method.addInstruction(gateIndex + 1, "const/4 v$gateRegister, 0x0")
}
