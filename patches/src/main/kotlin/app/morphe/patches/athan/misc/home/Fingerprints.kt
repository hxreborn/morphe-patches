/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.athan.misc.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val HOME_ITEMS_ORDER = "Lcom/athan/compose/ui/model/HomeItemsOrder;"
internal const val HOME_ITEMS_CATEGORY = "Lcom/athan/compose/ui/models/HomeItemsCategory;"

internal object HomeItemsCategoryInitFingerprint : Fingerprint(
    definingClass = HOME_ITEMS_CATEGORY,
    name = "<clinit>",
    strings = listOf("SponsoredHomeCard"),
)

internal object HomeItemsOrderEntriesFingerprint : Fingerprint(
    definingClass = HOME_ITEMS_ORDER,
    name = "<clinit>",
    filters = listOf(
        fieldAccess(definingClass = HOME_ITEMS_ORDER, type = "[$HOME_ITEMS_ORDER", opcode = Opcode.SPUT_OBJECT),
        methodCall(definingClass = "Lkotlin/enums/EnumEntriesKt;", name = "enumEntries"),
    ),
)
