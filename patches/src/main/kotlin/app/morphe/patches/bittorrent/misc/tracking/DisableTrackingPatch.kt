/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bittorrent.misc.tracking

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.bittorrentSettingsExtensionPatch
import app.morphe.patches.shared.misc.fillPatchNameIfPresent
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.torrent.removeProtectionPatch
import app.morphe.patches.shared.misc.extension.TORRENT_SETTINGS_ACTIVITY_CLASS

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics from collecting usage data " +
        "and keeps Crashlytics and Firebase Sessions off.",
) {
    compatibleWith(AppCompatibilities.BITTORRENT)

    dependsOn(
        removeProtectionPatch,
        bittorrentSettingsExtensionPatch,
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        fillPatchNameIfPresent(
            TORRENT_SETTINGS_ACTIVITY_CLASS,
            "disableTrackingName",
            disableTrackingPatch,
        )
    }
}
