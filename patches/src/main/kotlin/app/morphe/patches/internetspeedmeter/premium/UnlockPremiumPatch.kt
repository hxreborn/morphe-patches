/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.internetspeedmeter.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.internetspeedmeter.ads.removeAdsPatch
import app.morphe.patches.internetspeedmeter.misc.protection.removeAppProtectionPatch
import app.morphe.patches.internetspeedmeter.misc.settings.removeSettingsRow
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.addStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.hostedcomponents.googleSignInActivityHost
import app.morphe.patches.shared.misc.hostedcomponents.workManagerReceiverHost
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.adoptChild
import app.morphe.util.getNode
import app.morphe.util.insertFirst
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.internetspeedmeterAdPreferenceExtensionPatch
import app.morphe.patches.shared.misc.extension.internetspeedmeterUnlockPremiumExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedDimensionsExtensionPatch

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/internetspeedmeter/premium"
private const val SETTINGS_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/PremiumSettings;"
private const val HOST_RESOURCES_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/HostResources;"
private const val NOTIFICATION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/NotificationSettings;"
private const val SMART_NOTIFICATION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/SmartNotification;"

private const val OVERVIEW_ACTIVITY = "app.hxreborn.extension.internetspeedmeter.premium.QuickOverviewActivity"
private const val NETWORK_RECEIVER = "app.hxreborn.extension.internetspeedmeter.premium.NetworkAvailableReceiver"
private const val USAGE_STATS_PERMISSION = "android.permission.PACKAGE_USAGE_STATS"
private const val OVERVIEW_STYLE = "hx_internetspeedmeter_overview"
private const val OVERVIEW_THEME = "@android:style/Theme.Material.Light.Dialog.NoActionBar"

private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

private val addPremiumComponentsPatch = patch {
    dependsOn(
        internetspeedmeterAdPreferenceExtensionPatch,
        internetspeedmeterUnlockPremiumExtensionPatch,
        sharedDimensionsExtensionPatch,
        hostedComponents.patch,
    )
    execute {
        hostedComponents.host(OVERVIEW_ACTIVITY, googleSignInActivityHost)
        hostedComponents.host(NETWORK_RECEIVER, workManagerReceiverHost)
        mutableClassDefBy("$EXTENSION_PACKAGE/QuickOverviewActivity;")
            .replaceThemeStub("overviewTheme", addStyle(OVERVIEW_STYLE, OVERVIEW_THEME))
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            manifest.insertFirst(
                document.createElement("uses-permission").apply {
                    setAttribute("android:name", USAGE_STATS_PERMISSION)
                },
            )
            manifest.insertFirst(
                document.createElement("queries").apply {
                    adoptChild("intent") {
                        adoptChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    }
                },
            )

            document.getNode("application").apply {
                adoptChild("activity") {
                    setAttribute("android:name", OVERVIEW_ACTIVITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:launchMode", "singleInstance")
                    setAttribute("android:noHistory", "true")
                    setAttribute("android:theme", "@style/$OVERVIEW_STYLE")
                }
                adoptChild("receiver") {
                    setAttribute("android:name", NETWORK_RECEIVER)
                    setAttribute("android:exported", "false")
                }
            }
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the notification dialog, smart notifications, themes, notification accent and " +
        "the starting hour of the day. On a mount install, the quick overview has no per-app usage.",
) {
    dependsOn(internetspeedmeterUnlockPremiumExtensionPatch)
    compatibleWith(AppCompatibilities.INTERNET_SPEED_METER_LITE)

    dependsOn(removeAppProtectionPatch, removeAdsPatch, addPremiumComponentsPatch, sessionCounterPatch)

    execute {
        mutableClassDefBy(SETTINGS_CLASS_DESCRIPTOR).apply {
            replaceTitleStub("notificationPreferenceTitle", "notif_pref_title")
            replaceTitleStub("tapActionTitle", "notif_action_title")
            replaceTitleStub("startingHourTitle", "startingHour_title")
            replaceTitleStub("accentTitle", "Notification_accent_title")
            replaceTitleStub("themeTitle", "theme_title")
        }

        mutableClassDefBy(HOST_RESOURCES_CLASS_DESCRIPTOR).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "promoRibbonId" to "promo_ribbon",
                    "rowTitleViewId" to "textView1",
                    "rowSummaryViewId" to "textView2",
                    "accentSpinnerId" to "NotificationAccentSpinner",
                    "accentBackgroundCheckboxId" to "accentIsBgCheckbox",
                    "themePresetSpinnerId" to "theme_spinner",
                    "themeHueSliderId" to "Global_hue_slider",
                    "themeHeaderSaturationSliderId" to "Header_saturation_slider",
                    "themeHeaderValueSliderId" to "Header_value_slider",
                    "themeValuesSaturationSliderId" to "Values_saturation_slider",
                    "themeValuesValueSliderId" to "Values_value_slider",
                    "themeWhiteTextId" to "WhiteText",
                    "themeHeaderPreviewId" to "rel_layout_1",
                    "themeValuesPreviewId" to "rel_layout_2",
                    "themePeekId" to "Peek",
                    "themeConfirmId" to "OK",
                    "themeCancelId" to "Cancel",
                    "themeGlobalSaturationSliderId" to "Global_saturation_slider",
                    "themeGlobalValueSliderId" to "Global_value_slider",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.LAYOUT,
                mapOf(
                    "notificationAccentLayout" to "notification_accent",
                    "customThemeLayout" to "custom_theme",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.DRAWABLE,
                mapOf(
                    "fullRainbowDrawable" to "full_rainbow",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.ARRAY,
                mapOf(
                    "notificationPreferenceOptions" to "notification_pref_dialog_array",
                    "tapActionOptions" to "notif_tap_action_array",
                    "accentOptions" to "notification_accent_array",
                    "startingHourOptions" to "starting_hour_array",
                    "themeNames" to "theme_array",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.STRING,
                mapOf(
                    "notificationPreferenceDialogTitle" to "Notification_Preference_dialog",
                    "okLabel" to "OK",
                    "cancelLabel" to "Cancel",
                    "sessionTimeLabel" to "session_time",
                    "sessionUsageLabel" to "session_usage",
                    "mobileLabel" to "Mobile",
                    "wifiLabel" to "Wifi",
                    "usagePermissionRequest" to "app_usage_permission_request",
                    "noMobileData" to "no_data_mobile",
                    "noWifiData" to "no_data_wifi",
                ),
            )
            replaceResourceIdStubs(
                ResourceType.COLOR,
                mapOf(
                    "notificationLightColor" to "notif_bg_white",
                    "notificationDarkColor" to "notif_bg_black",
                ),
            )
        }

        PremiumRowClickFingerprint.method.apply {
            val (buyDialogLayout) = PremiumRowClickFingerprint.instructionMatches
            val buyDialogIndex = buyDialogLayout.index
            val rowViewRegister = getInstruction<OneRegisterInstruction>(buyDialogIndex).registerA
            addInstructionsWithLabels(
                buyDialogIndex,
                """
                    move-object/from16 v$rowViewRegister, p2
                    invoke-static { v$rowViewRegister }, $SETTINGS_CLASS_DESCRIPTOR->onRowClick(Landroid/view/View;)Z
                    move-result v$rowViewRegister
                    if-eqz v$rowViewRegister, :buy_dialog
                    return-void
                """,
                ExternalLabel("buy_dialog", getInstruction(buyDialogIndex)),
            )
        }

        SettingsRowViewFingerprint.method.apply {
            instructions.filter { it.opcode == Opcode.RETURN_OBJECT }.reversed().forEach { returnInstruction ->
                val returnIndex = returnInstruction.location.index
                val rowRegister = (returnInstruction as OneRegisterInstruction).registerA
                replaceInstruction(
                    returnIndex,
                    "invoke-static { v$rowRegister }, $SETTINGS_CLASS_DESCRIPTOR->bindRow(Landroid/view/View;)V",
                )
                addInstruction(returnIndex + 1, "return-object v$rowRegister")
            }
        }

        BuildNotificationFingerprint.method.apply {
            val buildIndex = BuildNotificationFingerprint.instructionMatches.single().index
            val builderRegister = getInstruction<FiveRegisterInstruction>(buildIndex).registerC
            addInstruction(
                buildIndex,
                "invoke-static { p0, v$builderRegister }, $NOTIFICATION_CLASS_DESCRIPTOR->" +
                    "applyAccentAndTapAction(Landroid/content/Context;Landroid/app/Notification\$Builder;)V",
            )
        }

        ServiceStartCommandFingerprint.method.apply {
            val stopRegister = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $SMART_NOTIFICATION_CLASS_DESCRIPTOR->stopWhenOffline(Landroid/app/Service;)Z
                    move-result v$stopRegister
                    if-eqz v$stopRegister, :start
                    const/4 v$stopRegister, 0x2
                    return v$stopRegister
                """,
                ExternalLabel("start", getInstruction(0)),
            )
        }

        removeSettingsRow("buy_app_title")
    }
}

private fun MutableClass.replaceTitleStub(stub: String, titleName: String) = replaceStub(
    stub,
    1,
    """
        const v0, ${resourceId(ResourceType.STRING, titleName)}
        return v0
    """,
)
