/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData

private val disableSdkCollectionPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("com.onesignal.PrivacyConsent", "ENABLE")
        }
    }
}

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Facebook and OneSignal from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.ALL_VIDEO_PLAYER)
    dependsOn(
        disableAnalyticsCollectionPatch,
        disableCrashlyticsCollectionPatch,
        disableSdkCollectionPatch,
    )

    execute {
        FacebookOpenConnectionFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/io/IOException;
                invoke-direct { v0 }, Ljava/io/IOException;-><init>()V
                throw v0
            """,
        )
    }
}
