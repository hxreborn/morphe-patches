/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.localapi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val PROOF_OF_WORK_HEADER = "X-DS-PoW-Response"

private const val OBJECT = "Ljava/lang/Object;"

private const val STRING = "Ljava/lang/String;"

private const val LIST = "Ljava/util/List;"

private const val INTEGER = "Ljava/lang/Integer;"

private const val CHAT_SESSION_MODELS = "com.deepseek.chat.network.chat.model.chat_session"

private const val DEVICE_ID_WAIT_MS = 1000

private const val SCOPE_LOOKUP_WINDOW = 4

private const val ACCOUNT_ID_WINDOW = 2

internal object ScopeLookupFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/App;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/ComponentCallbacks;"),
            returnType = "L",
        ),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(SCOPE_LOOKUP_WINDOW)),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/Class;"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("L", "L", "L"),
            returnType = OBJECT,
            location = MatchAfterWithin(SCOPE_LOOKUP_WINDOW),
        ),
    ),
)

internal object AccountManagerFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(string("SettingsRefreshManager already initialized")),
)

internal object AccountIdFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = STRING),
        string("deepseek_chat_", location = MatchAfterWithin(ACCOUNT_ID_WINDOW)),
    ),
)

internal object CompletionRequestFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        string(PROOF_OF_WORK_HEADER),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", STRING, OBJECT),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
        literal(Long.MAX_VALUE),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("Ljava/lang/Long;"), returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("L", "L", "L"), returnType = OBJECT),
    ),
)

private fun putObjectCall(location: InstructionLocation = MatchAfterAnywhere()) = methodCall(
    opcode = Opcode.INVOKE_VIRTUAL,
    parameters = listOf("L", OBJECT),
    returnType = "V",
    location = location,
)

private fun setPathCall() =
    methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", STRING), returnType = "L")

internal object RequestMethodAndUrlFingerprint : Fingerprint(
    classFingerprint = CompletionRequestFingerprint,
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        putObjectCall(),
        putObjectCall(),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, location = MatchAfterImmediately()),
        setPathCall(),
    ),
)

internal object RequestBodyFingerprint : Fingerprint(
    classFingerprint = CompletionRequestFingerprint,
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        setPathCall(),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = OBJECT),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("L"), returnType = "V"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object RequestTimeoutFingerprint : Fingerprint(
    classFingerprint = CompletionRequestFingerprint,
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        literal(Long.MAX_VALUE),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        putObjectCall(MatchAfterImmediately()),
    ),
)

internal object ChallengeAttemptFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        string("ChallengePlugin"),
        opcode(Opcode.CONST_CLASS),
        string("ChallengeAttempt"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

internal object TextContentFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("TextContent[")),
)

internal object HttpStatementFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("HttpStatement[")),
)

internal object HttpResponseFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("HttpResponse["),
        string(", "),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = emptyList(),
            returnType = "L",
        ),
    ),
)

internal object ResponseHeaderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = STRING,
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = emptyList(), returnType = "L"),
        string("hwc-ray"),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf(STRING), returnType = STRING),
    ),
)

internal object HttpErrorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(string("Bad response: "), fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "this")),
)

private fun suspendFunctionType(): CharSequence {
    val (_, _, _, _, execute) = CompletionRequestFingerprint.instructionMatches
    return execute.methodReference.parameterTypes[1]
}

internal object RunBlockingFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = OBJECT,
    parameters = { listOf(suspendFunctionType()) },
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = { listOf("L", suspendFunctionType()) },
            returnType = OBJECT,
        ),
    ),
)

internal object ResponseStreamFingerprint : Fingerprint(
    superclass = "Ljava/io/InputStream;",
    name = "read",
    returnType = "I",
    parameters = listOf("[B", "I", "I"),
    filters = listOf(
        methodCall(reference = { RunBlockingFingerprint.originalMethod }),
        opcode(Opcode.CHECK_CAST, location = MatchBeforeAnywhere()),
    ),
)

private object ProofOfWorkClassFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(string("kv_settings_pow_prefetch_count")),
)

internal object ProofOfWorkFingerprint : Fingerprint(
    classFingerprint = ProofOfWorkClassFingerprint,
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(STRING), returnType = STRING),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", parameters = listOf(OBJECT, OBJECT)),
    ),
)

private object DeviceIdClassFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Lcom/ishumei/smantifraud/SmAntiFraud;",
            name = "registerServerIdCallback",
        ),
    ),
)

internal object DeviceIdFingerprint : Fingerprint(
    classFingerprint = DeviceIdClassFingerprint,
    returnType = OBJECT,
    parameters = listOf("L"),
    filters = listOf(literal(DEVICE_ID_WAIT_MS), checkCast(STRING)),
)

private object SessionPageSerializerFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(string("$CHAT_SESSION_MODELS.ChatSessionFetchPageResponseBizData")),
)

internal object SessionPageFingerprint : Fingerprint(
    classFingerprint = SessionPageSerializerFingerprint,
    returnType = OBJECT,
    parameters = listOf("L"),
    filters = listOf(methodCall(name = "<init>", parameters = listOf("I", LIST, "Z"), returnType = "V")),
)

private object ListedSessionSerializerFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(string("$CHAT_SESSION_MODELS.ServerChatSession")),
)

internal object ListedSessionFingerprint : Fingerprint(
    classFingerprint = ListedSessionSerializerFingerprint,
    returnType = OBJECT,
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf("I", STRING, STRING, INTEGER, INTEGER, "D", "D", STRING, "Z", STRING, "Z"),
            returnType = "V",
        ),
    ),
)
