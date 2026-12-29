/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.permissions

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions

private val unusedPermissions = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.BROADCAST_CLOSE_SYSTEM_DIALOGS",
    "android.permission.CHANGE_WIFI_STATE",
    "android.permission.DISABLE_KEYGUARD",
    "android.permission.FLASHLIGHT",
    "com.amazon.privacypass.ATTEST",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.google.android.gms.permission.AD_ID",
)

@Suppress("unused")
val removeUnusedPermissionsPatch: Patch = patch(
    name = "Remove unused permissions",
    description = "Removes permissions that no feature needs, such as access to the advertising ID, " +
        "ad attribution and changing Wi-Fi settings.",
    default = false,
) {
    compatibleWith(AppCompatibilities.BOTIM)
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    }
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("removeUnusedPermissions", removeUnusedPermissionsPatch)

        document("AndroidManifest.xml").use { it.removeUsesPermissions(unusedPermissions) }
    }
}
