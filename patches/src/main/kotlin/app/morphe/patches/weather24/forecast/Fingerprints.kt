/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.forecast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val DETAIL_VIEW_MODEL_CLASS =
    "Lcom/wetter/androidclient/content/locationdetail/list/LocationDetailViewModel;"
private const val DETAIL_SCREEN_STATE_CLASS =
    "Lcom/wetter/androidclient/content/locationdetail/list/uistate/LocationDetailScreenState;"
private const val FORECAST_PACKAGE = "Lcom/wetter/androidclient/content/locationoverview/forecast/newscreen"
private const val FORECAST_VIEW_MODEL_CLASS = "$FORECAST_PACKAGE/ForecastViewModel;"
internal const val DETAIL_LIST_CLASS = "Lcom/wetter/androidclient/content/locationdetail/LocationDetailType;"
internal const val DETAIL_TIMESTAMP_CLASS = "Lcom/wetter/shared/location/utils/LocationDetailTimestamp;"

internal object DetailViewModelConstructorFingerprint : Fingerprint(
    definingClass = DETAIL_VIEW_MODEL_CLASS,
    name = "<init>",
    filters = listOf(
        fieldAccess(
            definingClass = DETAIL_VIEW_MODEL_CLASS,
            type = "Landroid/content/SharedPreferences;",
            opcode = Opcode.IPUT_OBJECT,
        ),
    ),
)

internal object DetailTabTappedFingerprint : Fingerprint(
    definingClass = DETAIL_VIEW_MODEL_CLASS,
    parameters = listOf(DETAIL_LIST_CLASS),
    isStatic = false,
    filters = listOf(string("navigation_tap_forecast_details")),
)

internal object DetailPageSwipedFingerprint : Fingerprint(
    definingClass = DETAIL_VIEW_MODEL_CLASS,
    parameters = listOf(DETAIL_LIST_CLASS),
    isStatic = false,
    filters = listOf(string("navigation_swipe_forecast_details")),
)

internal object OpenedDetailListFingerprint : Fingerprint(
    returnType = DETAIL_SCREEN_STATE_CLASS,
    parameters = listOf(DETAIL_SCREEN_STATE_CLASS, DETAIL_TIMESTAMP_CLASS),
    isStatic = true,
    filters = listOf(methodCall(definingClass = DETAIL_SCREEN_STATE_CLASS, name = "copy\$default")),
)

internal object OpenDetailsFromLinkFingerprint : Fingerprint(
    definingClass = "Lcom/wetter/androidclient/content/favorites/FavoriteLoaderActivity;",
    filters = listOf(methodCall(name = "buildLocationDetailIntent")),
)

internal object StoreSkiAreasFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(FORECAST_VIEW_MODEL_CLASS, "Ljava/util/List;"),
    isStatic = true,
    filters = listOf(
        fieldAccess(
            definingClass = FORECAST_VIEW_MODEL_CLASS,
            name = "skiAreas",
            opcode = Opcode.IPUT_OBJECT,
        ),
    ),
)

internal object InfoItemsFingerprint : Fingerprint(
    definingClass = "$FORECAST_PACKAGE/mapper/CurrentWeatherToUiStateV2Kt;",
    returnType = "Lkotlin/Pair;",
    filters = listOf(
        methodCall(name = "take"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object VideoButtonFingerprint : Fingerprint(
    definingClass = "$FORECAST_PACKAGE/screen/ForecastQuickLinkItemKt;",
    name = "ForecastQuickLinkItem",
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "ic_play"),
        methodCall(name = "ForecastQuickLinkButton", location = MatchAfterWithin(4)),
    ),
)

internal object PollenCardFingerprint : Fingerprint(
    returnType = "$FORECAST_PACKAGE/uistate/ForecastPollenCardUiState;",
    parameters = listOf("Ljava/util/List;", "Ljava/util/List;", "Lcom/wetter/data/uimodel/Video;"),
    isStatic = true,
)
