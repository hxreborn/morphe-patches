/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Blocks usage statistics sent to imo, AppsFlyer, Firebase and Facebook, and the advertising ID upload.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)
    dependsOn(disableAnalyticsCollectionPatch)

    execute {
        listOf(AppsFlyerStartFingerprint, AppsFlyerEventFingerprint).forEach { fingerprint ->
            fingerprint.matchAllMethodIndicesForEach { index -> replaceInstruction(index, "nop") }
        }
        FirebaseCollectionSettingFingerprint.method.returnEarly(false)
        MonitorEventFingerprint.method.apply {
            val callback = classDefBy(parameterTypes.last().toString()).methods.single {
                AccessFlags.ABSTRACT.isSet(it.accessFlags)
            }
            addInstructions(
                0,
                """
                    if-eqz p2, :done
                    new-instance v1, Lorg/json/JSONObject;
                    invoke-direct { v1 }, Lorg/json/JSONObject;-><init>()V
                    invoke-virtual { p2, v1 }, $callback
                    :done
                    return-void
                """,
            )
        }
        listOf(StatEventFingerprint, AdvertisingIdUploadFingerprint, CrashStatFingerprint).forEach {
            it.method.returnEarly()
        }
        StatTaskFingerprint.method.returnEarly(null)
        NetworkReportRateFingerprint.method.returnEarly("0")
    }
}
