/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.todaycards

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch

internal const val TODAY_CARDS_ORDER_CLASS =
    "Lcom/oneweather/remotelibrary/sources/firebase/models/TodayCardsOderMap;"

private val hiddenCards = linkedSetOf<String>()

internal fun hideTodayCards(vararg cardKeys: String) {
    hiddenCards += cardKeys
}

internal val hideTodayCardsPatch = patch {
    execute {
        hiddenCards.clear()
    }

    finalize {
        if (hiddenCards.isEmpty()) throw PatchException("No Today card registered to hide")

        val todayCards = classDefBy(TODAY_CARDS_ORDER_CLASS).instanceFields
            .singleOrNull { it.type == "Ljava/util/Map;" }
            ?: throw PatchException("$TODAY_CARDS_ORDER_CLASS has no card map field")

        val removals = hiddenCards.joinToString("\n") {
            """
                const-string v0, "$it"
                invoke-virtual { p0, v0 }, Ljava/util/LinkedHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
            """
        }

        TodayCardsFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $TODAY_CARDS_ORDER_CLASS->${todayCards.name}:Ljava/util/Map;
                new-instance p0, Ljava/util/LinkedHashMap;
                invoke-direct { p0, v0 }, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V
                $removals
                return-object p0
            """,
        )
    }
}
