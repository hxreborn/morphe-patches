/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.bookfiles

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val PATCH_NAME = "Open only books and documents"

@Suppress("unused")
val openOnlyBooksAndDocumentsPatch = patch(
    name = PATCH_NAME,
    description = "Offers ReadEra only for books and documents when you open a file in another app. " +
        "ZIP and RAR archives no longer open in ReadEra from other apps. " +
        "FB2, FB3 and AZW books open only when the other app passes on the file name.",
    default = false,
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64StandardInstall)

    dependsOn(
        patchesSettingsPatch,
        patch {
            execute {
                document("AndroidManifest.xml").use { it.acceptOnlyBooksAndDocuments() }
            }
        },
    )

    execute {
        registerReadEraPatch(PATCH_NAME, "Offers ReadEra only for books and documents")
    }
}
