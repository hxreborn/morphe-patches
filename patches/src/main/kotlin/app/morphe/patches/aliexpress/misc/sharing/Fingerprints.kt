/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.sharing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val SHARE_MESSAGE = "Lcom/aliexpress/module/share/service/pojo/message/ShareMessage;"

internal object ApplySharedLinkFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("share content url = ")),
)

internal object ComposeShareTextFingerprint : Fingerprint(
    classFingerprint = ApplySharedLinkFingerprint,
    isStatic = true,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", SHARE_MESSAGE),
    filters = listOf(methodCall(definingClass = SHARE_MESSAGE, name = "getTitle")),
)
