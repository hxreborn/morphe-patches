/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.autocontinue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.instanceOf
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object ChatViewModelFingerprint : Fingerprint(
    filters = listOf(string("chat_continue_click")),
)

internal object StreamRunnerFingerprint : Fingerprint(
    filters = listOf(string("sse_msg_status_updated")),
)

internal object StreamStartFingerprint : Fingerprint(
    classFingerprint = StreamRunnerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
)

internal object StopButtonFingerprint : Fingerprint(
    classFingerprint = ChatViewModelFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("stop_button_click")),
)

internal object StreamResultHandlerFingerprint : Fingerprint(
    classFingerprint = ChatViewModelFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L"),
    filters = listOf(instanceOf("Ljava/util/concurrent/CancellationException;")),
)
