/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.pcapdroid.misc.premium

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.removeFromParent

val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the firewall, malware detection and Pcapng format. Hides paid feature and donation links.",
) {
    compatibleWith(AppCompatibilities.PCAPDROID)

    execute {
        HasValidLicenseFingerprint.method.returnEarly(true)

        document("res/menu/about_menu.xml").use { document ->
            document.getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("android:id", "@id/paid_features")
                .setAttribute("android:visible", "false")
        }

        document("res/xml/root_preferences.xml").use { document ->
            val malwareDocsPreference = document.getElementsByTagName("Preference")
                .findElementByAttributeValueOrThrow("app:key", "malware_detection_docs")
            malwareDocsPreference.removeFromParent()
        }

        document("res/menu/nav_items.xml").use { document ->
            document.getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("android:id", "@id/action_donate")
                .setAttribute("android:visible", "false")
        }
    }
}
