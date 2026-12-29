/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.homefeed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object HomeFeedAvailableFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("na_home_waterfall_feed_switch"),
)

internal object SearchSuggestionsRequestFingerprint : Fingerprint(
    definingClass = "Lcom/dubox/drive/home/homecard/viewmodel/HomeCardViewModel;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            parameters = listOf("I", "Lkotlin/jvm/functions/Function2;"),
            returnType = "V",
        ),
    ),
)
