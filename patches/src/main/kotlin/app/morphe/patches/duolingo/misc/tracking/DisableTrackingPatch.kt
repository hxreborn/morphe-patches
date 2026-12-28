/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions
import app.morphe.patches.shared.misc.smali.descriptor

private const val FACEBOOK_AUTO_INIT_FLAG = "com.facebook.sdk.AutoInitEnabled"

private val advertisingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val trackingManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use {
            it.removeUsesPermissions(advertisingPermissions)
            it.putApplicationMetaData(FACEBOOK_AUTO_INIT_FLAG, "false")
        }
    }
}

private fun MutableMethod.returnEarlyWhenTrackingDisabled(value: Boolean? = null) {
    val returnInstructions = when (value) {
        null -> "return-void"
        true -> "const/4 t0, 0x1\nreturn t0"
        false -> "const/4 t0, 0x0\nreturn t0"
    }
    addInstructions(
        0,
        """
            invoke-static { }, $PATCH_SETTINGS_CLASS->isTrackingDisabled()Z
            move-result t0
            if-eqz t0, :original
            $returnInstructions
        """,
        ExternalLabel("original", getInstruction(0)),
    )
}

private fun startFacebookWhenTrackingAllowed() {
    FacebookAutoInitEnabledFingerprint.method.apply {
        addInstructions(
            0,
            """
                invoke-static { }, $PATCH_SETTINGS_CLASS->isTrackingDisabled()Z
                move-result t0
                if-nez t0, :original
                const/4 t0, 0x1
                return t0
            """,
            ExternalLabel("original", getInstruction(0)),
        )
    }
}

private fun stopAnalyticsClientWhenTrackingDisabled() {
    val (superConstructor, _, stopFlagWrite) = AnalyticsClientConstructorFingerprint.instructionMatches
    AnalyticsClientConstructorFingerprint.method.addInstructions(
        superConstructor.index + 1,
        """
            invoke-static { }, $PATCH_SETTINGS_CLASS->isTrackingDisabled()Z
            move-result t0
            iput-boolean t0, p0, ${descriptor(stopFlagWrite.fieldReference)}
        """,
    )
}

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops analytics, crash reports and ad attribution. " +
        "Covers Adjust, Sentry, Firebase Analytics and Facebook, and removes the advertising ID and " +
        "install attribution permissions.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(
        disableLoginIntegrityPatch,
        patchesSettingsPatch,
        disableAnalyticsCollectionPatch,
        trackingManifestPatch,
    )

    execute {
        markPatchApplied("disableTracking", disableTrackingPatch)

        AdjustInstanceInitSdkFingerprint.method.returnEarlyWhenTrackingDisabled()
        SentryOptionsIsEnabledFingerprint.method.returnEarlyWhenTrackingDisabled(false)
        AnalyticsDeactivatedFingerprint.method.returnEarlyWhenTrackingDisabled(true)
        MeasurementReceiverFingerprint.method.returnEarlyWhenTrackingDisabled()
        MeasurementJobFingerprint.method.returnEarlyWhenTrackingDisabled(false)
        stopAnalyticsClientWhenTrackingDisabled()
        startFacebookWhenTrackingAllowed()
    }
}
