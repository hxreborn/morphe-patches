/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.manifest.addPrivateActivity
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.viberSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.all.misc.resources.localesBulgarianRussian
import app.morphe.patches.all.misc.resources.setAddResourceLocale
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS

private const val PATCHES_MENU = "Lapp/hxreborn/extension/viber/settings/PatchesMenu;"

private const val MORE_VIEW = "Lcom/viber/voip/user/more/MoreViewImpl;"

private const val MORE_FRAGMENT = "Lcom/viber/voip/user/more/MoreFragment;"

private const val PLUS_AD_ROW = "Lapp/hxreborn/extension/viber/settings/PlusAdRow;"

private const val SETTINGS_STYLE = "Lapp/hxreborn/extension/viber/settings/SettingsStyle;"

private const val ACTIVITY = "app.hxreborn.extension.viber.settings.PatchesSettingsActivity"

private const val ACTIVITY_THEME = "@style/Theme.Viber.NoActionBar"

private const val COMPONENT_FACTORY = "com.viber.voip.startup.appfactory.ViberAppComponentFactory"

private const val SETTINGS_HEADERS_ACTIVITY = "com.viber.voip.settings.ui.SettingsHeadersActivity"

private val settingsHostActivity = ComponentHost(
    "activity",
    "com.viber.voip.user.more.MoreActivity",
    mapOf("theme" to ACTIVITY_THEME, "windowSoftInputMode" to "adjustPan"),
)

private val hostedComponents = HostedComponents(COMPONENT_FACTORY)

internal val patchesSettingsPatch = patch {
    dependsOn(viberSettingsExtensionPatch, hostedComponents.patch, sharedPatchesAboutExtensionPatch)
    dependsOn(patch {
        dependsOn(addResourcesPatch)
        execute {
            setAddResourceLocale(localesBulgarianRussian)
            addAppResources("viber")
            document("res/values/ids.xml").use { document ->
                val id = document.createElement("item")
                id.setAttribute("type", "id")
                id.setAttribute("name", "hx_viber_patches")
                document.documentElement.appendChild(id)
            }
            document("res/values/strings.xml").use { document ->
                val title = document.createElement("string")
                title.setAttribute("name", "hx_viber_patches")
                title.textContent = "hxreborn patches"
                document.documentElement.appendChild(title)
            }
            val moreIcon = resourceFile("res/drawable/more_settings_icon.xml").readText()
                .replace("@drawable/ic_settings_white", "@drawable/hx_viber_ic_patches")
            resourceFile("res/drawable/hx_viber_more_patches.xml").writeText(moreIcon)
            document("res/xml/settings_general.xml").use { document ->
                val row = document.createElement("Preference")
                row.setAttribute("android:layout", "@layout/_ics_custom_preference_layout")
                row.setAttribute("android:title", "hxreborn patches")
                row.setAttribute("android:key", "hx_viber_patches")
                val intent = document.createElement("intent")
                intent.setAttribute("android:targetPackage", "com.viber.voip")
                intent.setAttribute("android:targetClass", ACTIVITY)
                row.appendChild(intent)
                val screen = document.documentElement
                screen.insertBefore(row, screen.firstChild)
            }
            document("AndroidManifest.xml").use { document ->
                document.addPrivateActivity(ACTIVITY, ACTIVITY_THEME)
            }
            val icons = mapOf(
                "remove_chat_payments" to "money_off",
                "remove_deleted_message_notices" to "speaker_notes_off",
                "keep_deleted_messages" to "restore_from_trash",
                "keep_edit_history" to "history",
                "chat_backup_to_file" to "archive", "auto_backup_interval" to "event_available",
                "export" to "upload", "import" to "download", "clear" to "delete",
                "hide_image_remix" to "wand_stars",
                "remove_list_gaps" to "vertical_align_center",
                "remove_typing_privacy_banner" to "keyboard",
                "disable_ai_features" to "auto_awesome",
                "compact_chatgpt_replies" to "unfold_less",
                "hide_polish_message" to "edit_off",
                "hide_ads" to "ad_off", "hide_more_items" to "more_horiz",
                "change_header" to "toolbar",
                "hide_navigation_buttons" to "bottom_navigation", "disable_analytics" to "shield",
                "floating_navigation_bar" to "floating_navigation",
                "unlock_viber_plus" to "workspace_premium",
                "unfiled_chats" to "folder_off",
                "hide_foldered_groups" to "groups",
                "filter_business_chats" to "filter_alt",
                "mute_business_chats" to "notifications_off",
                "ignore_accents_in_contact_search" to "match_case",
                "export_contact_photos" to "upload",
                "snooze_chats_forever" to "notifications_paused",
                "mute_reaction_sound" to "volume_off",
                "select_business_chats" to "business_messages",
                "remove_online_status_limit" to "visibility",
                "hide_promotions" to "campaign", "hide_viber_dating" to "heart_broken",
                "link_as_secondary_device" to "devices", "remove_locked_plus_items" to "lock",
                "raise_folder_limit" to "create_new_folder",
                "start_folder" to "drive_file_move",
                "save_disappearing_media" to "timer_off", "send_any_file_type" to "attach_file",
                "disappearing_media_privacy" to "hourglass_disabled",
                "patches" to "patches",
                "back" to "arrow_back",
            ) + (FLOATING_BAR_ICONS + listOf("tune", "blur", "opacity", "labels", "style")).associateWith { it }
            icons.forEach { (target, source) ->
                val stream = SettingsResources::class.java.getResourceAsStream("/viber/drawable/hx_viber_ic_$source.xml")
                    ?: throw PatchException("No hx_viber_ic_$source drawable in the bundle")
                stream.use { resourceFile("res/drawable/hx_viber_ic_$target.xml").outputStream().use(it::copyTo) }
            }
        }
    })
    execute {
        addAboutRow(AppCompatibilities.VIBER)
        hostedComponents.host(ACTIVITY, settingsHostActivity)
        hostedComponents.routeLaunchesFrom(SETTINGS_HEADERS_ACTIVITY)
        with(mutableClassDefBy(PLUS_AD_ROW)) {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf("adsFreeRowId" to "ads_free_btn", "adsFreeTitleViewId" to "ads_free_title"),
            )
            replaceResourceIdStubs(
                ResourceType.STRING,
                mapOf("adsFreeTitleText" to "viber_plus_settings_ads_free_title"),
            )
        }
        val darknightTheme = DarknightThemeFingerprint.originalMethod
        with(mutableClassDefBy(SETTINGS_STYLE)) {
            replaceStub(
                "isDarknightTheme",
                1,
                """
                    invoke-static { }, ${descriptor(darknightTheme)}
                    move-result v0
                    return v0
                """,
            )
            replaceResourceIdStubs(
                ResourceType.STYLE,
                mapOf(
                    "lightTheme" to "Theme.Viber.NoActionBar",
                    "darknightTheme" to "Darknight.Theme.Viber.NoActionBar",
                    "lightDialogTheme" to "Theme.Viber.AlertDialog",
                    "darknightDialogTheme" to "Darknight.Theme.Viber.AlertDialog",
                    "dialogTitleAppearance" to "Viber.Text.DialogTitle",
                    "dialogBodyAppearance" to "Viber.Text.DialogBody",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.ATTR,
                mapOf(
                    "mainBackgroundAttribute" to "mainBackgroundColor",
                    "secondaryBackgroundAttribute" to "secondaryBackgroundColor",
                    "textPrimaryAttribute" to "textPrimaryColor",
                    "textSecondaryAttribute" to "textSecondaryColor",
                    "dialogItemColorAttribute" to "dialogTextColor",
                ),
            )
        }
        PlusAdSwitchFingerprint.match().let { match ->
            val (_, _, setChecked) = match.instructionMatches
            val toggle = match.method.getInstruction<FiveRegisterInstruction>(setChecked.index).registerC
            match.method.addInstruction(
                setChecked.index + 1,
                "invoke-static { v$toggle }, $PLUS_AD_ROW->bind(Landroid/widget/CompoundButton;)V",
            )
        }
        addMoreEntry()
        ApplicationContextFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, $VIBER_SETTINGS_CLASS->initialize(Landroid/content/Context;)V",
        )
    }
}

private fun addMoreEntry() {
    val settingsItem = SettingsItemFingerprint.match()
    val (builderCall, titleCall, iconCall, itemCall, _) = settingsItem.instructionMatches
    val builder = builderCall.instruction.getReference<MethodReference>()!!
    val title = titleCall.instruction.getReference<MethodReference>()!!
    val icon = iconCall.instruction.getReference<MethodReference>()!!
    val item = itemCall.instruction.getReference<MethodReference>()!!
    val menu = mutableClassDefBy(PATCHES_MENU)
    menu.replaceStub("buildItem", 6, """
        new-instance v0, ${builder.definingClass}
        const/4 v1, 0x0
        invoke-direct {v0, p0, p1, v1}, ${descriptor(builder)}
        invoke-virtual {v0, p2}, ${descriptor(title)}
        invoke-virtual {v0, p3}, ${descriptor(icon)}
        new-instance v1, ${item.definingClass}
        invoke-direct {v1, v0}, ${descriptor(item)}
        return-object v1
    """)
    val createItem = menu.methods.single { it.name == "createItem" && it.parameterTypes.isEmpty() }
    menu.addPatchInterface("Lcom/viber/voip/user/more/listitems/creators/PreferenceItemCreator;", "create", createItem)
    val creators = MoreCreatorsFingerprint.match()
    val (_, addCall, nextRead) = creators.instructionMatches
    val add = addCall.instruction as FiveRegisterInstruction
    val creatorRegister = add.registerD
    check((nextRead.instruction as TwoRegisterInstruction).registerA == creatorRegister) {
        "Next More field read must overwrite Settings creator register"
    }
    creators.method.addInstructions(addCall.index + 1, """
        new-instance v$creatorRegister, $PATCHES_MENU
        invoke-direct {v$creatorRegister, p1}, $PATCHES_MENU-><init>(Landroid/content/Context;)V
        invoke-virtual {v${add.registerC}, v$creatorRegister}, ${descriptor(addCall.instruction.getReference<MethodReference>()!!)}
    """)
    val click = MoreClickFingerprint.match()
    val (adapterRead) = click.instructionMatches
    val index = adapterRead.index
    click.method.addInstructions(index, """
        iget-object t0, p0, $MORE_VIEW->mFragment:$MORE_FRAGMENT
        invoke-virtual {t0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object t0
        invoke-static {t0, p1}, $PATCHES_MENU->openSettings(Landroid/app/Activity;I)Z
        move-result t0
        if-eqz t0, :native_click
        return-void
    """, ExternalLabel("native_click", index))
}

private object SettingsResources
