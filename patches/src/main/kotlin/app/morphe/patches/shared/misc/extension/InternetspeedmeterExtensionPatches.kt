/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val internetspeedmeterAdPreferenceExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/internetspeedmeter-ad-preference.mpe")
}

internal val internetspeedmeterUnlockPremiumExtensionPatch = patch {
    dependsOn(internetspeedmeterAdPreferenceExtensionPatch, sharedDimensionsExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/internetspeedmeter-unlock-premium.mpe")
}

internal val internetspeedmeterInterfaceCountersExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/internetspeedmeter-interface-counters.mpe")
}

internal val internetspeedmeterStatusBarChannelExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/internetspeedmeter-status-bar-channel.mpe")
}
