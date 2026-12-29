/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.backup

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.teraboxHidePendingBackupCardExtensionPatch
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import app.morphe.util.findElementByAttributeValueOrThrow

private const val PENDING_BACKUP_CARD_VIEW = "app.hxreborn.extension.terabox.backup.PendingBackupCard"
private const val BACKUP_CARD_ID = "@id/cl_guide_container"

private val CARD_LAYOUTS = listOf(
    "activity_transfer_list_tab_kt",
    "activity_transfer_list_tab_rv",
    "fragment_transfer_list_upload",
)

@Suppress("unused")
val hidePendingBackupCardPatch: Patch = patch(
    name = "Hide pending backup card",
    description = "Removes the pending backup card and the camera upload prompt from the top of the Transfer List.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch, teraboxHidePendingBackupCardExtensionPatch)

    execute {
        markPatchApplied("hidePendingBackupCard", hidePendingBackupCardPatch)
        CARD_LAYOUTS.forEach { layout ->
            document("res/layout/$layout.xml").use { document ->
                val collapsingView = document.createElement(PENDING_BACKUP_CARD_VIEW).apply {
                    setAttribute("android:layout_width", "0dp")
                    setAttribute("android:layout_height", "0dp")
                    setAttribute("android:visibility", "gone")
                }
                document.getElementsByTagName("*")
                    .findElementByAttributeValueOrThrow("android:id", BACKUP_CARD_ID)
                    .appendChild(collapsingView)
            }
        }
    }
}
