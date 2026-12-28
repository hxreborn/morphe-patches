/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val botimSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch)
    extendWithLicensed("extensions/hxreborn/botim-settings.mpe")
}

internal val botimRemoveHomeSectionsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/botim-remove-home-sections.mpe")
}

internal val botimMainTabsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/botim-main-tabs.mpe")
}

internal val botimUnlockVipExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/botim-unlock-vip.mpe")
}
