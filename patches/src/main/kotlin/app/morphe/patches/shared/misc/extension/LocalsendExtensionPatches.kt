/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val localsendCommonExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-common.mpe")
}

internal val localsendReceiveExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, localsendCommonExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-receive.mpe")
}

internal val localsendReceivedFilesExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, localsendCommonExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-received-files.mpe")
}

internal val localsendSendTextExtensionPatch = patch {
    dependsOn(localsendCommonExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-send-text.mpe")
}

internal val localsendSettingsExtensionPatch = patch {
    dependsOn(
        localsendCommonExtensionPatch,
        sharedPatchesMenuExtensionPatch,
        localsendReceiveExtensionPatch,
        localsendSendTextExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/localsend-settings.mpe")
}

internal val localsendHotspotExtensionPatch = patch {
    dependsOn(localsendSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-hotspot.mpe")
}

internal val localsendPickerExtensionPatch = patch {
    dependsOn(localsendCommonExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-picker.mpe")
}

internal val localsendNetworkExtensionPatch = patch {
    dependsOn(localsendSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/localsend-network.mpe")
}
