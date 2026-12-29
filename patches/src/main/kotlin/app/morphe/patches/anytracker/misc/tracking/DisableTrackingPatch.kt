/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.anytracker.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableFirebaseCollectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics and Crashlytics from collecting usage data and crash reports.",
) {
    compatibleWith(AppCompatibilities.ANYTRACKER)

    dependsOn(disableFirebaseCollectionPatch)

    execute {
        val start = CollectionEnabledFingerprint.match()
        start.instructionMatches.map { it.index }.sortedDescending().forEach { index ->
            start.method.apply {
                val call = getInstruction<FiveRegisterInstruction>(index)
                val setter = getInstruction<ReferenceInstruction>(index).reference
                val receiver = call.registerC
                val disabled = findFreeRegister(index, receiver)
                replaceInstruction(index, "invoke-virtual { v$receiver, v$disabled }, $setter")
                addInstruction(index, "const/4 v$disabled, 0x0")
            }
        }
    }
}
