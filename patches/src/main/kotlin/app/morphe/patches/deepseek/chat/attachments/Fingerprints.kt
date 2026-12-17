/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.attachments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patches.deepseek.shared.localTierRead
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val FILE_FEATURE_FIELD_WINDOW = 2

private val INSTANCE_FLAGS = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)

private fun intFieldWrite(location: InstructionLocation) =
    fieldAccess(opcode = Opcode.IPUT, type = "I", location = location)

private val INT_FIELD_WRITES = listOf(intFieldWrite(MatchAfterAnywhere())) +
    List(3) { intFieldWrite(MatchAfterWithin(FILE_FEATURE_FIELD_WINDOW)) }

internal val FileCountGetterFingerprint =
    localTierRead("max_input_file_count", "I", "I", emptyList(), INSTANCE_FLAGS)

internal val FileSizeGetterFingerprint =
    localTierRead("max_upload_file_size", "I", "I", emptyList(), INSTANCE_FLAGS)

internal object FileFeatureParsedConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("I", "I", "I", "I", "I", "Ljava/util/Set;", "Z", "Z", "Z"),
    filters = INT_FIELD_WRITES,
)

internal object FileFeatureDefaultConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ljava/util/HashSet;", "Z", "Z"),
    filters = INT_FIELD_WRITES,
)

internal object AttachmentSelectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("kv_remote_settings_support_chat_file_exts"),
        methodCall(definingClass = "Ljava/util/Set;", name = "contains", parameters = listOf("Ljava/lang/Object;")),
    ),
)
