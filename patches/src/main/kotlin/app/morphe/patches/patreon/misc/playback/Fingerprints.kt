/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.misc.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object OpenPostFromCardFingerprint : Fingerprint(
    isStatic = false,
    returnType = "L",
    parameters = listOf(
        "Lcom/patreon/android/database/model/ids/PostId;",
        "L",
        "L",
        "L",
        "Ljava/lang/String;",
        "Z",
    ),
)

internal object GoToNextItemFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Attempt to play next queued item with playableID "),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "this"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Lkotlin/Unit;"),
    ),
)

internal object GoToNextItemFunctionFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lcom/patreon/android/database/model/ids/PlayableId;", "Z", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Lkotlin/Unit;"),
        string("Attempt to play next queued item with playableID "),
    ),
)
