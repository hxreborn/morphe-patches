/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.rewards

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.misc.extension.aliexpressRewardsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val REWARD_REQUESTS_CLASS = "Lapp/hxreborn/extension/aliexpress/rewards/RewardRequests;"
private const val LAUNCH_REWARDS_CLASS = "Lapp/hxreborn/extension/aliexpress/rewards/LaunchRewards;"
private const val MTOP_RESPONSE_CLASS = "Lmtopsdk/mtop/domain/MtopResponse;"
private const val STRING = "Ljava/lang/String;"
private const val NEED_LOGIN_EXCEPTION_CLASS = "Lcom/aliexpress/common/apibase/exception/AeNeedLoginException;"
private const val RESULT_EXCEPTION_CLASS = "Lcom/aliexpress/common/apibase/exception/AeResultException;"
private val SCENE_CONSTRUCTOR_PARAMETERS = listOf(STRING, STRING, STRING, "Ljava/util/HashMap;", "Z")
private const val REQUEST_REGISTERS = 10
private const val GETTER_REGISTERS = 1
private const val EXCEPTION_FIELD_REGISTERS = 2

private val MethodReference.parameterTypeNames get() = parameterTypes.map(CharSequence::toString)

private fun <T> List<T>.singleInBridge(member: String, predicate: (T) -> Boolean): T {
    val matches = filter(predicate)
    return matches.singleOrNull()
        ?: throw PatchException("Expected one $member in the WindVane mtop bridge, found ${matches.size}")
}

internal fun runOnLaunch(stubName: String, rewardMethod: String) =
    mutableClassDefBy(LAUNCH_REWARDS_CLASS).replaceStub(
        stubName,
        0,
        """
            invoke-static { }, $rewardMethod
            return-void
        """.trimIndent(),
    )

internal val rewardRequestsPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch, spoofSignaturePatch)

    execute {
        val bridgeInstructions = MtopBridgeRequestFingerprint.method.instructions
        val methodCalls = bridgeInstructions.mapNotNull { it.getReference<MethodReference>() }
        val sceneConstructor = methodCalls.singleInBridge("scene constructor") {
            it.name == "<init>" && it.parameterTypeNames == SCENE_CONSTRUCTOR_PARAMETERS
        }
        val newInstanceTypes = methodCalls
            .filter { it.name == "<init>" && it.parameterTypes.isEmpty() }
            .map { it.definingClass }
            .toSet()
        val addHeader = methodCalls.singleInBridge("header builder method (String, String)") {
            it.definingClass in newInstanceTypes && it.parameterTypeNames == listOf(STRING, STRING)
        }
        val headerBuilder = addHeader.definingClass
        val buildHeaders = methodCalls.singleInBridge("header build method or constructor") {
            if (it.name == "<init>") {
                it.parameterTypeNames == listOf(headerBuilder)
            } else {
                it.definingClass == headerBuilder && it.parameterTypes.isEmpty()
            }
        }
        val (headersType, buildHeadersInstructions) = if (buildHeaders.name == "<init>") {
            buildHeaders.definingClass to """
                new-instance v2, ${buildHeaders.definingClass}
                invoke-direct { v2, v1 }, ${descriptor(buildHeaders)}
                move-object v1, v2
            """.trimIndent()
        } else {
            buildHeaders.returnType to """
                invoke-virtual { v1 }, ${descriptor(buildHeaders)}
                move-result-object v1
            """.trimIndent()
        }
        val fieldWrites = bridgeInstructions
            .filter { it.opcode == Opcode.IPUT_BOOLEAN || it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { it.getReference<FieldReference>() }
        val mteeHeaderFlag = fieldWrites.singleInBridge("mtee flag field") { it.type == "Z" }
        val sceneType = mteeHeaderFlag.definingClass
        val extraHeadersField = fieldWrites.singleInBridge("extra headers field") {
            it.definingClass == sceneType && it.type == headersType
        }
        listOf(
            NET_SCENE_CLASS to "request",
            NET_SCENE_CLASS to "getMtopResponse",
            MTOP_RESPONSE_CLASS to "getRetCode",
        ).forEach { (className, name) ->
            if (classDefBy(className).methods.none { it.name == name && it.parameterTypes.isEmpty() }) {
                throw PatchException("$className has no $name() method")
            }
        }
        val (_, languageAndCountry, _, currency) = CommonRequestParametersFingerprint.instructionMatches.map {
            it.instruction.getReference<MethodReference>()
        }

        with(mutableClassDefBy(REWARD_REQUESTS_CLASS)) {
            replaceStub(
                "send",
                REQUEST_REGISTERS,
                """
                    new-instance v0, $sceneType
                    move-object v1, p0
                    move-object v2, p1
                    const-string v3, "POST"
                    move-object v4, p2
                    const/4 v5, 0x1
                    invoke-direct/range { v0 .. v5 }, ${descriptor(sceneConstructor)}
                    iput-boolean v5, v0, ${descriptor(mteeHeaderFlag)}
                    if-eqz p3, :request_start
                    new-instance v1, $headerBuilder
                    invoke-direct { v1 }, $headerBuilder-><init>()V
                    const-string v2, "asac"
                    invoke-virtual { v1, v2, p3 }, ${descriptor(addHeader)}
                    $buildHeadersInstructions
                    iput-object v1, v0, ${descriptor(extraHeadersField)}
                    :request_start
                    invoke-virtual { v0 }, $NET_SCENE_CLASS->request()Ljava/lang/Object;
                    move-result-object v1
                    :request_end
                    .catch Ljava/lang/Exception; {:request_start .. :request_end} :request_failed
                    goto :read_return_code
                    :request_failed
                    move-exception v1
                    :read_return_code
                    invoke-virtual { v0 }, $NET_SCENE_CLASS->getMtopResponse()$MTOP_RESPONSE_CLASS
                    move-result-object v0
                    if-eqz v0, :finished
                    invoke-virtual { v0 }, $MTOP_RESPONSE_CLASS->getRetCode()$STRING
                    move-result-object v0
                    invoke-static { v0 }, $REWARD_REQUESTS_CLASS->stopWhenSessionRefused($STRING)V
                    :finished
                    return-object v1
                """.trimIndent(),
            )
            classDefBy(NEED_LOGIN_EXCEPTION_CLASS)
            replaceStub(
                "signInNeeded",
                GETTER_REGISTERS,
                """
                    instance-of v0, p0, $NEED_LOGIN_EXCEPTION_CLASS
                    return v0
                """.trimIndent(),
            )
            classDefBy(RESULT_EXCEPTION_CLASS)
            replaceStub(
                "serverErrorCode",
                EXCEPTION_FIELD_REGISTERS,
                """
                    instance-of v0, p0, $RESULT_EXCEPTION_CLASS
                    if-eqz v0, :other_failure
                    check-cast p0, $RESULT_EXCEPTION_CLASS
                    iget-object v0, p0, $RESULT_EXCEPTION_CLASS->serverErrorCode:$STRING
                    return-object v0
                    :other_failure
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
            mapOf("languageAndCountry" to languageAndCountry, "currency" to currency).forEach { (stubName, getter) ->
                replaceStub(
                    stubName,
                    GETTER_REGISTERS,
                    """
                        invoke-static { }, ${descriptor(getter ?: throw PatchException("No getter for $stubName"))}
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
            }
        }

        BaseActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { }, $LAUNCH_REWARDS_CLASS->runOnLaunch()V",
        )
    }
}
