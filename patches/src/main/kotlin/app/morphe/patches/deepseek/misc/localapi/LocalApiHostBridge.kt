/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.localapi

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.deepseek.misc.settings.ApplicationAttachFingerprint
import app.morphe.patches.deepseek.misc.settings.MmkvDefaultFingerprint
import app.morphe.patches.deepseek.shared.DEEPSEEK_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HOST_CALLS_CLASS = "Lapp/hxreborn/extension/deepseek/localapi/host/HostCalls;"

private const val HOST_FUNCTION_CLASS = "Lapp/hxreborn/extension/deepseek/localapi/host/HostFunction;"

private const val CHAT_LIST_FILTER = "Lapp/hxreborn/extension/deepseek/localapi/host/ChatListFilter;"

private const val LOCAL_API_ENTRY_CLASS = "Lapp/hxreborn/extension/deepseek/localapi/LocalApiEntry;"

private fun singleMethod(type: String, predicate: (Method) -> Boolean): String =
    descriptor(classDefBy(type).methods.single(predicate))

private fun singleGetter(type: String, returnType: String): String =
    singleMethod(type) { it.parameterTypes.isEmpty() && it.returnType == returnType }

private fun constructor(type: String, vararg parameters: String): String =
    singleMethod(type) { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == parameters.toList() }

private fun singleField(type: String, predicate: (Field) -> Boolean): String =
    descriptor(classDefBy(type).fields.single(predicate))

private fun singleFieldOfType(type: String, fieldType: String): String = singleField(type) { it.type == fieldType }

private fun hasFieldOfType(type: String, fieldType: String): Boolean =
    classDefByOrNull(type)?.fields?.any { it.type == fieldType } == true

private fun <T : Method> Iterable<T>.singleConstructor(reference: MethodReference): T =
    single { it.name == "<init>" && it.parameterTypes == reference.parameterTypes }

private fun fieldSetFromParameter(constructor: MethodReference, index: Int): FieldReference {
    val method = classDefBy(constructor.definingClass).methods.singleConstructor(constructor)
    val parameter = method.parameterRegisterNumber(index)
    val store = method.implementation!!.instructions.single {
        it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == parameter
    }
    return store.getReference<FieldReference>()!!
}

private fun readFieldOrNull(field: FieldReference) = """
    instance-of v0, p0, ${field.definingClass}
    if-eqz v0, :other_type
    check-cast p0, ${field.definingClass}
    iget-object p0, p0, ${descriptor(field)}
    return-object p0
    :other_type
    const/4 p0, 0x0
    return-object p0
"""

private fun switchKeyOf(method: Method, targetIndex: Int): Int {
    val instructions = method.implementation!!.instructions.toList()
    val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val switchIndex = instructions.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    val payloadAddress = addresses[switchIndex] + (instructions[switchIndex] as OffsetInstruction).codeOffset
    val payload = instructions[addresses.indexOf(payloadAddress)] as SwitchPayload
    return payload.switchElements.single { addresses[switchIndex] + it.offset == addresses[targetIndex] }.key
}

private class ScopeLookup(
    rootScope: MethodReference,
    private val reflection: FieldReference,
    private val classToKey: MethodReference,
    private val get: MethodReference,
) {
    val scopeType: String = rootScope.returnType

    val readRootScope = "invoke-static { p0 }, ${descriptor(rootScope)}"

    fun instance(type: String) = """
        sget-object v0, ${descriptor(reflection)}
        const-class v1, $type
        invoke-virtual { v0, v1 }, ${descriptor(classToKey)}
        move-result-object v0
        const/4 v1, 0x0
        invoke-virtual { p0, v0, v1, v1 }, ${descriptor(get)}
        move-result-object v0
        check-cast v0, $type
    """
}

private fun findScopeLookup(): ScopeLookup {
    val (rootScope, reflection, classToKey, get) = ScopeLookupFingerprint.instructionMatches
    return ScopeLookup(
        rootScope.methodReference,
        reflection.fieldReference,
        classToKey.methodReference,
        get.methodReference,
    )
}

private fun MutableClass.connectSession(scopes: ScopeLookup) {
    val (accountId, _) = AccountIdFingerprint.instructionMatches
    val accountIdField = accountId.fieldReference
    val accountManager = AccountManagerFingerprint.originalClassDef
    val sessionGetter = accountManager.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType.startsWith("L") &&
            hasFieldOfType(method.returnType, accountIdField.definingClass)
    }
    val session = sessionGetter.returnType

    replaceStub(
        "settings",
        1,
        """
            invoke-static { }, ${descriptor(MmkvDefaultFingerprint.originalMethod)}
            move-result-object v0
            return-object v0
        """,
    )
    replaceStub(
        "signedInSession",
        3,
        """
            ${scopes.readRootScope}
            move-result-object p0
            ${scopes.instance(accountManager.type)}
            invoke-virtual { v0 }, ${descriptor(sessionGetter)}
            move-result-object v0
            return-object v0
        """,
    )
    replaceStub(
        "accountId",
        1,
        """
            check-cast p0, $session
            iget-object p0, p0, ${singleFieldOfType(session, accountIdField.definingClass)}
            iget-object p0, p0, ${descriptor(accountIdField)}
            return-object p0
        """,
    )
    replaceStub(
        "scope",
        1,
        """
            check-cast p0, $session
            invoke-virtual { p0 }, ${singleGetter(session, scopes.scopeType)}
            move-result-object p0
            return-object p0
        """,
    )
}

private fun MutableClass.connectSuspendCalls(scopes: ScopeLookup, function: String, continuation: String) {
    val proofOfWork = ProofOfWorkFingerprint.originalMethod
    val deviceId = DeviceIdFingerprint.originalMethod
    val (_, pairConstructor) = ProofOfWorkFingerprint.instructionMatches
    val pair = pairConstructor.methodReference

    replaceStub(
        "runBlocking",
        1,
        """
            check-cast p0, $function
            invoke-static { p0 }, ${descriptor(RunBlockingFingerprint.originalMethod)}
            move-result-object p0
            return-object p0
        """,
    )
    mapOf("deviceId" to deviceId, "proofOfWork" to proofOfWork).forEach { (stub, method) ->
        replaceStub(
            stub,
            4,
            """
                check-cast p0, ${scopes.scopeType}
                check-cast p1, $continuation
                ${scopes.instance(method.definingClass)}
                invoke-virtual { v0, p1 }, ${descriptor(method)}
                move-result-object v0
                return-object v0
            """,
        )
    }
    replaceStub(
        "proofOfWorkHeader",
        1,
        """
            check-cast p0, ${pair.definingClass}
            iget-object p0, p0, ${descriptor(fieldSetFromParameter(pair, 0))}
            return-object p0
        """,
    )
}

private fun MutableClass.connectRequest(scopes: ScopeLookup, wrapperCall: MethodReference) {
    val (_, addHeader, _, setRequestTimeout, _) = CompletionRequestFingerprint.instructionMatches
    val (_, putAttribute, post, requestMethod, setPath) = RequestMethodAndUrlFingerprint.instructionMatches
    val (_, body, _, json) = RequestBodyFingerprint.instructionMatches
    val (_, timeoutCapability, setCapability) = RequestTimeoutFingerprint.instructionMatches
    val (_, unitClass, _, challengeAttempt) = ChallengeAttemptFingerprint.instructionMatches

    val (builder, function, continuation) = wrapperCall.parameterTypes.map(CharSequence::toString)
    val attributes = putAttribute.methodReference
    val urlSetter = setPath.methodReference
    val timeoutSetter = setRequestTimeout.methodReference
    val unit = unitClass.instruction.getReference<TypeReference>()!!.type
    val text = TextContentFingerprint.originalClassDef.type
    val contentType = json.fieldReference
    val statement = HttpStatementFingerprint.originalClassDef.type
    val executeStatement = singleMethod(statement) {
        it.parameterTypes.map(CharSequence::toString) == listOf(function, continuation)
    }
    val client = classDefBy(wrapperCall.definingClass).fields.single()
    val api = classDefBy(ProofOfWorkFingerprint.originalClassDef.type).methods.single { it.name == "<init>" }
        .parameterTypes.map(CharSequence::toString)
        .single { hasFieldOfType(it, wrapperCall.definingClass) }

    replaceStub(
        "client",
        3,
        """
            check-cast p0, ${scopes.scopeType}
            ${scopes.instance(api)}
            iget-object v0, v0, ${singleFieldOfType(api, wrapperCall.definingClass)}
            iget-object v0, v0, ${descriptor(client)}
            return-object v0
        """,
    )
    replaceStub(
        "postRequest",
        6,
        """
            new-instance v0, $builder
            invoke-direct { v0 }, ${constructor(builder)}
            sget-object v1, ${descriptor(post.fieldReference)}
            iput-object v1, v0, ${descriptor(requestMethod.fieldReference)}
            iget-object v1, v0, ${singleFieldOfType(builder, urlSetter.parameterTypes.first().toString())}
            invoke-static { v1, p0 }, ${descriptor(urlSetter)}
            new-instance v1, $text
            sget-object v2, ${descriptor(contentType)}
            invoke-direct { v1, p1, v2 }, ${constructor(text, "Ljava/lang/String;", contentType.type)}
            iput-object v1, v0, ${descriptor(body.fieldReference)}
            iget-object v1, v0, ${singleFieldOfType(builder, attributes.definingClass)}
            sget-object v2, ${descriptor(challengeAttempt.fieldReference)}
            sget-object v3, ${singleFieldOfType(unit, unit)}
            invoke-virtual { v1, v2, v3 }, ${descriptor(attributes)}
            new-instance v1, ${timeoutSetter.definingClass}
            invoke-direct { v1 }, ${constructor(timeoutSetter.definingClass)}
            const-wide v2, 0x7fffffffffffffffL
            invoke-static { v2, v3 }, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v2
            invoke-virtual { v1, v2 }, ${descriptor(timeoutSetter)}
            sget-object v2, ${descriptor(timeoutCapability.fieldReference)}
            invoke-virtual { v0, v2, v1 }, ${descriptor(setCapability.methodReference)}
            return-object v0
        """,
    )
    replaceStub(
        "addProofOfWork",
        3,
        """
            check-cast p0, $builder
            const-string v0, "$PROOF_OF_WORK_HEADER"
            invoke-static { p0, v0, p1 }, ${descriptor(addHeader.methodReference)}
            return-void
        """,
    )
    replaceStub(
        "execute",
        5,
        """
            check-cast p0, ${client.type}
            check-cast p1, $builder
            check-cast p2, $function
            check-cast p3, $continuation
            new-instance v0, $statement
            invoke-direct { v0, p1, p0 }, ${constructor(statement, builder, client.type)}
            invoke-virtual { v0, p2, p3 }, $executeStatement
            move-result-object v0
            return-object v0
        """,
    )
}

private fun MutableClass.connectResponse() {
    val response = HttpResponseFingerprint.originalClassDef.type
    val (_, _, statusGetter) = HttpResponseFingerprint.instructionMatches
    val status = statusGetter.methodReference
    val statusCode = singleField(status.returnType) { it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val (headersGetter, _, headerGetter) = ResponseHeaderFingerprint.instructionMatches
    val headers = headersGetter.methodReference
    val (_, channelCast) = ResponseStreamFingerprint.instructionMatches
    val channel = channelCast.instruction.getReference<TypeReference>()!!.type
    val stream = ResponseStreamFingerprint.originalClassDef.type
    val channelMode = switchKeyOf(ResponseStreamFingerprint.originalMethod, channelCast.index)
    val (_, refusedResponse) = HttpErrorFingerprint.instructionMatches

    replaceStub(
        "status",
        1,
        """
            check-cast p0, $response
            invoke-virtual { p0 }, ${descriptor(status)}
            move-result-object p0
            iget p0, p0, $statusCode
            return p0
        """,
    )
    replaceStub(
        "header",
        2,
        """
            check-cast p0, ${headers.definingClass}
            invoke-interface { p0 }, ${descriptor(headers)}
            move-result-object p0
            invoke-interface { p0, p1 }, ${descriptor(headerGetter.methodReference)}
            move-result-object p0
            return-object p0
        """,
    )
    replaceStub(
        "body",
        3,
        """
            check-cast p0, $response
            invoke-virtual { p0 }, ${singleGetter(response, channel)}
            move-result-object p0
            new-instance v0, $stream
            const/4 v1, $channelMode
            invoke-direct { v0, p0, v1 }, ${constructor(stream, "Ljava/lang/Object;", "B")}
            return-object v0
        """,
    )
    replaceStub("refusedResponse", 2, readFieldOrNull(refusedResponse.fieldReference))
}

private fun MutableClass.connectListedSession() {
    val (newSession) = ListedSessionFingerprint.instructionMatches
    replaceStub("listedSessionId", 2, readFieldOrNull(fieldSetFromParameter(newSession.methodReference, 1)))
}

private fun removeLocalApiChatsFromList() {
    val (newPage) = SessionPageFingerprint.instructionMatches
    val constructor = newPage.methodReference
    mutableClassDefBy(constructor.definingClass).methods.singleConstructor(constructor).apply {
        val sessions = parameterRegister(1)
        addInstructions(
            0,
            """
                invoke-static { $sessions }, $CHAT_LIST_FILTER->withoutLocalApiChats(Ljava/util/List;)Ljava/util/List;
                move-result-object $sessions
            """,
        )
    }
}

private fun implementHostFunction(function: String) {
    val invoke = classDefBy(function).methods.single { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
    val run = "$HOST_FUNCTION_CLASS->run(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
    mutableClassDefBy(HOST_FUNCTION_CLASS).addPatchInterface(
        function,
        invoke.name,
        """
            invoke-virtual { p0, p1, p2 }, $run
            move-result-object v0
            return-object v0
        """,
    )
}

private fun installAtAppStart() {
    val attach = ApplicationAttachFingerprint.method
    val initializeSettings = attach.indexOfFirstInstructionOrThrow {
        getReference<MethodReference>()?.let {
            it.definingClass == DEEPSEEK_SETTINGS_CLASS && it.name == "initialize"
        } == true
    }
    attach.addInstruction(
        initializeSettings + 1,
        "invoke-static { p0 }, $LOCAL_API_ENTRY_CLASS->install(Landroid/app/Application;)V",
    )
}

internal fun connectLocalApiToApp() {
    val (_, _, _, _, execute) = CompletionRequestFingerprint.instructionMatches
    val wrapperCall = execute.methodReference
    val (_, function, continuation) = wrapperCall.parameterTypes.map(CharSequence::toString)
    val scopes = findScopeLookup()
    mutableClassDefBy(HOST_CALLS_CLASS).apply {
        connectSession(scopes)
        connectSuspendCalls(scopes, function, continuation)
        connectRequest(scopes, wrapperCall)
        connectResponse()
        connectListedSession()
    }
    implementHostFunction(function)
    removeLocalApiChatsFromList()
    installAtAppStart()
}
