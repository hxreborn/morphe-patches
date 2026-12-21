/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.neetprep.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData

private const val SENTRY_AUTO_INIT = "io.sentry.auto-init"

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Sentry, Microsoft Clarity, CleverTap, Firebase Analytics and Crashlytics from " +
        "collecting usage data, screenshots and crash reports.",
) {
    compatibleWith(AppCompatibilities.NEETPREP)

    dependsOn(
        disableAnalyticsCollectionPatch,
        disableCrashlyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData(SENTRY_AUTO_INIT, "false")
        }

        ConfigureCrashReportingFingerprint.method.returnEarly()
        ClarityInitializeFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return-object p0
            """,
        )
        CrashlyticsEnqueueReportFingerprint.method.addInstructions(0,
            """
                const/4 p0, 0x0
                invoke-static {p0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                move-result-object p0
                return-object p0
            """,
        )
        CrashlyticsLoadSettingsFingerprint.method.addInstructions(0,
            """
                const/4 p0, 0x0
                invoke-static {p0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                move-result-object p0
                return-object p0
            """,
        )
        CleverTapShouldDropEventFingerprint.method.returnEarly(true)
    }
}
