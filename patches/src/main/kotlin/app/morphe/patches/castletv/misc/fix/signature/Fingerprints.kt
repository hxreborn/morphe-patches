/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castletv.misc.fix.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val REQUEST_SIGNING_LOG = "differenceTime==="
internal const val SECURITY_KEY_PREFERENCE = "server_security_key"
private const val GUID_PREFERENCE = "service_oauth_device_id"
internal const val STRING_CLASS = "Ljava/lang/String;"
internal const val SIGNATURE_CLASS = "Landroid/content/pm/Signature;"
internal const val CIPHER_CLASS = "Ljavax/crypto/Cipher;"

internal object SignatureDigestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = STRING_CLASS,
    parameters = listOf(SIGNATURE_CLASS, STRING_CLASS),
    filters = listOf(
        methodCall(definingClass = SIGNATURE_CLASS, name = "toByteArray"),
        methodCall(definingClass = "Ljava/security/MessageDigest;", name = "digest"),
    ),
    strings = listOf("error!"),
)

internal object RepositoryGuidFingerprint : Fingerprint(
    returnType = STRING_CLASS,
    parameters = listOf(),
    filters = listOf(
        string(GUID_PREFERENCE),
        string("getServiceOauthDeviceId Guid="),
    ),
)

internal object ApplicationGuidFingerprint : Fingerprint(
    definingClass = "Lcom/xunbai/daqiantvpro/app/DqApplication;",
    returnType = STRING_CLASS,
    parameters = listOf(),
    filters = listOf(string(GUID_PREFERENCE)),
)

internal object IsDeviceFlaggedFingerprint : Fingerprint(
    definingClass = "Lcom/xunbai/daqiantvpro/bean/respon/InitAinitBean;",
    name = "getInBlacklist",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(),
)

internal object RequestSigningFingerprint : Fingerprint(
    name = "intercept",
    filters = listOf(string(REQUEST_SIGNING_LOG)),
)

internal object ResponseBodyCreationFingerprint : Fingerprint(
    name = "intercept",
    filters = listOf(
        string(SECURITY_KEY_PREFERENCE),
        methodCall(definingClass = CIPHER_CLASS, name = "doFinal"),
        InstructionFilter { _, instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                instruction.getReference<MethodReference>()?.let { call ->
                    call.parameterTypes.size == 2 &&
                        call.parameterTypes.first() == STRING_CLASS &&
                        call.returnType.startsWith("L")
                } == true
        },
    ),
)
