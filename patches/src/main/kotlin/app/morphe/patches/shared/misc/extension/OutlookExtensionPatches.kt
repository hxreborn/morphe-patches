/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val outlookAppliedPatchesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/outlook-applied-patches.mpe")
}

internal val outlookSettingsExtensionPatch = patch {
    dependsOn(
        outlookAppliedPatchesExtensionPatch,
        sharedPatchesMenuExtensionPatch,
        sharedProxyHandlerExtensionPatch,
        sharedActivityCallbacksAdapterExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/outlook-settings.mpe")
}

internal val outlookHideNavigationButtonsExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-hide-navigation-buttons.mpe")
}

internal val outlookTopActionBarExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-top-action-bar.mpe")
}

internal val outlookEmailPrintingExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-email-printing.mpe")
}

internal val outlookSwipedNotificationsExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-swiped-notifications.mpe")
}

internal val outlookUnreadShortcutExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-unread-shortcut.mpe")
}

internal val outlookCustomThemeExtensionPatch = patch {
    dependsOn(sharedColorResourceTableExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-custom-theme.mpe")
}

internal val outlookLoadingIndicatorExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch, sharedLoadingIndicatorViewExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-loading-indicator.mpe")
}

internal val outlookSummarizeExtensionPatch = patch {
    dependsOn(outlookSettingsExtensionPatch, sharedDimensionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/outlook-summarize.mpe")
}

internal val outlookFloatingNavigationBarExtensionPatch = patch {
    dependsOn(
        outlookSettingsExtensionPatch,
        sharedGlassNavigationExtensionPatch,
        sharedGlassActionButtonExtensionPatch,
        sharedActivityCallbacksAdapterExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/outlook-floating-navigation-bar.mpe")
}
