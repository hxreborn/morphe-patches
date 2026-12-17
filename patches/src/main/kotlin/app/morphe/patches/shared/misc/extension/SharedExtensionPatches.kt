/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.misc.patchesmenu.managerQueriesPatch


internal val sharedActivityCallbacksAdapterExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-activity-callbacks-adapter.mpe")
}

internal val sharedAdmobExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-admob.mpe")
}

internal val sharedSignInTokenExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-sign-in-token.mpe")
}

internal val sharedDimensionsExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-dimensions.mpe")
}

internal val sharedUnlockPremiumExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-unlock-premium.mpe")
}

internal val sharedGmsSignInExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-gms-sign-in.mpe")
}

internal val sharedInstalledCertificateExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-installed-certificate.mpe")
}

internal val sharedHostedComponentsExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-hosted-components.mpe")
}

internal val sharedProxyHandlerExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-proxy-handler.mpe")
}

internal val sharedLiappPackageFilterExtensionPatch = patch {
    dependsOn(sharedProxyHandlerExtensionPatch)
    extendWith("extensions/hxreborn/shared-liapp-package-filter.mpe")
}

internal val sharedColorResourceTableExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-color-resource-table.mpe")
}

internal val sharedNightModeExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-night-mode.mpe")
}

internal val sharedRevenuecatExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-revenuecat.mpe")
}

internal val sharedSecurityContextExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-security-context.mpe")
}

internal val sharedSignatureExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-signature.mpe")
}

internal val sharedStreamsExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-streams.mpe")
}

internal val sharedRemoveScreenshotRestrictionExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-remove-screenshot-restriction.mpe")
}

internal val sharedVersionCodeExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-version-code.mpe")
}

internal val sharedPatchesMenuLayoutExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-patches-menu-layout.mpe")
}

internal val sharedPatchesMenuExtensionPatch = patch {
    dependsOn(sharedPatchesMenuLayoutExtensionPatch, morpheLibraryCoreExtensionPatch, addResourcesPatch)
    extendWith("extensions/hxreborn/shared-patches-menu.mpe")
    execute {
        addAppResources("patchesmenu")
    }
}

internal val sharedLoadingIndicatorShapesExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-loading-indicator-shapes.mpe")
}

internal val sharedLoadingIndicatorViewExtensionPatch = patch {
    dependsOn(sharedLoadingIndicatorShapesExtensionPatch)
    extendWith("extensions/hxreborn/shared-loading-indicator-view.mpe")
}

internal val sharedPatchesAboutExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch, sharedLoadingIndicatorViewExtensionPatch, sharedStreamsExtensionPatch, managerQueriesPatch)
    extendWith("extensions/hxreborn/shared-patches-about.mpe")
}

internal val sharedDocumentPickerExtensionPatch = patch {
    extendWith("extensions/hxreborn/shared-document-picker.mpe")
}

internal val sharedPatchesSavedDataExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch, sharedDocumentPickerExtensionPatch)
    extendWith("extensions/hxreborn/shared-patches-saved-data.mpe")
}

internal val sharedGlassNavigationExtensionPatch = patch {
    dependsOn(sharedDimensionsExtensionPatch, sharedNightModeExtensionPatch, sharedPatchesMenuExtensionPatch)
    extendWith("extensions/hxreborn/shared-glass-navigation.mpe")
}

internal val sharedGlassActionButtonExtensionPatch = patch {
    dependsOn(sharedGlassNavigationExtensionPatch)
    extendWith("extensions/hxreborn/shared-glass-action-button.mpe")
}
