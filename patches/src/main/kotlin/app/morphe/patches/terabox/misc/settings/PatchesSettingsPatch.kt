/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.terabox.misc.fix.signature.spoofSignaturePatch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.teraboxSettingsExtensionPatch

internal const val TERABOX_PATCH_SETTINGS_CLASS = "Lapp/hxreborn/extension/terabox/PatchSettings;"
internal const val PREMIUM_ENABLED = "$TERABOX_PATCH_SETTINGS_CLASS->isPremiumUnlocked()Z"
internal const val ADS_HIDDEN = "$TERABOX_PATCH_SETTINGS_CLASS->isAdsHidden()Z"
internal const val PROMOTIONS_HIDDEN = "$TERABOX_PATCH_SETTINGS_CLASS->isPromotionsHidden()Z"
internal const val VIDEO_RECOMMENDATIONS_HIDDEN = "$TERABOX_PATCH_SETTINGS_CLASS->isVideoRecommendationsHidden()Z"
internal const val HOME_FEED_HIDDEN = "$TERABOX_PATCH_SETTINGS_CLASS->isHomeFeedHidden()Z"
internal const val REMINDERS_HIDDEN = "$TERABOX_PATCH_SETTINGS_CLASS->areRemindersHidden()Z"
private const val TERABOX_APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/terabox/settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "Lapp/hxreborn/extension/terabox/settings/SettingsStyle;"
private const val TERABOX_PATCHES_MENU_CLASS = "Lapp/hxreborn/extension/terabox/settings/PatchesMenu;"
private val ICON_RESOURCES = listOf("ads", "promotions", "shortcuts", "video", "premium", "recent", "backup", "sort", "start_page", "home", "tera_ai", "discover", "multi_line", "pending_backup", "home_feed", "notifications_off")
    .map { "hx_terabox_ic_$it" }

internal fun markPatchApplied(methodName: String, patch: Patch) =
    addAppliedPatchMetadata(TERABOX_APPLIED_PATCHES_CLASS, methodName, patch)

internal fun MutableMethod.overrideWhenEnabled(settingCall: String, override: MutableMethod.() -> Unit) {
    val original = getInstruction(0)
    override()
    addInstructions(
        0,
        """
            invoke-static {}, $settingCall
            move-result t0
            if-eqz t0, :original
        """,
        ExternalLabel("original", original),
    )
}

internal val patchesSettingsPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, teraboxSettingsExtensionPatch, sharedPatchesAboutExtensionPatch)
    dependsOn(
        spoofSignaturePatch,
        patch {
            execute {
                copyResources("terabox", ResourceGroup("drawable", *ICON_RESOURCES.map { "$it.xml" }.toTypedArray()))
            }
        },
    )
    execute {
        addAboutRow(AppCompatibilities.TERABOX)
        mutableClassDefBy(TERABOX_PATCHES_MENU_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("templateRowId" to "setting_security"),
        )
        mutableClassDefBy(SETTINGS_STYLE_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.COLOR,
                mapOf(
                    "pageBackgroundColor" to "bg_dn_home_page",
                    "cardBackgroundColor" to "background_card",
                    "dividerColor" to "color_GC04_alpha40",
                    "primaryTextColor" to "color_GC01",
                    "secondaryTextColor" to "color_GC02",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.DRAWABLE,
                mapOf("switchButtonDrawable" to "chb_on_off_selector", "backIconDrawable" to "ic_arrow_back_black_24"),
            )
        }
        ApplicationCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, Lapp/morphe/extension/shared/Utils;->setContext(Landroid/content/Context;)V",
        )
        SettingsViewFingerprint.method.apply {
            addInstruction(
                implementation!!.instructions.lastIndex,
                "invoke-static { p0 }, $TERABOX_PATCHES_MENU_CLASS->attach(Landroid/app/Activity;)V",
            )
        }
    }
}
