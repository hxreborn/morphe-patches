/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal object ReceivePushMessageFingerprint : Fingerprint(
    definingClass = "Lcom/alibaba/aliexpresshd/TaobaoIntentService;",
    name = "onMessage",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/alibaba/aliexpresshd/notification/PushMessageExt;",
            name = "messageId",
            opcode = Opcode.IPUT_OBJECT,
        ),
    ),
)
