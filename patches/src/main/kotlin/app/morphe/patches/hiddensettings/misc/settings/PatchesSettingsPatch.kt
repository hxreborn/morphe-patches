/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.extension.hiddenSettingsSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.declarePublicStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.requireArm64StandardInstall
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/hxreborn/extension/hiddensettings/"
private const val APPLIED_PATCHES_CLASS = "${EXTENSION}settings/AppliedPatches;"
private const val ACTIVITY_CLASS = "${EXTENSION}settings/PatchesSettingsActivity;"
private const val ACTIVITY = "app.hxreborn.extension.hiddensettings.settings.PatchesSettingsActivity"
private const val MENU_STYLE = "hx_hiddensettings_menu"
private const val OPEN_PATCHES_MENU =
    "${EXTENSION}settings/PatchesRowLink;->openPatchesMenu(Landroid/app/Activity;Ljava/lang/String;)Z"
private val ICONS = arrayOf(
    "hx_hiddensettings_ic_back.xml",
    "hx_hiddensettings_ic_reset.xml",
    "hx_hiddensettings_ic_surfaces.xml",
    "hx_hiddensettings_ic_theme.xml",
)

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

private fun addMenuStyle(qualifier: String, dark: Boolean) {
    val parent = if (dark) "Theme.DeviceDefault.NoActionBar" else "Theme.DeviceDefault.Light.NoActionBar"
    val background = if (dark) "#FF1E1F25" else "#FFF5F5F7"
    document("res/$qualifier/styles.xml").use { styles ->
        val style = styles.createElement("style")
        style.setAttribute("name", MENU_STYLE)
        style.setAttribute("parent", "@android:style/$parent")
        mapOf(
            "android:statusBarColor" to background,
            "android:navigationBarColor" to background,
            "android:windowLightStatusBar" to (!dark).toString(),
        ).forEach { (name, value) ->
            val item = styles.createElement("item")
            item.setAttribute("name", name)
            item.textContent = value
            style.appendChild(item)
        }
        styles.documentElement.appendChild(style)
    }
}

private fun Document.declareMenuActivity() {
    (getElementsByTagName("application").item(0) as Element).adoptChild("activity") {
        setAttribute("android:name", ACTIVITY)
        setAttribute("android:exported", "false")
        setAttribute("android:theme", "@style/$MENU_STYLE")
    }
}

private fun interceptPatchesRowLink() {
    val match = OpenUrlInAppFingerprint.match()
    val cast = match.instructionMatches.last().index
    match.method.apply {
        val activity = getInstruction<OneRegisterInstruction>(cast).registerA
        addInstructionsWithLabels(
            cast + 1,
            """
                invoke-static { v$activity, p1 }, $OPEN_PATCHES_MENU
                move-result t0
                if-eqz t0, :host
                sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object t0
            """,
            ExternalLabel("host", getInstruction(cast + 1)),
        )
    }
}

internal val patchesSettingsPatch = patch {
    dependsOn(hiddenSettingsSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, addResourcesPatch)
    availability(requireArm64StandardInstall)

    execute {
        addAppResources("hiddensettings")
        addAboutRow(AppCompatibilities.HIDDEN_SETTINGS)
        copyResources("hiddensettings", ResourceGroup("drawable", *ICONS))
        addMenuStyle("values", dark = false)
        addMenuStyle("values-night", dark = true)
        mutableClassDefBy(ACTIVITY_CLASS).replaceThemeStub("menuTheme", declarePublicStyle(MENU_STYLE))
        document("AndroidManifest.xml").use { it.declareMenuActivity() }
        interceptPatchesRowLink()
        val library = dartAotLibrary()
        library.writeBytes(library.readBytes().apply { addPatchesRow() })
    }
}
