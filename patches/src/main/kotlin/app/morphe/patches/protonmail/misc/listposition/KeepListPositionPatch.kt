/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.listposition

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied

internal const val IS_LIST_POSITION_KEPT = "Lapp/hxreborn/extension/protonmail/listposition/ListPosition;->isKept()Z"

@Suppress("unused")
val keepListPositionPatch: Patch = patch(
    name = "Keep list position",
    description = "Keeps the message list in place when selecting emails and shows Select All in the toolbar.",
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(MAIL_SETTINGS_CLASS, "keepListPosition", keepListPositionPatch)

        val header = StickyHeaderFingerprint.match()
        val toolbar = MailboxToolbarFingerprint.originalMethod
        val host = ToolbarHost(toolbar, header.originalMethod)

        moveSelectAllToToolbar(header, host)
        holdListWhileToolbarExpands(host)
    }
}
