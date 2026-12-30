/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.layout.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val showYouTabPatch = patch(
    name = "Show You tab",
    description = "Adds the You tab with your account, orders and messages to the bottom bar when you are signed in.",
    default = false,
) {
    compatibleWith(AppCompatibilities.ETSY)

    execute {
        YouTabEnabledFingerprint.method.returnEarly(true)
        if (OlderYouPageSettingsFingerprint.methodOrNull != null) {
            YouPageOpensInTabFingerprint.method.returnEarly(true)
        }
    }
}
