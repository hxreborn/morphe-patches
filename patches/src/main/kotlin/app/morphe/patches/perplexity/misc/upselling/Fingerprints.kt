/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.misc.upselling

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object SignInFunnelUserDataToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("UserData(isNewUser=", ", forcePaywallAfterLogin="),
)

internal fun skipPaywallAfterSignInFingerprint(userDataType: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(userDataType, "Z"),
)

internal object HomeUpsellFetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("computer_setup_checklist_homepage_widget", "`setup_checklist` is missing for upsell "),
)

internal object UpgradePlanBannerToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("UpgradePlanBanner(logoFallback="),
)

internal object HomeStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("HomeState(userAvatarUrl="),
)

internal object UpgradePlanBannerFlagFingerprint : Fingerprint(
    classFingerprint = HomeStateToStringFingerprint,
    name = "<init>",
)

internal object ThreadUpsellMapperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf("RemoteUpsellInformation `title` is missing"),
)

internal object UpsellTypeEnumFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("UPGRADE_TO_PRO", "OPEN_SUBSCRIPTION_PROMO", "RUN_QUERY_IN_COMPUTER", "SHARE_LOCATION"),
)
