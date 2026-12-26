/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.upselling

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonvpn.misc.anchors.ServerGroupsMainScreenStateToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.findPropertyField
import app.morphe.patches.protonvpn.misc.anchors.setExtensionMember
import app.morphe.patches.protonvpn.misc.anchors.unitInstanceField
import app.morphe.patches.protonvpn.misc.restrictions.filterConstructorProperty
import app.morphe.patches.protonvpn.misc.restrictions.filterReturnValue
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonUpgradePromotionRowsExtensionPatch
import app.morphe.patches.shared.misc.proton.UPSELLING_VISIBILITY_CLASS
import app.morphe.patches.shared.misc.proton.markUpgradePromotionsPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.toJavaClassName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.protonHideUpgradePromotionsExtensionPatch
import app.morphe.patches.shared.misc.extension.protonMembersExtensionPatch
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.upselling")
private const val PROMOTIONS_CLASS = "Lapp/hxreborn/extension/protonvpn/upselling/Promotions;"
private const val IS_HIDDEN = "$UPSELLING_VISIBILITY_CLASS->isHidden()Z"

@Suppress("unused")
val hideUpgradePromotionsPatch: Patch = patch(
    name = "Hide upgrade promotions",
    description = "Hides settings that need a paid plan, upgrade banners, the Discover VPN Plus carousel, special offers and surveys.",
) {
    dependsOn(protonUpgradePromotionRowsExtensionPatch)
    dependsOn(protonHideUpgradePromotionsExtensionPatch, protonMembersExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("hideUpgradePromotions", hideUpgradePromotionsPatch, withDescription = true)
        markUpgradePromotionsPatched()

        val plusBadgeId = resourceId(ResourceType.DRAWABLE, "vpn_plus_badge")

        settingRowWithIconFingerprint().method.apply {
            addInstructions(
                0,
                """
                    if-eqz p4, :shown
                    invoke-virtual { p4 }, Ljava/lang/Integer;->intValue()I
                    move-result v0
                    const v1, $plusBadgeId
                    if-ne v0, v1, :shown
                    invoke-static { }, $IS_HIDDEN
                    move-result v0
                    if-eqz v0, :shown
                    return-void
                """,
                ExternalLabel("shown", getInstruction(0)),
            )
        }

        hideRestrictedSettingsItems()

        setExtensionMember("apiNotificationType", findPropertyField(ApiNotificationToStringFingerprint, "type").name)
        val inlinedActiveNotifications = inlinedActiveNotificationsFingerprint().matchOrNull()
        if (inlinedActiveNotifications != null) {
            inlinedActiveNotifications.run {
                val (_, _, _, sorted) = instructionMatches
                val register = sorted.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(
                    sorted.index + 1,
                    """
                        invoke-static { v$register }, $PROMOTIONS_CLASS->withoutPromoNotifications(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$register
                    """,
                )
            }
        } else {
            activeNotificationsFingerprint().method.filterReturnValue(
                "$PROMOTIONS_CLASS->withoutPromoNotifications(Ljava/util/List;)Ljava/util/List;",
            )
        }

        setExtensionMember("serverGroupBannerClass", ServerGroupBannerToStringFingerprint.originalClassDef.type.toJavaClassName())
        filterConstructorProperty(
            ServerGroupsMainScreenStateToStringFingerprint,
            "items",
            "$PROMOTIONS_CLASS->withoutUpgradeBanners(Ljava/util/List;)Ljava/util/List;",
        )

        (FreeConnectionsUpsellBannerFingerprint.matchOrNull() ?: InlinedFreeConnectionsUpsellBannerFingerprint.match()).run {
            val bannerRoot = instructionMatches.last()
            val register = bannerRoot.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(
                bannerRoot.index + 1,
                "invoke-static { v$register }, $PROMOTIONS_CLASS->hideUpgradeView(Landroid/view/View;)V",
            )
        }

        listOf(upgradeCarouselFingerprint(), StreamingUpsellNotificationFingerprint).forEach { fingerprint ->
            fingerprint.match().run {
                val (_, condition) = instructionMatches
                val register = condition.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(
                    condition.index + 1,
                    """
                        invoke-static { v$register }, $PROMOTIONS_CLASS->showsUpsell(Z)Z
                        move-result v$register
                    """,
                )
            }
        }

        filterConstructorProperty(
            AccountSettingsViewStateToStringFingerprint,
            "upgradeToPlusBanner",
            "$PROMOTIONS_CLASS->showsUpsell(Z)Z",
        )

        hideTvPlanAdverts()

        UpgradeDialogCreateFingerprint.match().run {
            val (superOnCreate) = instructionMatches
            method.addInstructions(
                superOnCreate.index + 1,
                """
                    invoke-static { p0 }, $PROMOTIONS_CLASS->hidesAutomaticUpgrade(Landroid/app/Activity;)Z
                    move-result t0
                    if-eqz t0, :shown
                    invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """,
                ExternalLabel("shown", superOnCreate.index + 1),
            )
        }

        if (classDefByOrNull(UPGRADE_ONBOARDING_ACTIVITY) == null) return@execute

        val onboardingLauncher = launchOnboardingFingerprint().matchOrNull()
        if (onboardingLauncher != null) {
            onboardingLauncher.method.apply {
                addInstructions(
                    0,
                    """
                        invoke-static { }, $IS_HIDDEN
                        move-result v0
                        if-eqz v0, :shown
                        return-void
                    """,
                    ExternalLabel("shown", getInstruction(0)),
                )
            }
        } else {
            onboardingLaunchCoroutineFingerprint().match().run {
                val (launcher) = instructionMatches
                val register = launcher.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(
                    launcher.index,
                    """
                        invoke-static { }, $IS_HIDDEN
                        move-result v$register
                        if-eqz v$register, :shown
                        sget-object v$register, $unitInstanceField
                        return-object v$register
                    """,
                    ExternalLabel("shown", method.getInstruction(launcher.index)),
                )
            }
        }
    }
}

private fun hideTvPlanAdverts() {
    val accessible = findPropertyField(TvCountryStateToStringFingerprint, "isAccessible")
    val plusUser = findPropertyField(TvCountryStateToStringFingerprint, "isPlusUser")
    filterConstructorProperty(
        TvCountryStateToStringFingerprint,
        "showConnectToStreaming",
        "$PROMOTIONS_CLASS->showsTvStreamingButton(ZZZ)Z",
        extraFields = listOf(accessible, plusUser),
    )

    tvCountryPageFingerprint().match().run {
        val (_, setDescription, setLogosAlpha) = instructionMatches
        val hiddenViews = listOf(
            setDescription to "$PROMOTIONS_CLASS->hideTvPlanDescription(Landroid/view/View;ZZ)V",
            setLogosAlpha to "$PROMOTIONS_CLASS->hideTvStreamingLogos(Landroid/view/View;ZZ)V",
        )
        hiddenViews.asReversed().forEach { (call, hideMethod) ->
            val view = "v${call.instruction.argumentRegister(0)}"
            method.addInstructions(
                call.index + 1,
                """
                    iget-boolean t0, p1, $accessible
                    iget-boolean t1, p1, $plusUser
                    invoke-static { $view, t0, t1 }, $hideMethod
                """,
            )
        }
    }
}

private fun hideRestrictedSettingsItems() {
    val settingsValueItem = SettingsValueItemFingerprint.matchOrNull()
    if (settingsValueItem == null) {
        logger.warning("Skipped hiding restricted settings rows: no settings value item")
        return
    }
    val settingViewState = settingsValueItem.originalMethod.parameterTypes.first().toString()
    val settingViewStateClass = classDefBy(settingViewState)
    val isRestrictedGetter = settingViewStateClass.methods.singleOrNull {
        it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val readIsRestricted = if (isRestrictedGetter != null) {
        """
            invoke-virtual { p0 }, $settingViewState->${isRestrictedGetter.name}()Z
            move-result v0
        """
    } else {
        val field = settingViewStateClass.instanceFields.single { it.type == "Z" }
        """
            move-object/from16 v0, p0
            iget-boolean v0, v0, $settingViewState->${field.name}:Z
        """
    }
    settingsValueItem.method.apply {
        addInstructions(
            0,
            """
                $readIsRestricted
                if-eqz v0, :shown
                invoke-static { }, $IS_HIDDEN
                move-result v0
                if-eqz v0, :shown
                return-void
            """,
            ExternalLabel("shown", getInstruction(0)),
        )
    }
}
