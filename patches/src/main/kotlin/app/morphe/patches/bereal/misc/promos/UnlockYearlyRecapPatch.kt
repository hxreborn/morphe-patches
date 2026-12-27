/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.promos

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockYearlyRecapPatch: Patch = patch(
    name = "Unlock 2026 recap",
    description = "Shows your 2026 recap before BeReal turns it on for your account. Needs BeReal 3.105.1.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        val experiment = YearlyRecapExperimentFingerprint.matchOrNull() ?: return@execute
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}promos/YearlyRecap;", unlockYearlyRecapPatch)

        val constructor = experiment.instructionMatches.last().methodReference
        experiment.method.addInstructions(
            0,
            """
                new-instance v0, ${constructor.definingClass}
                const/4 v1, 0x1
                const/4 v2, 0x1
                const/4 v3, 0x1
                const/4 v4, 0x1
                const/4 v5, 0x1
                const/4 v6, 0x1
                invoke-direct/range { v0 .. v6 }, $constructor
                return-object v0
            """,
        )
    }
}
