/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonmail.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.protonmail.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.protonmail.misc.taphighlight.removeWebTapHighlightPatch
import app.morphe.patches.shared.misc.proton.PATCHES_MENU_CLASS
import app.morphe.patches.shared.misc.proton.SETTINGS_ROW_TITLE
import app.morphe.patches.shared.misc.proton.injectAppCompatDefaultNightMode
import app.morphe.patches.shared.misc.proton.injectBundleVersion
import app.morphe.patches.shared.misc.proton.literalWrittenTo
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.patchesSettingsActivityPatch
import app.morphe.patches.shared.misc.proton.showSettingsRows
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.protonAboutExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.patchesmenu.fillAboutInfo
import app.morphe.patches.shared.misc.extension.protonPatchApplicationExtensionPatch
import app.morphe.patches.shared.misc.extension.protonSettingsThemeExtensionPatch
import app.morphe.patches.shared.misc.extension.protonSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedProxyHandlerExtensionPatch

private const val HOST_ACTIVITY = "ch.protonmail.android.feature.applicationlogs.ApplicationLogsActivity"
private const val SETTINGS_ITEM_NAME_FROM_END = 10
private const val SETTINGS_ITEM_ICON_FROM_END = 8
private const val SETTINGS_ITEM_BADGE_FROM_END = 5
private const val SETTINGS_ITEM_ON_CLICK_FROM_END = 4
private const val SETTINGS_ITEM_MIN_PARAMETERS = SETTINGS_ITEM_NAME_FROM_END

private fun MethodReference.registerOffsetOf(parameter: Int) =
    parameterTypes.take(parameter).sumOf { if (it == "J" || it == "D") 2 else 1 }

private fun MethodReference.parameterFromEnd(offset: Int) = parameterTypes.size - offset

private fun MutableMethod.settingsItemCalls() = instructions.withIndex().filter { (_, instruction) ->
    instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
        instruction.getReference<MethodReference>()?.let {
            it.returnType == "V" &&
                it.parameterTypes.size >= SETTINGS_ITEM_MIN_PARAMETERS &&
                it.parameterTypes[it.parameterFromEnd(SETTINGS_ITEM_NAME_FROM_END)] == "Ljava/lang/String;" &&
                it.parameterTypes[it.parameterFromEnd(SETTINGS_ITEM_ICON_FROM_END)] == "I" &&
                it.parameterTypes.takeLast(2).all { parameter -> parameter == "I" }
        } == true
}

private fun BuilderInstruction.branchTargets() = when {
    opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH ->
        ((this as BuilderOffsetInstruction).target.location.instruction as BuilderSwitchPayload)
            .switchElements.map { it.target.location.index }
    this is BuilderOffsetInstruction -> listOf(target.location.index)
    else -> emptyList()
}

internal val patchesSettingsPatch = patch {
    dependsOn(protonPatchApplicationExtensionPatch, protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch, sharedProxyHandlerExtensionPatch, protonAboutExtensionPatch)
    dependsOn(
        spoofSignaturePatch,
        patchesSettingsActivityPatch("@style/ProtonTheme.Mail", HOST_ACTIVITY, MAIL_SETTINGS_CLASS),
        removeWebTapHighlightPatch,
    )

    execute {
        injectBundleVersion()
        injectAppCompatDefaultNightMode()
        showSettingsRows("addAboutRows", "Lapp/hxreborn/extension/proton/about/AboutRows;")
        fillAboutInfo(AppCompatibilities.PROTON_MAIL, mailCatalog(), MAIL_CHANGELOG_SCOPES, MAIL_FAMILY_SCOPES)

        val iconId = resourceId(ResourceType.DRAWABLE, "ic_proton_wrench")

        with(MainSettingsItemsFingerprint.method) {
            val (foldersLabelsMatch) = MainSettingsItemsFingerprint.instructionMatches
            val items = settingsItemCalls()
            if (items.isEmpty()) {
                throw PatchException("No settings item call matches the expected parameter shape")
            }
            val foldersLabelsPosition = items.indexOfFirst { it.index > foldersLabelsMatch.index }
            if (foldersLabelsPosition < 0) {
                throw PatchException("No settings item call follows Folders and labels")
            }
            if (foldersLabelsPosition == 0) {
                throw PatchException("Folders and labels has no preceding settings item")
            }
            val (callIndex, settingsItemCall) = items[foldersLabelsPosition]
            val mailboxItemIndex = items[foldersLabelsPosition - 1].index

            val reference = settingsItemCall.getReference<MethodReference>()!!
            val first = (settingsItemCall as RegisterRangeInstruction).startRegister
            val last = first + settingsItemCall.registerCount - 1

            fun register(parameter: Int) = first + reference.registerOffsetOf(parameter)

            val nameParameter = reference.parameterFromEnd(SETTINGS_ITEM_NAME_FROM_END)
            val iconParameter = reference.parameterFromEnd(SETTINGS_ITEM_ICON_FROM_END)
            val badgeParameter = reference.parameterFromEnd(SETTINGS_ITEM_BADGE_FROM_END)
            val onClickParameter = reference.parameterFromEnd(SETTINGS_ITEM_ON_CLICK_FROM_END)
            literalWrittenTo(register(iconParameter), callIndex)
            if (literalWrittenTo(register(badgeParameter), callIndex) != 0L) {
                throw PatchException(
                    "Settings item template at instruction $callIndex has a nonzero badge " +
                        "parameter",
                )
            }

            val defaultArgumentsMask = literalWrittenTo(last, callIndex)
            val onClickType = reference.parameterTypes[onClickParameter].toString()

            val dividerReference = getInstruction<FiveRegisterInstruction>(
                indexOfFirstInstructionOrThrow(callIndex, Opcode.INVOKE_STATIC),
            ).getReference<MethodReference>()!!

            val anchorIndex = indexOfFirstInstructionOrThrow(mailboxItemIndex) {
                opcode == Opcode.INVOKE_STATIC &&
                    getReference<MethodReference>() == dividerReference
            }
            val dividerCall = getInstruction<FiveRegisterInstruction>(anchorIndex)

            val insertIndex = anchorIndex + 1
            val lastItemIndex = items.last().index
            for (index in 0 until insertIndex) {
                if (getInstruction<BuilderInstruction>(index).branchTargets().any { it in (insertIndex + 1)..lastItemIndex }) {
                    throw PatchException(
                        "Branch at instruction $index skips the insert point at $insertIndex, " +
                            "so the settings row would be conditional",
                    )
                }
            }

            addInstructions(
                insertIndex,
                """
                    const-class v${register(0)}, $onClickType
                    invoke-static/range { v${register(0)} .. v${register(0)} }, $PATCHES_MENU_CLASS->settingsRowOnClick(Ljava/lang/Class;)Ljava/lang/Object;
                    move-result-object v${register(onClickParameter)}
                    check-cast v${register(onClickParameter)}, $onClickType
                    const v${register(0)}, 0x0
                    const-string v${register(nameParameter)}, "$SETTINGS_ROW_TITLE"
                    const v${register(iconParameter)}, $iconId
                    const v${register(badgeParameter)}, 0x0
                    const v${last - 1}, 0x0
                    const v$last, $defaultArgumentsMask
                    invoke-static/range { v$first .. v$last }, ${descriptor(reference)}
                    invoke-static { v${dividerCall.registerC}, v${dividerCall.registerD} }, ${descriptor(dividerReference)}
                """,
            )
        }
    }
}
