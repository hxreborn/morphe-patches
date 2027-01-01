/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.settings

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.shared.MOVIEBOX_4_0_03
import app.morphe.patches.moviebox.shared.forPatchedVersion
import app.morphe.patches.moviebox.shared.resourceIdHex
import app.morphe.patches.moviebox.shared.viewId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.licenseFilesPatch
import app.morphe.patches.shared.misc.extension.openBundledResource
import app.morphe.patches.shared.misc.ijiami.ExtensionDex
import app.morphe.patches.shared.misc.ijiami.installIjiamiExtension
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.patchesmenu.managerQueriesPatch

private const val SETTINGS_MENU_ASSET = "assets/hx_settings_menu"
private const val APPLIED_PATCHES_ASSET = "assets/hx_applied_patches"
private const val SETTINGS_ACTIVITY = "com.transsion.usercenter.setting.SettingActivity"
private const val MENU_CLASS = "hx.settings.PatchesMenu"

internal val MOVIEBOX_MENU_PAYLOADS = listOf(
    "extensions/hxreborn/morphe-library-core.mpe",
    "extensions/hxreborn/shared-patches-menu-layout.mpe",
    "extensions/hxreborn/shared-patches-menu.mpe",
    "extensions/hxreborn/shared-loading-indicator-shapes.mpe",
    "extensions/hxreborn/shared-loading-indicator-view.mpe",
    "extensions/hxreborn/shared-streams.mpe",
    "extensions/hxreborn/shared-patches-about.mpe",
    "extensions/hxreborn/moviebox-settings.mpe",
)

private val ICON_RESOURCES =
    listOf("back", "debug", "visibility_off", "download", "tune", "category", "view_agenda", "language", "speed",
        "subtitles", "search")
        .map { "hx_moviebox_ic_$it" }

private object MovieBoxBundleResources

private data class SettingsListNames(
    val itemInserter: String,
    val headerCountGetter: String,
    val itemBackgroundField: String,
)

private val SETTINGS_LIST_NAMES = mapOf(
    MOVIEBOX_4_0_03 to SettingsListNames(itemInserter = "n", headerCountGetter = "a0", itemBackgroundField = "d"),
)

private fun menuPayloads() = MOVIEBOX_MENU_PAYLOADS.map { payload -> openBundledResource(payload).use { it.readBytes() } }

private fun copyIcon(name: String) {
    val icon = MovieBoxBundleResources::class.java.getResourceAsStream("/moviebox/drawable/$name.xml")
        ?: throw PatchException("Missing patch resource moviebox/drawable/$name.xml")
    icon.use { input -> resourceFile("res/drawable/$name.xml").outputStream().use(input::copyTo) }
}

internal fun markPatchApplied(patch: Patch) {
    resourceFile(APPLIED_PATCHES_ASSET, copy = false)
        .appendText("${checkNotNull(patch.name) { "A patch marked applied needs a name" }}\n")
}

internal val patchesSettingsPatch = patch {
    dependsOn(playbackPatch, licenseFilesPatch, addResourcesPatch, managerQueriesPatch)

    execute {
        addAppResources("patchesmenu")
        addAppResources("moviebox")
        ICON_RESOURCES.forEach(::copyIcon)

        val dex = ExtensionDex(menuPayloads())
        addAboutRow(dex, AppCompatibilities.MOVIEBOX)
        installIjiamiExtension(dex.toBytes())

        val names = SETTINGS_LIST_NAMES.forPatchedVersion()
        resourceFile(SETTINGS_MENU_ASSET, copy = false).writeText(
            "settings_activity=$SETTINGS_ACTIVITY\n" +
                "list_id=${viewId("rv")}\n" +
                "title_id=${viewId("tv_title")}\n" +
                "privacy_title_id=${resourceIdHex(ResourceType.STRING, "privacy_settings")}\n" +
                "page_color_id=${resourceIdHex(ResourceType.COLOR, "bg_01")}\n" +
                "menu_class=$MENU_CLASS\n" +
                "item_inserter=${names.itemInserter}\n" +
                "header_count_getter=${names.headerCountGetter}\n" +
                "item_background_field=${names.itemBackgroundField}\n",
        )
    }
}
