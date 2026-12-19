/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.shared

import com.android.tools.smali.dexlib2.iface.Method

internal const val MESSAGE_ENTITY = "Lcom/viber/voip/feature/model/main/message/MessageEntity;"
internal const val EDIT_INFO = "Lcom/viber/voip/flatbuffers/model/msginfo/Edit;"

private val DELETED_MESSAGE_HANDLER_PARAMETERS = listOf("J", "J", "Ljava/lang/String;", "Z")

internal fun hasDeletedMessageHandlerParameters(method: Method) =
    method.parameterTypes.map(CharSequence::toString).sorted() == DELETED_MESSAGE_HANDLER_PARAMETERS
