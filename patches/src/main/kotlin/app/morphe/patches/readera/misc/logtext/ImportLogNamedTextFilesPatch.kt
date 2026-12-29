/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.logtext

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.readSwitch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val importLogNamedTextFilesPatch = patch(
    name = "Import log-named text files",
    description = "Adds .txt files to the library even when their name ends in log.txt or json.txt, " +
        "or they sit in a logs folder.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Import log-named text files", "Adds .txt files named like logs to the library")
        LogNamedTextFileFingerprint.matchAll(1..1).single().method.apply {
            addInstructionsWithLabels(
                0,
                """
                    ${readSwitch(0, "import_log_named_text")}
                    if-eqz v0, :check_name
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("check_name", getInstruction(0)),
            )
        }
    }
}
