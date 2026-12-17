/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.alerts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val KEYWORD_ALERT_CHANNEL_ID = "notification_channel_keyword_alert"
internal const val ALERTS_DATABASE_NAME = "pepper_room.db"
internal const val USER_DATABASE_NAME = "pepper_preferences.db"

private const val STRING = "Ljava/lang/String;"
private const val MAIN_ACTIVITY = "Lcom/pepper/apps/android/presentation/MainActivity;"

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

internal object MainActivityPrepareMenuFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onPrepareOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
)

internal object MainActivityCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityMenuSelectionFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onOptionsItemSelected",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)

internal object AlertsDatabaseNameFingerprint : Fingerprint(
    strings = listOf(ALERTS_DATABASE_NAME),
)

internal object UserDatabaseNameFingerprint : Fingerprint(
    strings = listOf(USER_DATABASE_NAME),
)

internal object KeywordAlertMutationFingerprint : Fingerprint(
    returnType = STRING,
    parameters = emptyList(),
    filters = listOf(string("mutation subscribeOrUpdateKeywordAlert(", StringComparisonType.STARTS_WITH)),
)

internal object KeywordAlertChannelFingerprint : Fingerprint(
    name = "invokeSuspend",
    strings = listOf(KEYWORD_ALERT_CHANNEL_ID, "notification_channel_conversation", "notification_channel_default"),
)
