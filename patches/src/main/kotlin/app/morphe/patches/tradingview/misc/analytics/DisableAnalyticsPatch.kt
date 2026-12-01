/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.extension.tradingviewDisableAnalyticsExtensionPatch
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val ANALYTICS_REQUEST_DESCRIPTOR = "Lapp/hxreborn/extension/tradingview/analytics/AnalyticsRequest;"
private const val WEB_VIEW_CLIENT_DESCRIPTOR = "Landroid/webkit/WebViewClient;"
private const val WEB_VIEW_DESCRIPTOR = "Landroid/webkit/WebView;"
private const val WEB_RESOURCE_REQUEST_DESCRIPTOR = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESOURCE_RESPONSE_DESCRIPTOR = "Landroid/webkit/WebResourceResponse;"
private const val INTERCEPT_REQUEST_METHOD = "shouldInterceptRequest"
private const val INTERCEPT_REQUEST_REGISTER_COUNT = 4
private val interceptRequestParameters = listOf(WEB_VIEW_DESCRIPTOR, WEB_RESOURCE_REQUEST_DESCRIPTOR)

private val advertisingIdPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Disables Firebase Analytics and Sessions, Snowplow, network telemetry and the advertising ID.",
) {
    dependsOn(
        tradingviewDisableAnalyticsExtensionPatch,
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableFirebaseSessionsPatch,
    )
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)
    execute {
        markPatchApplied("disableAnalytics", disableAnalyticsPatch)
        NetworkTelemetryInitializationFingerprint.method.returnEarly()
        SnowPlowTrackerInitializationFingerprint.method.returnEarly()
        AnalyticsServiceConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, Ljava/util/Collections;->emptySet()Ljava/util/Set;
                move-result-object p1
            """,
        )
        document("AndroidManifest.xml").use { manifest ->
            manifest.putApplicationMetaData("firebase_performance_collection_deactivated", "true")
            manifest.removeUsesPermissions(advertisingIdPermissions)
        }

        mutableClassDefBy(ChartWebViewClientFingerprint.match().classDef.type).apply {
            val interceptors = methods.filter {
                it.name == INTERCEPT_REQUEST_METHOD &&
                    it.returnType == WEB_RESOURCE_RESPONSE_DESCRIPTOR &&
                    it.parameterTypes.map(CharSequence::toString) == interceptRequestParameters &&
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.implementation != null
            }
            check(interceptors.size <= 1) { "Multiple WebView request interceptors found" }
            val interceptor = interceptors.firstOrNull()
            if (interceptor != null) {
                interceptor.prependAnalyticsInterceptor()
            } else {
                addMethod(
                    INTERCEPT_REQUEST_METHOD,
                    interceptRequestParameters,
                    WEB_RESOURCE_RESPONSE_DESCRIPTOR,
                    AccessFlags.PUBLIC.value,
                    INTERCEPT_REQUEST_REGISTER_COUNT,
                    """
                        invoke-static { p2 }, $ANALYTICS_REQUEST_DESCRIPTOR->intercept($WEB_RESOURCE_REQUEST_DESCRIPTOR)$WEB_RESOURCE_RESPONSE_DESCRIPTOR
                        move-result-object v0
                        if-eqz v0, :host
                        return-object v0
                        :host
                        invoke-super { p0, p1, p2 }, $WEB_VIEW_CLIENT_DESCRIPTOR->$INTERCEPT_REQUEST_METHOD($WEB_VIEW_DESCRIPTOR$WEB_RESOURCE_REQUEST_DESCRIPTOR)$WEB_RESOURCE_RESPONSE_DESCRIPTOR
                        move-result-object v0
                        return-object v0
                    """,
                )
            }
        }
    }
}

private fun MutableMethod.prependAnalyticsInterceptor() {
    val responseRegister = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
    addInstructionsWithLabels(
        0,
        """
            invoke-static { p2 }, $ANALYTICS_REQUEST_DESCRIPTOR->intercept($WEB_RESOURCE_REQUEST_DESCRIPTOR)$WEB_RESOURCE_RESPONSE_DESCRIPTOR
            move-result-object v$responseRegister
            if-eqz v$responseRegister, :host
            return-object v$responseRegister
        """,
        ExternalLabel("host", getInstruction(0)),
    )
}
