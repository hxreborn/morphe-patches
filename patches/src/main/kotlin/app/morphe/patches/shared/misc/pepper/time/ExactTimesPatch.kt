/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.time

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

private const val EXACT_TIME = "Lapp/hxreborn/extension/pepper/time/ExactTime;"

private val exactTimesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-exact-times.mpe")
}

@Suppress("unused")
val exactTimesPatch: Patch = patch(
    name = "Exact times",
    description = "Shows the date and time on deals, discussions and comments instead of how long ago they were posted.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, exactTimesExtensionPatch)

    execute {
        listOf(RelativePastTimeFingerprint, RelativeThenAbsoluteTimeFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p3 }, $EXACT_TIME->write(JLjava/lang/StringBuilder;)V
                    return-void
                """,
            )
        }

        markPatchApplied("exactTimes", exactTimesPatch)
    }
}
