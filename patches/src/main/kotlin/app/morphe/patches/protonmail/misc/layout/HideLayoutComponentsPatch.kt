/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.layout

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.returnVoidWhen

private const val SIDEBAR_ENTRIES_CLASS = "Lapp/hxreborn/extension/protonmail/layout/SidebarEntries;"

@Suppress("unused")
val hideLayoutComponentsPatch: Patch = patch(
    name = "Hide layout components",
    description = "Adds settings to hide the Subscription and Report a problem sidebar entries, the Unread button " +
        "and the sender pictures in the message list.",
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("hideLayoutComponents", hideLayoutComponentsPatch)
        markFeaturePatched(SIDEBAR_ENTRIES_CLASS)

        SubscriptionEntryFingerprint.method
            .returnVoidWhen("$SIDEBAR_ENTRIES_CLASS->isSubscriptionHidden()Z")
        ReportAProblemEntryFingerprint.method
            .returnVoidWhen("$SIDEBAR_ENTRIES_CLASS->isReportAProblemHidden()Z")

        hideUnreadButton()
        hideSenderPictures()
    }
}
