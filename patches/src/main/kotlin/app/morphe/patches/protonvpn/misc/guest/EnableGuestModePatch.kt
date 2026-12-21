/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.guest

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnGuestModeExtensionPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.util.findElementByAttributeValueOrThrow

@Suppress("unused")
val enableGuestModePatch: Patch = patch(
    name = "Enable guest mode",
    description = "Adds Continue as guest to the welcome screen and the Android TV sign-in screen, and moves the human check puzzle piece with remote arrow keys.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, protonVpnGuestModeExtensionPatch)

    execute {
        markPatchApplied(VPN_SETTINGS_CLASS, "enableGuestMode", enableGuestModePatch)
        document("res/values/bools.xml").use { document ->
            document.getElementsByTagName("bool")
                .findElementByAttributeValueOrThrow("name", "core_feature_credential_less_enabled")
                .textContent = "true"
        }

        addTvGuestSignIn()
        addTvGuestButton()
        showOnlyGuestButtonOnTvWelcomeScreen()
        moveTvPuzzlePieceWithArrowKeys()
    }
}
