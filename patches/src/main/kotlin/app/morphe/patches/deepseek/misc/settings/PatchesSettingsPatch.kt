/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.all.misc.resources.localesDeepSeek
import app.morphe.patches.all.misc.resources.setAddResourceLocale
import app.morphe.patches.deepseek.shared.DEEPSEEK_SETTINGS_CLASS
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.proton.indexOfLastWriteOrNull
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACTIVITY = "app.hxreborn.extension.deepseek.settings.PatchesSettingsActivity"

private const val SETTINGS = "Lapp/hxreborn/extension/deepseek/settings/"

private const val SETTINGS_ROW_METHOD = "hxPatchesRow"

private const val HOST_ACTIVITY = "com.deepseek.chat.ui.pages.table.TablePreviewActivity"

private const val SETTING_ITEM_PARAMETER_COUNT = 13

private const val SETTING_ITEM_COLOR_INDEX = 4

private const val SETTING_ITEM_ONCLICK_INDEX = 1

private const val SETTING_ITEM_ICON_LAMBDA_INDEX = 5

private const val SETTING_ITEM_TITLE_LAMBDA_INDEX = 9

private const val SETTING_ITEM_TRAILING_INDEX = 7

private const val SETTING_ITEM_SIZE_INDEX = 8

private const val SETTING_ITEM_COMPOSER_INDEX = 10

private const val SETTINGS_PAGE_FLAG_INDEX = 1

private const val ROW_DEFAULTS_MASK = "0x15d"

private const val TEXT_DEFAULTS_MASK = "0x3fffe"

private const val ICON_CHANGED_MASK = "0x38"

private const val ICON_DEFAULTS_MASK = "0xc"

private val settingsHostActivity = ComponentHost(
    "activity",
    HOST_ACTIVITY,
    mapOf(
        "theme" to "@style/Theme.DeepSeek",
        "windowSoftInputMode" to "adjustResize",
        "configChanges" to
            "density|fontScale|keyboardHidden|orientation|screenLayout|screenSize|smallestScreenSize|uiMode",
    ),
)

private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

private fun addHostLabelTranslations() {
    localesDeepSeek.filterNot { it.isDefaultLocale() }.forEach { locale ->
        val folder = locale.getSrcLocaleFolderName()
        val labels = requireNotNull(inputStreamFromBundledResource("deepseek", "$folder/strings.xml"))
        resourceXml("res/$folder/strings.xml", copy = false).use { strings ->
            labels.use { readXml(it) }.use { source ->
                source.root.children.forEach { strings.root.appendCopy(it) }
            }
        }
    }
}

internal val patchesSettingsPatch = patch {
    dependsOn(
        removePairipProtectionPatch,
        deepseekSettingsExtensionPatch,
        hostedComponents.patch,
        sharedPatchesAboutExtensionPatch,
    )
    dependsOn(
        patch {
            dependsOn(addResourcesPatch)
            execute {
                setAddResourceLocale(localesDeepSeek)
                addAppResources("deepseek")
                addHostLabelTranslations()
                copyResources(
                    "deepseek",
                    ResourceGroup(
                        "drawable",
                        "hx_deepseek_ic_patches.xml",
                        "hx_deepseek_ic_arrow_back.xml",
                        "hx_deepseek_ic_backup.xml",
                        "hx_deepseek_ic_chat.xml",
                        "hx_deepseek_ic_chat_off.xml",
                        "hx_deepseek_ic_code.xml",
                        "hx_deepseek_ic_attachment_off.xml",
                        "hx_deepseek_ic_continue.xml",
                        "hx_deepseek_ic_accounts.xml",
                        "hx_deepseek_ic_account_add.xml",
                        "hx_deepseek_ic_account_current.xml",
                        "hx_deepseek_ic_account_remove.xml",
                        "hx_deepseek_ic_avatar.xml",
                        "hx_deepseek_ic_image.xml",
                        "hx_deepseek_ic_image_off.xml",
                        "hx_deepseek_ic_restart_alt.xml",
                        "hx_deepseek_ic_shield.xml",
                        "hx_deepseek_ic_update.xml",
                        "hx_deepseek_ic_visibility_off.xml",
                        "hx_deepseek_ic_dark_mode.xml",
                        "hx_deepseek_ic_greeting.xml",
                        "hx_deepseek_ic_storage.xml",
                        "hx_deepseek_ic_palette.xml",
                        "hx_deepseek_ic_training_off.xml",
                        "hx_deepseek_ic_login_button.xml",
                        "hx_deepseek_ic_touch.xml",
                        "hx_deepseek_ic_timer.xml",
                        "hx_deepseek_ic_mic_off.xml",
                        "hx_deepseek_ic_graphic_eq.xml",
                        "hx_deepseek_ic_text_file.xml",
                        "hx_deepseek_ic_copy_markdown.xml",
                        "hx_deepseek_ic_stats.xml",
                        "hx_deepseek_ic_bubble_color.xml",
                        "hx_deepseek_ic_pause_circle.xml",
                        "hx_deepseek_ic_swipe.xml",
                        "hx_deepseek_ic_swipe_up.xml",
                        "hx_deepseek_ic_apps.xml",
                        "hx_deepseek_ic_whale_spin.xml",
                        "hx_deepseek_ic_speed.xml",
                        "hx_deepseek_ic_message_details.xml",
                        "hx_deepseek_ic_copy_reasoning.xml",
                        "hx_deepseek_ic_save_markdown.xml",
                        "hx_deepseek_ic_wallpaper.xml",
                        "hx_deepseek_ic_opacity.xml",
                        "hx_deepseek_ic_fit.xml",
                        "hx_deepseek_ic_select_text.xml",
                        "hx_deepseek_ic_selection_style.xml",
                        "hx_deepseek_ic_dollar.xml",
                        "hx_deepseek_ic_html_code.xml",
                        "hx_deepseek_ic_search.xml",
                        "hx_deepseek_ic_search_add.xml",
                        "hx_deepseek_ic_waves.xml",
                        "hx_deepseek_ic_emoji_rain.xml",
                        "hx_deepseek_ic_message_limits.xml",
                        "hx_deepseek_ic_models.xml",
                        "hx_deepseek_ic_file_types.xml",
                        "hx_deepseek_ic_file_count.xml",
                        "hx_deepseek_ic_notifications.xml",
                    ),
                )
            }
        },
    )

    execute {
        addAboutRow(*AppCompatibilities.DEEPSEEK_APPS)
        mutableClassDefBy("${SETTINGS}MenuPalette;").replaceResourceIdStubs(
            ResourceType.COLOR,
            mapOf("accentColorId" to "primary"),
        )
        hostedComponents.host(ACTIVITY, settingsHostActivity)
        val (superCall) = ApplicationAttachFingerprint.instructionMatches
        ApplicationAttachFingerprint.method.addInstruction(
            superCall.index + 1,
            "invoke-static { p0 }, $DEEPSEEK_SETTINGS_CLASS->initialize(Landroid/content/Context;)V",
        )
        mutableClassDefBy("${SETTINGS}HostTheme;").replaceStub(
            "store",
            1,
            """
                invoke-static { }, ${descriptor(MmkvDefaultFingerprint.originalMethod)}
                move-result-object v0
                return-object v0
            """,
        )
        addSettingsEntry()
    }
}

private fun abstractMethodName(type: String) =
    classDefBy(type).methods.single { AccessFlags.ABSTRACT.isSet(it.accessFlags) }.name

private fun fontSizeCallIndex(page: MutableMethod, settingItem: Method): Int {
    val flagRegister = checkNotNull(page.implementation).registerCount -
        page.numberOfParameterRegisters + page.parameterPosition(SETTINGS_PAGE_FLAG_INDEX)
    val guards = page.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IF_EQZ && (instruction as OneRegisterInstruction).registerA == flagRegister
    }
    val guard = guards.singleOrNull()
        ?: throw PatchException("Settings page has ${guards.size} visibility guards on its first flag, expected 1")
    val settingItemDescriptor = descriptor(settingItem)
    return (guard.index - 1 downTo 0).firstOrNull { index ->
        val instruction = page.getInstruction(index)
        instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
            instruction.getReference<MethodReference>()?.let(::descriptor) == settingItemDescriptor
    } ?: throw PatchException("Settings page has no SettingItem call before its visibility guard")
}

private fun trailingArrow(page: MutableMethod, callIndex: Int, register: Int): FieldReference {
    val write = page.indexOfLastWriteOrNull(register, callIndex)
        ?: throw PatchException("Nothing writes the trailing lambda register before the Font size row")
    val instruction = page.getInstruction(write)
    if (instruction.opcode != Opcode.SGET_OBJECT) {
        throw PatchException("Trailing lambda of the Font size row is not a static field read")
    }
    return instruction.getReference<FieldReference>()!!
}

private fun addSettingsEntry() {
    val settingItem = SettingItemFingerprint.method
    val parameters = settingItem.parameterTypes.map(CharSequence::toString)
    if (parameters.size != SETTING_ITEM_PARAMETER_COUNT || parameters[SETTING_ITEM_COLOR_INDEX] != "J" ||
        parameters[SETTING_ITEM_SIZE_INDEX] != "F" ||
        parameters[SETTING_ITEM_TITLE_LAMBDA_INDEX] != parameters[SETTING_ITEM_ICON_LAMBDA_INDEX]
    ) {
        throw PatchException("SettingItem has unexpected parameters: $parameters")
    }
    val onClickType = parameters[SETTING_ITEM_ONCLICK_INDEX]
    val lambdaType = parameters[SETTING_ITEM_ICON_LAMBDA_INDEX]
    val composerType = parameters[SETTING_ITEM_COMPOSER_INDEX]

    val page = SettingsPageContentFingerprint.method
    val callIndex = fontSizeCallIndex(page, settingItem)
    val call = page.getInstruction<RegisterRangeInstruction>(callIndex)
    val composerRegister = call.startRegister + settingItem.parameterPosition(SETTING_ITEM_COMPOSER_INDEX)
    val trailing = trailingArrow(
        page,
        callIndex,
        call.startRegister + settingItem.parameterPosition(SETTING_ITEM_TRAILING_INDEX),
    )

    val (_, _, textCall) = FontSizeTitleFingerprint.match().instructionMatches
    val text = textCall.instruction.getReference<MethodReference>()!!
    mutableClassDefBy("${SETTINGS}PatchesRowTitle;").addPatchInterface(
        lambdaType,
        abstractMethodName(lambdaType),
        """
            check-cast p1, $composerType
            invoke-static { }, ${SETTINGS}PatchesRowTitle;->text()Ljava/lang/String;
            move-result-object v0
            const/4 v1, 0x0
            const-wide/16 v2, 0x0
            const/4 v4, 0x0
            const-wide/16 v5, 0x0
            const/4 v7, 0x0
            const-wide/16 v8, 0x0
            const/4 v10, 0x0
            const-wide/16 v11, 0x0
            const/4 v13, 0x0
            const/4 v14, 0x0
            const/4 v15, 0x0
            const/16 v16, 0x0
            const/16 v17, 0x0
            const/16 v18, 0x0
            move-object/from16 v19, p1
            const/16 v20, 0x0
            const/16 v21, 0x0
            const v22, $TEXT_DEFAULTS_MASK
            invoke-static/range { v0 .. v22 }, ${descriptor(text)}
            const/4 v0, 0x0
            return-object v0
        """,
    )

    val (_, iconLiteral, painterCall, iconCall) = FontSizeIconFingerprint.match().instructionMatches
    val hostIconId = (iconLiteral.instruction as WideLiteralInstruction).wideLiteral.toInt()
    val painter = painterCall.instruction.getReference<MethodReference>()!!
    val icon = iconCall.instruction.getReference<MethodReference>()!!
    mutableClassDefBy("${SETTINGS}PatchesRowIcon;").addPatchInterface(
        lambdaType,
        abstractMethodName(lambdaType),
        """
            check-cast p1, $composerType
            move-object/from16 v10, p1
            const v8, 0x${hostIconId.toString(16)}
            invoke-static { v8 }, ${SETTINGS}PatchesRowIcon;->resourceId(I)I
            move-result v8
            const/4 v9, 0x0
            invoke-static { v8, v9, v10 }, ${descriptor(painter)}
            move-result-object v0
            const/4 v1, 0x0
            const/4 v2, 0x0
            const-wide/16 v3, 0x0
            move-object v5, v10
            const/16 v6, $ICON_CHANGED_MASK
            const/16 v7, $ICON_DEFAULTS_MASK
            invoke-static/range { v0 .. v7 }, ${descriptor(icon)}
            const/4 v0, 0x0
            return-object v0
        """,
    )

    mutableClassDefBy("${SETTINGS}PatchesRowClick;").addPatchInterface(
        onClickType,
        abstractMethodName(onClickType),
        """
            invoke-static { }, ${SETTINGS}PatchesRowClick;->open()Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """,
    )

    val settingsRow = SettingsPageContentFingerprint.classDef.addMethod(
        name = SETTINGS_ROW_METHOD,
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = "V",
        parameters = listOf(composerType),
        smali = """
            const/4 v0, 0x0
            sget-object v1, ${SETTINGS}PatchesRowClick;->INSTANCE:${SETTINGS}PatchesRowClick;
            const/4 v2, 0x0
            const/4 v3, 0x0
            const-wide/16 v4, 0x0
            sget-object v6, ${SETTINGS}PatchesRowIcon;->INSTANCE:${SETTINGS}PatchesRowIcon;
            const/4 v7, 0x0
            sget-object v8, ${descriptor(trailing)}
            const/4 v9, 0x0
            sget-object v10, ${SETTINGS}PatchesRowTitle;->INSTANCE:${SETTINGS}PatchesRowTitle;
            move-object/from16 v11, p0
            const/4 v12, 0x0
            const/16 v13, $ROW_DEFAULTS_MASK
            invoke-static/range { v0 .. v13 }, ${descriptor(settingItem)}
            return-void
        """,
    )
    page.addInstruction(
        callIndex + 1,
        "invoke-static/range { v$composerRegister .. v$composerRegister }, ${descriptor(settingsRow)}",
    )
}
