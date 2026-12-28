/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.todaycards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object VisibleTodayCardsFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/home/home_declutter/home/presentation/DeClutterHomeViewModel;",
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/oneweather/remotelibrary/sources/firebase/models/TodayCardsOderMap;",
            name = "getTodayCards",
        ),
        opcode(Opcode.RETURN_OBJECT),
    ),
)

internal object TodayCardsFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/remotelibrary/sources/firebase/models/TodayCardsOderMap;",
    name = "getTodayCards",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
)
