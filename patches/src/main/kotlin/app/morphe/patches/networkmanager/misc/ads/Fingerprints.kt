/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkmanager.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object AdsRemovedOwnedFingerprint : Fingerprint(
    definingClass = "Lcom/eakteam/networkmanager/pro/activities/paneli_kryesor;",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/eakteam/networkmanager/pro/klasatpublike/MerrTeDhenatCore;",
            name = "merrBlerjenNon",
        ),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
    ),
)
