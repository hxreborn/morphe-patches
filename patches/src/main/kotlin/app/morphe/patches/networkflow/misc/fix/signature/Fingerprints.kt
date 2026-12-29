/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.fix.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.networkflow.shared.APPLICATION_CLASS
import com.android.tools.smali.dexlib2.Opcode

private fun archiveSignatureListFingerprint(
    definingClass: String? = null,
    methodName: String? = null,
    returnType: String? = null,
    parameters: List<String>? = null,
) = Fingerprint(
    definingClass = definingClass,
    name = methodName,
    returnType = returnType,
    parameters = parameters,
    filters = listOf(
        opcode(Opcode.FILLED_NEW_ARRAY),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Ljava/util/ArrayList;", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Ljava/util/ArrayList;",
            name = "isEmpty",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object ArchiveCertificateCheckFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = APPLICATION_CLASS, parameters = emptyList(), returnType = "[B"),
        methodCall(definingClass = "Landroid/util/Base64;", name = "encodeToString"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ),
        methodCall(definingClass = "Ljava/lang/String;", name = "length", location = MatchAfterImmediately()),
    ),
)

internal object DeniedClassLookupFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = APPLICATION_CLASS, parameters = emptyList(), returnType = "I"),
        opcode(Opcode.AGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Class;", name = "forName", location = MatchAfterImmediately()),
    ),
)

internal object SignatureSpoofCheckFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/Class;", name = "getSuperclass"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(definingClass = "Landroid/content/pm/PackageInfo;", name = "CREATOR"),
    ),
)

internal val mainActivityArchiveSignatureFingerprint =
    archiveSignatureListFingerprint("Lcom/evozi/network/view/MainActivity;", "onCreate")

internal val networkServiceArchiveSignatureFingerprint =
    archiveSignatureListFingerprint("Lcom/evozi/network/service/NetworkService;", "onCreate")

internal val appFunctionArchiveSignatureFingerprint =
    archiveSignatureListFingerprint(returnType = "Z", parameters = emptyList())
