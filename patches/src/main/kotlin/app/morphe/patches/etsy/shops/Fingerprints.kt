/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.shops

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val COMPOSER_CLASS = "Landroidx/compose/runtime/Composer;"
internal const val FUNCTION0_CLASS = "Lkotlin/jvm/functions/Function0;"
internal const val COLLAGE_ICONS_CLASS = "Lcom/etsy/collage/assets/CollageIcons\$a;"
internal const val LISTING_FETCH_CLASS = "Lcom/etsy/android/lib/models/apiv3/listing/ListingFetch;"
private const val SHOP_CLASS = "Lcom/etsy/android/lib/models/apiv3/listing/Shop;"
private const val LISTING_CLASS = "Lcom/etsy/android/lib/models/apiv3/listing/Listing;"
private const val COLLAGE_LIST_PACKAGE = "Lcom/etsy/collagecompose/components/list"
private const val LISTING_ID_READ_WINDOW = 4

internal object ApplicationOnCreateFingerprint : Fingerprint(
    isStatic = false,
    definingClass = "Lcom/etsy/android/BOEApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

internal object ListingGridFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/ArrayList;"),
        opcode(Opcode.DIV_INT, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/etsy/android/ui/search/component/model/SearchStyle;",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object ListingTileFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("ListingUiModel(listingId="),
        string(", shopId="),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J", location = MatchAfterImmediately()),
    ),
)

private fun actionListItemCall(vararg slotsBeforeIcon: String) = methodCall(
    opcode = Opcode.INVOKE_STATIC_RANGE,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        FUNCTION0_CLASS,
        "Landroidx/compose/ui/Modifier;",
        "$COLLAGE_LIST_PACKAGE/ActionListItemState;",
        "$COLLAGE_LIST_PACKAGE/ListItemVariant;",
        "$COLLAGE_LIST_PACKAGE/ListItemDensity;",
        *slotsBeforeIcon,
        "L",
        COMPOSER_CLASS,
        "I",
        "I",
    ),
)

internal object ListingMenuFingerprint : Fingerprint(
    isStatic = false,
    name = "invoke",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "L"),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(definingClass = COMPOSER_CLASS, name = "startReplaceGroup", location = MatchAfterWithin(1)),
        resourceLiteral(ResourceType.STRING, "report_listing_item", location = MatchAfterImmediately()),
        methodCall(
            name = "<init>",
            parameters = listOf(FUNCTION0_CLASS, "Lkotlin/jvm/functions/Function1;", "L", "B"),
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(FUNCTION0_CLASS), returnType = "L"),
        methodCall(definingClass = COLLAGE_ICONS_CLASS, parameters = emptyList(), returnType = "L"),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", parameters = listOf("L")),
        anyInstruction(actionListItemCall(), actionListItemCall("Lkotlin/jvm/functions/Function2;")),
        methodCall(
            definingClass = COMPOSER_CLASS,
            parameters = emptyList(),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object IconByNameFingerprint : Fingerprint(
    definingClass = COLLAGE_ICONS_CLASS,
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("eye", "eyeoff"),
)

internal object ShopIdFingerprint : Fingerprint(
    definingClass = SHOP_CLASS,
    name = "getShopId",
    returnType = "Ljava/lang/Long;",
    parameters = emptyList(),
)

internal object ReportListingFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("ReportListing(listingUrl="),
)

internal object ListingTopBarFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = LISTING_FETCH_CLASS, returnType = SHOP_CLASS),
        methodCall(definingClass = LISTING_FETCH_CLASS, returnType = LISTING_CLASS),
        methodCall(
            definingClass = LISTING_CLASS,
            returnType = "J",
            location = MatchAfterWithin(1),
        ),
        methodCall(
            definingClass = { ReportListingFingerprint.originalClassDef.type },
            name = "<init>",
            location = MatchAfterWithin(LISTING_ID_READ_WINDOW),
        ),
    ),
)
