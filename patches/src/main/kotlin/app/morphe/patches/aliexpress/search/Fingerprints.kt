/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.aliexpress.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object HomeFloorListFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(
        methodCall(
            smali = "Lcom/taobao/android/ultron/datamodel/imp/ParseModule;->" +
                "getComponentPosition(Lcom/taobao/android/ultron/common/model/IDMComponent;)Ljava/lang/String;",
        ),
        string("header", location = MatchAfterWithin(2)),
    ),
)
