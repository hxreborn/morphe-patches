/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addFieldReader
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.terabox.ads.HasPrivilegeFingerprint
import app.morphe.patches.terabox.misc.quality.unlockHdPlaybackPatch
import app.morphe.patches.terabox.misc.settings.PREMIUM_ENABLED
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.overrideWhenEnabled
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.teraboxSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.teraboxUnlockPremiumPlusExtensionPatch

private const val PREMIUM_PLUS_LEVEL = 2
private const val MAX_PLAYBACK_SPEED = 3.0
private const val DATA_SAVER_OPTION_CLASS = "Lapp/hxreborn/extension/terabox/premium/DataSaverOption;"
private const val SERVER_MEMBERSHIP_CLASS = "Lapp/hxreborn/extension/terabox/premium/TeraboxServerMembership;"

private val DATA_SAVER_LAYOUTS = listOf(
    "video_bottom_bar_resolution_b",
    "video_full_bar_resolution_b",
    "video_full_bar_resolution_c",
    "video_full_bar_resolution_drama",
)

private val hideDataSaverOptionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, teraboxSettingsExtensionPatch, teraboxUnlockPremiumPlusExtensionPatch)
    execute {
        DATA_SAVER_LAYOUTS.forEach { layout ->
            document("res/layout/$layout.xml").use { document ->
                val controller = document.createElement("app.hxreborn.extension.terabox.premium.DataSaverOption")
                controller.setAttribute("android:layout_width", "0dp")
                controller.setAttribute("android:layout_height", "0dp")
                document.documentElement.appendChild(controller)
            }
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock Premium Plus",
    description = "Unlocks HD, 3x speed and uploads, with HD up to original quality. " +
        "HD buffers faster over parallel connections.",
) {
    dependsOn(teraboxUnlockPremiumPlusExtensionPatch)
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch, unlockHdPlaybackPatch, hideDataSaverOptionPatch)

    execute {
        markPatchApplied("unlockPremium", unlockPremiumPatch)
        mutableClassDefBy(DATA_SAVER_OPTION_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("dataSaverRowId" to "video_rb_resolution_fluent_layout"),
        )
        val isVipGetter = VipInfoIsVipFingerprint.match()
        val vipInfo = isVipGetter.classDef.type
        val serverIsVip = isVipGetter.originalMethod.fieldRead()
        val serverVipLevel = VipInfoLevelFingerprint.originalMethod.fieldRead()
        val vipInfoClass = mutableClassDefBy(vipInfo)
        val readServerIsVip = vipInfoClass.addFieldReader(serverIsVip)
        val readServerVipLevel = vipInfoClass.addFieldReader(serverVipLevel)
        mutableClassDefBy(SERVER_MEMBERSHIP_CLASS).apply {
            replaceStub(
                "serverIsVip",
                1,
                """
                    check-cast p0, $vipInfo
                    invoke-virtual { p0 }, $readServerIsVip
                    move-result p0
                    return p0
                """,
            )
            replaceStub(
                "serverVipLevel",
                1,
                """
                    check-cast p0, $vipInfo
                    invoke-virtual { p0 }, $readServerVipLevel
                    move-result p0
                    return p0
                """,
            )
        }
        VipInfoIsVipFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(true) }
        VipInfoLevelFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(PREMIUM_PLUS_LEVEL) }
        VipInfoIdentityFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(PREMIUM_PLUS_LEVEL) }
        NamedPrivilegeCheckFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(true) }
        HasPrivilegeFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(true) }
        VideoUploadPremiumSwitchFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(false) }
        PlaybackSpeedFreeLimitFingerprint.method.overrideWhenEnabled(PREMIUM_ENABLED) { returnEarly(MAX_PLAYBACK_SPEED) }

        val currentVipInfo = CurrentVipInfoFingerprint.match()
        val vipManager = currentVipInfo.classDef
        val vipManagerInstance = vipManager.fields.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == vipManager.type
        }
        fun loadServerVipInfo(register: String = "v0") = """
            sget-object $register, ${descriptor(vipManagerInstance)}
            invoke-virtual { $register }, ${descriptor(currentVipInfo.method)}
            move-result-object $register
        """

        ReportedVipStatusFingerprint.method.addInstructions(
            0,
            """
                ${loadServerVipInfo()}
                invoke-static { v0 }, $SERVER_MEMBERSHIP_CLASS->isVip(Ljava/lang/Object;)Z
                move-result v0
                return v0
            """,
        )
        val vipTypeGetter = VipTypeQueryParameterFingerprint.match().instructionMatches
            .first { it.instruction.opcode == Opcode.INVOKE_STATIC }
            .instruction.getReference<MethodReference>()!!
        reportedVipTypeFingerprint(vipTypeGetter).method.addInstructions(
            0,
            """
                ${loadServerVipInfo()}
                invoke-static { v0 }, $SERVER_MEMBERSHIP_CLASS->vipType(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """,
        )

        fun downloadResolutionCall(register: String) = """
            ${loadServerVipInfo("t0")}
            invoke-static { t0, $register }, $SERVER_MEMBERSHIP_CLASS->downloadResolution(Ljava/lang/Object;I)I
            move-result $register
        """

        fun MutableMethod.replaceWithDownloadResolution(index: Int, register: String) =
            addInstructions(index, downloadResolutionCall(register))

        PlayerDownloadResolutionChoiceFingerprint.method.replaceWithDownloadResolution(0, "p1")
        FileDownloadResolutionChoiceFingerprint.let {
            val returnIndex = it.instructionMatches.last().index
            val selected = it.method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
            it.method.replaceWithDownloadResolution(returnIndex, "v$selected")
        }
        TransferRetryResolutionFingerprint.let {
            val insertIndex = it.instructionMatches.last().index
            val task = it.method.getInstruction<FiveRegisterInstruction>(insertIndex).registerD
            it.method.addInstructions(
                insertIndex,
                """
                    ${loadServerVipInfo("t0")}
                    invoke-static { t0, v$task }, $SERVER_MEMBERSHIP_CLASS->retryInDownloadableResolution(Ljava/lang/Object;Landroid/content/ContentValues;)V
                """,
            )
        }
        PaidContentResolutionFingerprint.let {
            val putIndex = it.instructionMatches.last().index
            val put = it.method.getInstruction<TwoRegisterInstruction>(putIndex)
            val resolution = "v${put.registerA}"
            it.method.addInstructions(
                putIndex + 1,
                downloadResolutionCall(resolution) + "iput $resolution, v${put.registerB}, ${put.getReference<FieldReference>()}",
            )
        }
    }
}

private fun Method.fieldRead(): FieldReference = implementation!!.instructions
    .filterIsInstance<ReferenceInstruction>()
    .single { it.reference is FieldReference }
    .reference as FieldReference
