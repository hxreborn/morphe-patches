/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.bookend

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

@Suppress("unused")
val stopReadAloudAtBookEndPatch = patch(
    name = "Stop Read aloud at book end",
    description = "Stops Read aloud and removes its notification when the book ends.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Stop Read aloud at book end", "Removes the Read aloud notification when the book ends")
        val stopName = SessionStopFingerprint.matchAll(1..1).single().method.name
        val bookEnd = BookEndPauseFingerprint.matchAll(1..1).single()
        val (_, _, pause) = bookEnd.instructionMatches
        val session = pause.getInstruction<FiveRegisterInstruction>().registerC
        val stop = ImmutableMethodReference(pause.methodReference.definingClass, stopName, emptyList(), "V")
        bookEnd.method.replaceInstruction(pause.index, "invoke-virtual {v$session}, ${descriptor(stop)}")
    }
}
