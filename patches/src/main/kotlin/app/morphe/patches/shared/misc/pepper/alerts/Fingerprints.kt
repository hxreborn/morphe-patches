/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.alerts

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val KEYWORD_ALERT_CHANNEL_ID = "notification_channel_keyword_alert"

private const val STRING = "Ljava/lang/String;"

internal fun Method.isNativeStringGetter() =
    AccessFlags.NATIVE.isSet(accessFlags) && returnType == STRING && parameterTypes.isEmpty()

internal object GuestRegistrationPromptFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "L",
        "Lcom/pepper/analytics/model/OcularContext;",
        STRING,
        "Z",
        STRING,
        "Landroid/os/Parcelable;",
        "Z",
    ),
    strings = listOf("UserRegistrationPromptBottomSheetFragment"),
)

internal object OAuthSigningFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf(
        "oauth_consumer_key",
        "oauth_signature_method",
        "oauth_timestamp",
        "oauth_nonce",
        "oauth_version",
        "oauth_token",
    ),
)

internal object CloudflareHeaderConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("native-lib"),
    custom = { _, classDef -> classDef.methods.any(Method::isNativeStringGetter) },
)

internal object KeywordAlertChannelFingerprint : Fingerprint(
    name = "invokeSuspend",
    strings = listOf(KEYWORD_ALERT_CHANNEL_ID, "notification_channel_conversation", "notification_channel_default"),
)
