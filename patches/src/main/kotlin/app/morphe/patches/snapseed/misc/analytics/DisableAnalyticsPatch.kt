/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.DISABLE_ANALYTICS
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.misc.settings.skipWhenOff
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Stops usage, performance and crash reports to Google.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("disableAnalytics", disableAnalyticsPatch)
        val method = SendLogEventFingerprint.method
        val (hasEvent, emptyEventStatus) = SendLogEventFingerprint.instructionMatches
        val event = hasEvent.getInstruction<OneRegisterInstruction>().registerA
        val setting = emptyEventStatus.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructionsWithLabels(
            hasEvent.index,
            """
                ${skipWhenOff(DISABLE_ANALYTICS, "v$setting", "host")}
                const/4 v$event, 0x0
            """,
            ExternalLabel("host", method.getInstruction(hasEvent.index)),
        )
    }
}
