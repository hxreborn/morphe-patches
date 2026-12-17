/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.expo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.util.findElementByAttributeValueOrThrow

private const val UPDATES_ENABLED = "expo.modules.updates.ENABLED"

internal val disableOtaUpdatesPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.getElementsByTagName("meta-data")
                .findElementByAttributeValueOrThrow("android:name", UPDATES_ENABLED)
                .setAttribute("android:value", "false")
        }
    }
}
