/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val MAIN_ACTIVITY = "Lcom/toralabs/apkextractor/activities/MainActivity;"
private const val STRING = "Ljava/lang/String;"
private const val STRING_BUILDER = "Ljava/lang/StringBuilder;"
private const val FILE_OUTPUT_STREAM = "Ljava/io/FileOutputStream;"
private const val APK_TYPE = "application/vnd.android.package-archive"
private const val SEND_ACTION = "android.intent.action.SEND"

private val openApkFilters = listOf(
    newInstance(FILE_INPUT_STREAM),
    methodCall(definingClass = FILE_INPUT_STREAM, name = "<init>", parameters = listOf(FILE)),
)

internal object OpenAppFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(STRING, "I", "Z"),
    filters = openApkFilters,
)

internal object OpenSelectedAppsFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onActionItemClicked",
    filters = openApkFilters,
)

internal object SaveAppFingerprint : Fingerprint(
    returnType = "V",
    isStatic = false,
    parameters = listOf(URI, STRING, FILE_INPUT_STREAM),
    filters = listOf(
        fieldAccess(type = CONTEXT, opcode = Opcode.IGET_OBJECT),
        string(APK_TYPE),
        fieldAccess(type = URI, opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object SaveSelectedAppsFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(APK_TYPE),
    filters = listOf(
        methodCall(definingClass = STRING_BUILDER, name = "append", parameters = listOf("I")),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(CONTEXT, URI)),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(STRING, STRING)),
        methodCall(definingClass = "Ljava/io/InputStream;", name = "read"),
        methodCall(definingClass = FILE_OUTPUT_STREAM, name = "close"),
    ),
)

internal object ShareSavedAppFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(SEND_ACTION),
        string(APK_TYPE),
        fieldAccess(type = URI, opcode = Opcode.IGET_OBJECT),
    ),
)

internal object ShowSaveResultFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
        string(SEND_ACTION),
        string(APK_TYPE),
        fieldAccess(type = URI, opcode = Opcode.IGET_OBJECT),
    ),
)
