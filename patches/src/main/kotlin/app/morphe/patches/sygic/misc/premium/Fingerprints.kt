/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.sygic.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val LICENSE_CLASS = "Lcom/sygic/navi/licensing/LicenseManager\$License;"
internal const val PREMIUM_LICENSE_CLASS = "Lcom/sygic/navi/licensing/LicenseManager\$License\$Premium;"

internal object LicenseParserFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("com.sygic.aura_android"),
        methodCall(
            name = "<init>",
            parameters = listOf(LICENSE_CLASS, "Ljava/util/LinkedHashMap;"),
            returnType = "V",
        ),
    ),
)

internal object FeatureToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("Feature(type=")),
)

internal object FeatureIsValidFingerprint : Fingerprint(
    classFingerprint = FeatureToStringFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lorg/joda/time/base/BaseDateTime;", name = "<init>", parameters = emptyList()),
    ),
)

internal object PremiumLicenseConstructorFingerprint : Fingerprint(
    definingClass = PREMIUM_LICENSE_CLASS,
    name = "<init>",
    parameters = listOf("Z", "Ljava/lang/Long;"),
)

internal object GoogleAdsEligibilityFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("meetsConditions(): license is NOT Expired"),
)

internal object NewFeaturePromoSelectionFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("NewFeaturePromoManager", "promoted_new_feature_keys"),
)

internal object LifetimeBannerPaywallFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/sygic/navi/paywall/PaywallData;"),
    strings = listOf("Opening paywall for lifetime monetization banner with URI: "),
)

internal fun lifetimeBannerVisibilityStateConstructorFingerprint(stateClass: String) = Fingerprint(
    definingClass = stateClass,
    name = "<init>",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Ljava/lang/Boolean;",
            name = "TRUE",
            type = "Ljava/lang/Boolean;",
            opcode = Opcode.SGET_OBJECT,
        ),
    ),
)

internal object PromoWebViewActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/sygic/navi/productserver/webview/PromoWebViewActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sygic/kit/webview/WebViewActivity;",
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
            opcode = Opcode.INVOKE_SUPER,
        ),
        methodCall(
            definingClass = "Landroid/app/Activity;",
            name = "setResult",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)

internal object What3WordsInterceptorConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/what3words/androidwrapper/datasource/text/api/retrofit/What3WordsV3Interceptor;",
    name = "<init>",
    filters = listOf(
        fieldAccess(
            definingClass = "this",
            name = "userAgent",
            type = "Ljava/lang/String;",
            opcode = Opcode.IPUT_OBJECT,
        ),
    ),
)
