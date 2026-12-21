/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.todaycards

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode

internal fun hideTodayCards(vararg cardKeys: String) {
    val method = TodayCardsFingerprint.method
    val removals = cardKeys.joinToString("\n") {
        """
            const-string v0, "$it"
            invoke-virtual { p0, v0 }, Ljava/util/LinkedHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
        """
    }

    method.addInstructions(
        method.indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT),
        """
            new-instance p0, Ljava/util/LinkedHashMap;
            invoke-direct { p0, v0 }, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V
            $removals
            move-object v0, p0
        """,
    )
}
