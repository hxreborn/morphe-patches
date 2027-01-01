/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.watchlist

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val WATCHLIST_PACKAGE = "Lcom/tradingview/tradingviewapp/watchlist/impl/module/symbols"
internal const val WATCHLIST_FRAGMENT = "$WATCHLIST_PACKAGE/view/WatchlistFragment;"
private const val WATCHLIST_FRAGMENT_NESTED_CLASS_PREFIX = "$WATCHLIST_PACKAGE/view/WatchlistFragment\$"
private const val WATCHLIST_CHIP = "$WATCHLIST_PACKAGE/view/WatchlistChip;"
private const val ADD_LIST_CHIP = "Lcom/tradingview/tradingviewapp/chips/Chip\$AddListChip;"

internal object PlanRestrictionsFingerprint : Fingerprint(
    definingClass = "$WATCHLIST_PACKAGE/presenter/WatchlistPresenter;",
    name = "updateUserRestrictingConditions",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(name = "isProUser", type = "Z", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object WatchlistChipsFingerprint : Fingerprint(
    definingClass = WATCHLIST_CHIP,
    name = "convert",
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(
        fieldAccess(definingClass = ADD_LIST_CHIP, name = "INSTANCE", opcode = Opcode.SGET_OBJECT),
        methodCall(
            name = "add",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Z",
            location = InstructionLocation.MatchAfterImmediately(),
        ),
    ),
)

internal object WatchlistCatalogCollectorFingerprint : Fingerprint(
    definingClass = WATCHLIST_FRAGMENT_NESTED_CLASS_PREFIX,
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = WATCHLIST_CHIP, name = "convert"),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(
            type = WATCHLIST_FRAGMENT,
            opcode = Opcode.IGET_OBJECT,
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        methodCall(name = "updateWatchlistChipAdapter"),
    ),
)

internal object ChipsEditableModeFingerprint : Fingerprint(
    definingClass = WATCHLIST_FRAGMENT,
    name = "setChipsEditableMode",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Z"),
)

internal object ChipsEditableModeAccessorFingerprint : Fingerprint(
    definingClass = WATCHLIST_FRAGMENT,
    isStatic = true,
    returnType = "V",
    parameters = listOf(WATCHLIST_FRAGMENT, "Z"),
    filters = listOf(
        methodCall(definingClass = WATCHLIST_FRAGMENT, name = "setChipsEditableMode"),
    ),
)
