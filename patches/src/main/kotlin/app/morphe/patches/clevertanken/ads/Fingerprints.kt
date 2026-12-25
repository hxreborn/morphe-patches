/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

private const val AD_AND_CAMPAIGN_HELPER = "Lde/mobilesoftwareag/clevertanken/tools/AdAndCampaignHelperKt;"
private const val ADS = "Lde/mobilesoftwareag/clevertanken/AdsKt;"
private const val SIDE_MENU_PACKAGE = "Lde/mobilesoftwareag/clevertanken/composables/sidemenu"
internal const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val STRINGS = "Lde/mobilesoftwareag/clevertanken/R\$string;"

internal object ShouldShowAdsFingerprint : Fingerprint(
    definingClass = AD_AND_CAMPAIGN_HELPER,
    name = "shouldShowAds",
    returnType = "Z",
    parameters = listOf("Landroid/app/Application;"),
)

internal object ShouldShowGlobalCampaignsFingerprint : Fingerprint(
    definingClass = AD_AND_CAMPAIGN_HELPER,
    name = "shouldShowGlobalCampaigns",
    returnType = "Z",
    parameters = listOf("Landroid/app/Application;"),
)

internal object AddSponsoredMapPinsFingerprint : Fingerprint(
    definingClass = "Lde/mobilesoftwareag/clevertanken/fragments/BaseMapFragment\$AddLocationsTask;",
    name = "addPOIs",
    returnType = "V",
    parameters = listOf(),
)

internal object InitAdsFingerprint : Fingerprint(
    definingClass = ADS,
    name = "initAds",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

internal object InitAdMobSdkFingerprint : Fingerprint(
    definingClass = ADS,
    name = "initAdmobSdk",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object ShowRatingDialogFingerprint : Fingerprint(
    definingClass = "Lde/mobilesoftwareag/clevertanken/dialogs/RateDialog\$Companion;",
    name = "showRatingDialog",
    returnType = "V",
)

internal object LoadRecommendedAppsFingerprint : Fingerprint(
    definingClass = "Lde/mobilesoftwareag/clevertanken/viewmodel/SideMenuViewModel;",
    name = "loadFeaturedApps",
    returnType = "Ljava/lang/Object;",
)

internal object RateAppRowFingerprint : Fingerprint(
    definingClass = "$SIDE_MENU_PACKAGE/SideMenuInfoComposableKt;",
    name = "SideMenuInfoComposable",
    filters = listOf(
        fieldAccess(definingClass = STRINGS, name = "rate"),
        methodCall(definingClass = "$SIDE_MENU_PACKAGE/SideMenuComponentsKt;", name = "InfoItem"),
    ),
)

internal object AdFreeButtonFingerprint : Fingerprint(
    definingClass = "$SIDE_MENU_PACKAGE/SideMenuBodyComposableKt;",
    name = "SideMenuBodyComposable",
    filters = listOf(
        fieldAccess(definingClass = STRINGS, name = "sidemenu_clever_tanken_without_ads_end"),
        methodCall(
            definingClass = "Lde/mobilesoftwareag/clevertanken/composables/base/ButtonsKt;",
            name = "CleverTankenActionButton-8164anY",
        ),
        methodCall(definingClass = "$SIDE_MENU_PACKAGE/AdFreeState;", name = "getHasAdFree"),
        methodCall(definingClass = COMPOSER, name = "startReplaceGroup"),
    ),
)
