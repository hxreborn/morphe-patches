/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val protonSettingsThemeExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, sharedNightModeExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-settings-theme.mpe")
}

internal val protonSettingsExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonSettingsThemeExtensionPatch, sharedProxyHandlerExtensionPatch, sharedPatchesMenuExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-settings.mpe")
}

internal val protonMaterialSwitchViewExtensionPatch = patch {
    dependsOn(protonSettingsThemeExtensionPatch, sharedProxyHandlerExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-material-switch-view.mpe")
}

internal val protonPatchApplicationExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch, sharedProxyHandlerExtensionPatch, sharedSignatureExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-patch-application.mpe")
}

internal val protonUpgradePromotionsExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-upgrade-promotions.mpe")
}

internal val protonUpgradePromotionRowsExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonUpgradePromotionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-upgrade-promotion-rows.mpe")
}

internal val protonAccentColorPickerExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-accent-color-picker.mpe")
}

internal val protonLoadingIndicatorExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, sharedLoadingIndicatorViewExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-loading-indicator.mpe")
}

internal val protonFloatingBarExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, sharedGlassNavigationExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-floatingbar.mpe")
}

internal val protonVpnFloatingNavigationBarExtensionPatch = patch {
    dependsOn(protonFloatingBarExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-floating-navigation-bar.mpe")
}

internal val protonLauncherIconExtensionPatch = patch {
    dependsOn(protonPatchApplicationExtensionPatch, protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-launcher-icon.mpe")
}

internal val protonUniffiCallsExtensionPatch = patch {
    dependsOn(sharedProxyHandlerExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-uniffi-calls.mpe")
}

internal val protonScheduledDeletionExtensionPatch = patch {
    dependsOn(protonPatchApplicationExtensionPatch, protonSettingsExtensionPatch, protonUniffiCallsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-scheduled-deletion.mpe")
}

internal val protonScheduledDeletionRowsExtensionPatch = patch {
    dependsOn(protonScheduledDeletionExtensionPatch, protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-scheduled-deletion-rows.mpe")
}

internal val protonSwipeToSwitchAccountsExtensionPatch = patch {
    dependsOn(protonPatchApplicationExtensionPatch, protonSettingsExtensionPatch, protonUniffiCallsExtensionPatch, sharedDimensionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-swipe-to-switch-accounts.mpe")
}

internal val protonAccountNotificationsExtensionPatch = patch {
    dependsOn(protonPatchApplicationExtensionPatch, protonSettingsExtensionPatch, protonUniffiCallsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-account-notifications.mpe")
}

internal val protonWebMaterialSwitchExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonSettingsThemeExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-web-material-switch.mpe")
}

internal val protonAmoledDarkThemeExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/proton-amoled-dark-theme.mpe")
}

internal val protonAuthenticatorSettingsExtensionPatch = patch {
    dependsOn(protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-authenticator-settings.mpe")
}

internal val protonM3ELoadingIndicatorExtensionPatch = patch {
    dependsOn(protonLoadingIndicatorExtensionPatch, protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-m3-e-loading-indicator.mpe")
}

internal val protonAutoDeleteBannerExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonPatchApplicationExtensionPatch, protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-auto-delete-banner.mpe")
}

internal val protonMailWebContentBackgroundExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, sharedStreamsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-mail-web-content-background.mpe")
}

internal val protonWebSettingsThemeExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-web-settings-theme.mpe")
}

internal val protonPassSettingsExtensionPatch = patch {
    dependsOn(protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch, sharedProxyHandlerExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-pass-settings.mpe")
}

internal val protonPassFloatingNavigationBarExtensionPatch = patch {
    dependsOn(protonFloatingBarExtensionPatch, sharedDimensionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-pass-floating-navigation-bar.mpe")
}

internal val protonUnlockConnectionPreferencesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/proton-unlock-connection-preferences.mpe")
}

internal val protonMembersExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/proton-members.mpe")
}

internal val protonFreeServerLocationsExtensionPatch = patch {
    dependsOn(protonMembersExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-free-server-locations.mpe")
}

internal val protonHideUpgradePromotionsExtensionPatch = patch {
    dependsOn(protonMembersExtensionPatch, protonSettingsExtensionPatch, protonUpgradePromotionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-hide-upgrade-promotions.mpe")
}

internal val protonMaterial3SwitchesExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonSettingsThemeExtensionPatch, sharedProxyHandlerExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-material-3-switches.mpe")
}

internal val protonVpnSettingsExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-settings.mpe")
}

internal val protonSplitTunnelingRulesExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-split-tunneling-rules.mpe")
}

internal val protonVpnConnectionExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/proton-vpn-connection.mpe")
}

internal val protonVpnSnapshotStatesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/proton-vpn-snapshot-states.mpe")
}

internal val protonPauseVpnExtensionPatch = patch {
    dependsOn(
        protonSettingsExtensionPatch,
        protonVpnSettingsExtensionPatch,
        protonVpnConnectionExtensionPatch,
        protonVpnSnapshotStatesExtensionPatch,
        sharedProxyHandlerExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/proton-pause-vpn.mpe")
}

internal val protonVpnDisconnectWarningExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch, protonVpnConnectionExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-disconnect-warning.mpe")
}

internal val protonVpnWifiConnectExtensionPatch = patch {
    dependsOn(
        protonSettingsExtensionPatch,
        protonVpnSettingsExtensionPatch,
        protonVpnConnectionExtensionPatch,
        sharedStreamsExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/proton-vpn-wifi-connect.mpe")
}

internal val protonVpnReconnectExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch, protonVpnConnectionExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-reconnect.mpe")
}

internal val protonVpnServerSortingExtensionPatch = patch {
    dependsOn(
        protonSettingsExtensionPatch,
        protonVpnSettingsExtensionPatch,
        protonVpnConnectionExtensionPatch,
        protonVpnSnapshotStatesExtensionPatch,
        sharedProxyHandlerExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/proton-vpn-server-sorting.mpe")
}

internal val protonVpnPromptsExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-prompts.mpe")
}

internal val protonVpnIpAddressExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-ip-address.mpe")
}

internal val protonVpnCountryExtensionPatch = patch {
    dependsOn(protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-country.mpe")
}

internal val protonVpnGuestModeExtensionPatch = patch {
    dependsOn(protonVpnSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/proton-vpn-guest-mode.mpe")
}
