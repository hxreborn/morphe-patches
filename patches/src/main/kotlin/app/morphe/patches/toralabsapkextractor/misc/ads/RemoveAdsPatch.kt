/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.toralabsapkextractor.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.TORALABS_APK_EXTRACTOR)

    execute {
        HasActivePurchaseFingerprint.method.returnEarly(true)
    }
}
