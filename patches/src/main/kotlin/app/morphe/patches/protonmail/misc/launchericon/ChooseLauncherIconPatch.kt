/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.launchericon

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.listposition.get
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonLauncherIconExtensionPatch
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.PROTON_EXTENSION_PACKAGE
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.proton.showSettingsRows
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val LAUNCHER_ICON_PACKAGE = "Lapp/hxreborn/extension/protonmail/launchericon/"
private const val LAUNCHER_ICONS_CLASS = "${LAUNCHER_ICON_PACKAGE}LauncherIcons;"
private const val PATCH_APPLICATION_CLASS = "${PROTON_EXTENSION_PACKAGE}settings/PatchApplication;"
private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "${PROTON_EXTENSION_PACKAGE}settings/PatchesSettingsActivity;"
private const val LAUNCH_INTENT_READERS = 2

@Suppress("unused")
val chooseLauncherIconPatch: Patch = patch(
    name = "Choose launcher icon",
    description = "Adds Dark, Purple and Black Proton Mail icons to the patches menu. " +
        "Unavailable while the discreet app icon is on.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    availability(requireStandardInstall)
    dependsOn(protonLauncherIconExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied(MAIL_SETTINGS_CLASS, "chooseLauncherIcon", chooseLauncherIconPatch)
        showSettingsRows("addLauncherIconRows", "${LAUNCHER_ICON_PACKAGE}LauncherIconRow;")
        mutableClassDefBy(PATCHES_SETTINGS_ACTIVITY_CLASS).replaceStub(
            "restoreLauncherIcon",
            2,
            """
                invoke-static { p0 }, $LAUNCHER_ICONS_CLASS->restoreDefault(Landroid/content/Context;)Z
                move-result v0
                return v0
            """,
        )
        mutableClassDefBy(PATCH_APPLICATION_CLASS).methods.single { it.name == "onCreate" }.addInstruction(
            0,
            "invoke-static { p0 }, $LAUNCHER_ICONS_CLASS->followHostEntry(Landroid/content/Context;)V",
        )

        val iconSwitch = SetNewAppIconFingerprint.match()
        listOf(currentIconSwitch, desiredIconSwitch).forEach { filter ->
            val index = iconSwitch[filter].index
            val call = iconSwitch.method.getInstruction<FiveRegisterInstruction>(index)
            iconSwitch.method.replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF} }, " +
                    "$LAUNCHER_ICONS_CLASS->setHostIcon(Landroid/content/pm/PackageManager;" +
                    "Landroid/content/ComponentName;II)V",
            )
        }

        val launchIntentReads = CachedLaunchIntentFingerprint.matchAll()
        if (launchIntentReads.size != LAUNCH_INTENT_READERS) {
            throw PatchException(
                "Found ${launchIntentReads.size} cached launch intent reads, expected $LAUNCH_INTENT_READERS",
            )
        }
        launchIntentReads.forEach { match ->
            val index = match[cachedLaunchIntentRead].index
            val register = match.method.getInstruction<TwoRegisterInstruction>(index).registerA
            match.method.replaceInstruction(index, "const/4 v$register, 0x0")
        }

        addRecoloredEnvelopes()
        copyResources(
            "protonmail",
            ResourceGroup(
                "mipmap-anydpi-v26",
                "hx_protonmail_ic_launcher_dark.xml",
                "hx_protonmail_ic_launcher_purple.xml",
                "hx_protonmail_ic_launcher_black.xml",
            ),
        )
        document("AndroidManifest.xml").use { manifest ->
            moveLauncherFilterToIconAliases(manifest)
            addPackageReplacedReceiver(manifest)
        }
    }
}
