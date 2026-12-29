/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.filetypes

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val sendAnyFileTypePatch: Patch = patch(
    name = "Send any file type",
    description = "Lets you pick and send files of any type, such as APK files, from the Send file browser " +
        "and from other apps.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("sendAnyFileType", sendAnyFileTypePatch)
        val blockedExtensions = BlockedFileExtensionsFingerprint.match().instructionMatches.last().fieldReference
        blockedFileExtensionsReadFingerprint(blockedExtensions).matchAll().forEach { read ->
            read.method.addFilterCallAfter(
                read.instructionMatches.single().index,
                "$VIBER_SETTINGS_CLASS->blockedFileExtensions([Ljava/lang/String;)[Ljava/lang/String;",
            )
        }
    }
}
