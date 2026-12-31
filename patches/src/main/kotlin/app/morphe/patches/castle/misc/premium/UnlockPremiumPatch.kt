/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.misc.premium

import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.castle.shared.DEVICE_GUID_CLASS
import app.morphe.patches.castle.shared.RETURN_BOXED_FALSE
import app.morphe.patches.castle.shared.classOf
import app.morphe.patches.castle.shared.method
import app.morphe.patches.castle.shared.nativeKeysField
import app.morphe.patches.castle.shared.observeResponseKey
import app.morphe.patches.castle.shared.retryCheck
import app.morphe.patches.castle.shared.useRegisteredGuid
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.baiduprotect.isBaiduProtectBuild
import app.morphe.patches.shared.misc.baiduprotect.unpackBaiduProtectPatch
import app.morphe.patches.shared.misc.extension.licenseFilesPatch
import app.morphe.patches.shared.misc.extension.openBundledResource
import app.morphe.patches.shared.misc.secshell.editSecShellPayload
import app.morphe.patches.shared.misc.secshell.secShellPayloadPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeader
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.function.Supplier

internal const val RECHARGE_COUNTDOWN_COLOR = "#F0D953"
private const val DOWNLOAD_PLAYLIST_TASK_CLASS = "Lcom/arialyy/aria/m3u8/M3U8InfoTask;"
internal const val PLAYLIST_HEADER_ERROR = "Input does not start with the #EXTM3U header."
private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/castle/"
private const val PREVIEW_PLAYLIST_CLASS = "${EXTENSION_PACKAGE}playlist/PreviewPlaylist;"
private const val FULL_HD_PLAYLIST_CLASS = "${EXTENSION_PACKAGE}playlist/FullHdPlaylist;"
internal const val GUID_GETTER_LOG = "getServiceOauthDeviceId Guid="
internal const val REQUEST_SIGNING_LOG = "differenceTime==="
internal const val RESPONSE_DECRYPT_LOG = "responseData==="
internal const val STRING_CLASS = "Ljava/lang/String;"
private const val MEDIA_TYPE_CLASS = "Lokhttp3/MediaType;"
private const val RESPONSE_BODY_COMPANION_CLASS = "Lokhttp3/ResponseBody${'$'}Companion;"
private const val REQUEST_CLASS = "Lokhttp3/Request;"
private const val RESPONSE_CLASS = "Lokhttp3/Response;"
private const val REAL_CHAIN_CLASS = "Lokhttp3/internal/http/RealInterceptorChain;"
internal const val CHAIN_CLASS = "Lokhttp3/Interceptor${'$'}Chain;"
private const val PHONE_CLIENT_TYPE = 1
private val EXTENSION_DEXES = listOf(
    "extensions/hxreborn/castle-device-guid.mpe",
    "extensions/hxreborn/castle-full-hd-playlist.mpe",
    "extensions/hxreborn/shared-streams.mpe",
)

private fun premiumVipInfo(vipInfoClass: String) = """
    new-instance v0, $vipInfoClass
    const-string v1, "4102358400000"
    const-string v2, "Premium"
    const/4 v3, 0x2
    invoke-static { v3 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v3
    const/4 v4, 0x0
    invoke-static { v4 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v4
    invoke-direct { v0, v1, v2, v3, v4 }, $vipInfoClass-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;)V
    return-object v0
"""

private const val REQUEST_HD_RESOLUTION = """
    invoke-static { p4 }, $FULL_HD_PLAYLIST_CLASS->resolution(Ljava/lang/Integer;)Ljava/lang/Integer;
    move-result-object p4
"""

private const val EXPAND_PREVIEW_PLAYLIST = """
    invoke-static { p1, p2 }, $PREVIEW_PLAYLIST_CLASS->expand(Landroid/net/Uri;Ljava/io/InputStream;)Ljava/io/InputStream;
    move-result-object p2
"""

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks member-only titles, shows the account as Premium and removes the premium bundle offer. " +
        "Requires a signed-in account.",
) {
    compatibleWith(AppCompatibilities.CASTLE)

    dependsOn(secShellPayloadPatch, unpackBaiduProtectPatch, licenseFilesPatch)

    extendWithAll {
        if (isBaiduProtectBuild) EXTENSION_DEXES.map { Supplier { openBundledResource(it) } } else emptyList()
    }

    execute {
        if (isBaiduProtectBuild) {
            VipInfosFingerprint.classDef.replaceMethod(
                VipInfosFingerprint.method,
                registers = 6,
                smali = premiumVipInfo(VipInfosFingerprint.method.returnType),
            )
            IsPreviewFingerprint.method.returnBoxedBooleanEarly(false)
            DeviceGuidFingerprint.method.useRegisteredGuid()
            ResponseDecryptFingerprint.method.observeDecryptedResponse()
            RequestSigningFingerprint.method.retrySignedRequests(nativeKeysField())
            RechargeCountdownFingerprint.classDef.methods.hideRechargeOffer()
            VideoBodyFingerprint.classDef.methods.filter { it.name == "<init>" }.requestHdResolution()
            PlaylistParserFingerprint.method.addInstructions(0, EXPAND_PREVIEW_PLAYLIST)
            mutableClassDefBy(DOWNLOAD_PLAYLIST_TASK_CLASS).methods.single { it.name == "handleConnect" }
                .expandDownloadedPlaylist()
            spoofCertificateHeader()
            return@execute
        }

        editSecShellPayload {
            val vipInfos = method(VipInfosFingerprint)
            replaceBody(vipInfos, registers = 6, smali = premiumVipInfo(vipInfos.returnType))
            replaceBody(method(IsPreviewFingerprint), registers = 2, smali = RETURN_BOXED_FALSE)
            methodsUsingString(GUID_GETTER_LOG)
                .single { it.parameterTypes.isEmpty() && it.returnType == STRING_CLASS }
                .useRegisteredGuid()
            methodUsingString(RESPONSE_DECRYPT_LOG, firstParameter = CHAIN_CLASS).observeDecryptedResponse()
            methodUsingString(REQUEST_SIGNING_LOG, firstParameter = CHAIN_CLASS).retrySignedRequests(nativeKeysField())
            methods(methodUsingString(RECHARGE_COUNTDOWN_COLOR).definingClass).hideRechargeOffer()
            methods(classOf(VideoBodyFingerprint), "<init>").requestHdResolution()
            val playlistParser = prependToMethodUsingString(
                PLAYLIST_HEADER_ERROR,
                firstParameter = "Landroid/net/Uri;",
                smali = EXPAND_PREVIEW_PLAYLIST,
            )
            addExtensionPackage(EXTENSION_PACKAGE, besideClass = playlistParser, extensionDexes = EXTENSION_DEXES)
            method(DOWNLOAD_PLAYLIST_TASK_CLASS, "handleConnect").expandDownloadedPlaylist()
            spoofCertificateHeader()
        }
    }
}

private fun MutableMethod.observeDecryptedResponse() {
    observeResponseKey()
    val bodyCreation = indexOfFirstInstructionOrThrow {
        getReference<MethodReference>()?.let {
            it.definingClass == RESPONSE_BODY_COMPANION_CLASS &&
                it.parameterTypes.map { type -> type.toString() }.toSet() == setOf(MEDIA_TYPE_CLASS, STRING_CLASS)
        } == true
    }
    val creation = getInstruction<FiveRegisterInstruction>(bodyCreation)
    val argumentRegisters = listOf(creation.registerC, creation.registerD, creation.registerE, creation.registerF)
    val receivers = if (creation.opcode == Opcode.INVOKE_STATIC) 0 else 1
    val parameters = (creation as ReferenceInstruction).reference.let { (it as MethodReference).parameterTypes }
    val json = argumentRegisters[receivers + parameters.indexOfFirst { it == STRING_CLASS }]
    addInstruction(bodyCreation, "invoke-static { v$json }, $DEVICE_GUID_CLASS->observeResponse($STRING_CLASS)V")
}

private fun MutableMethod.retrySignedRequests(nativeKeys: FieldReference) {
    val proceedCalls = findInstructionIndicesReversed(
        anyInstruction(
            methodCall(definingClass = REAL_CHAIN_CLASS, parameters = listOf(REQUEST_CLASS), returnType = RESPONSE_CLASS),
            methodCall(definingClass = CHAIN_CLASS, parameters = listOf(REQUEST_CLASS), returnType = RESPONSE_CLASS),
        ),
    )
    check(proceedCalls.isNotEmpty()) { "No proceed call in the request signer" }
    proceedCalls.forEach { index ->
        val call = getInstruction<FiveRegisterInstruction>(index)
        val response = getInstruction<OneRegisterInstruction>(index + 1).registerA
        check(getInstruction(index + 1).opcode == Opcode.MOVE_RESULT_OBJECT)
        val chain = getFreeRegisterProvider(index, 1, response, call.registerC, call.registerD)
            .getFreeRegister()
        addInstructions(
            index + 2,
            """
                ${retryCheck(response, PHONE_CLIENT_TYPE, nativeKeys)}
                if-eqz t0, :signed_once_$index
                new-instance t0, $definingClass
                invoke-direct { t0 }, $definingClass-><init>()V
                invoke-virtual { t0, v$chain }, $definingClass->$name($CHAIN_CLASS)$RESPONSE_CLASS
                move-result-object v$response
                :signed_once_$index
                nop
            """,
        )
        addInstruction(index, "move-object v$chain, v${call.registerC}")
    }
}

private fun Iterable<MutableMethod>.hideRechargeOffer() = single {
    it.returnType == "V" && it.parameterTypes.size == 2 && it.parameterTypes[1] == STRING_CLASS
}.returnEarly()

private fun Iterable<MutableMethod>.requestHdResolution() =
    filter { !AccessFlags.SYNTHETIC.isSet(it.accessFlags) && it.parameterTypes.getOrNull(3) == "Ljava/lang/Integer;" }
        .maxBy { it.parameterTypes.size }
        .addInstructions(0, REQUEST_HD_RESOLUTION)

private fun MutableMethod.expandDownloadedPlaylist() {
    val streamIndex = indexOfFirstInstructionOrThrow(
        methodCall(name = "convertInputStream", opcode = Opcode.INVOKE_STATIC),
    ) + 1
    val stream = getInstruction<OneRegisterInstruction>(streamIndex).registerA
    addInstructions(
        streamIndex + 1,
        """
            invoke-static { p1, v$stream }, $PREVIEW_PLAYLIST_CLASS->expand(Ljava/lang/String;Ljava/io/InputStream;)Ljava/io/InputStream;
            move-result-object v$stream
        """,
    )
}
