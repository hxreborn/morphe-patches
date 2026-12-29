/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wattpad.misc.dashes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal val chapterUploadFingerprints = listOf(
    "uploadEditedPartToServer",
    "uploadNewPart",
    "uploadStory",
).map(::chapterUploadFingerprint)

private fun chapterUploadFingerprint(name: String) = Fingerprint(
    definingClass = "Lwp/wattpad/create/util/CreateApiCaller;",
    name = name,
    returnType = "Lorg/json/JSONObject;",
    filters = listOf(
        methodCall(definingClass = "Lwp/wattpad/util/FileUtils;", name = "getFileContents"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
