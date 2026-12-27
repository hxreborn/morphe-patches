/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.upselling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonvpn.misc.settings.WidgetSettingsRowFingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.resourceField
import app.morphe.patches.protonvpn.misc.restrictions.freeUserCheckFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val UPGRADE_ONBOARDING_ACTIVITY = "Lcom/protonvpn/android/ui/planupgrade/UpgradeOnboardingDialogActivity;"

internal fun settingRowWithIconFingerprint(): Fingerprint {
    WidgetSettingsRowFingerprint.clearMatch()
    val (_, widgetRowCall) = WidgetSettingsRowFingerprint.match().instructionMatches
    val settingRow = widgetRowCall.methodReference
    return Fingerprint(
        definingClass = settingRow.definingClass,
        name = settingRow.name,
        returnType = "V",
        parameters = listOf("L", "I", "Ljava/lang/String;", "L", "Ljava/lang/Integer;", "Z", "Z", "Z", "L", "L", "I", "I"),
    )
}

private const val SETTINGS_VALUE_ITEM_GROUP_KEY = 0x7a5581ca

internal object SettingsValueItemFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "I"),
    filters = listOf(literal(SETTINGS_VALUE_ITEM_GROUP_KEY)),
)

internal object ApiNotificationToStringFingerprint : ToStringFingerprint("ApiNotification(id=")

private val apiNotificationType
    get() = ApiNotificationToStringFingerprint.originalClassDef.type

private fun apiNotificationTimeCall() = methodCall(
    definingClass = apiNotificationType,
    parameters = emptyList(),
    returnType = "J",
)

internal fun activeNotificationsFingerprint() = Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("J", "Ljava/util/List;"),
    filters = listOf(apiNotificationTimeCall(), apiNotificationTimeCall()),
)

internal fun inlinedActiveNotificationsFingerprint() = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        apiNotificationTimeCall(),
        apiNotificationTimeCall(),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/Iterable;", "Ljava/util/Comparator;"),
            returnType = "Ljava/util/List;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object ServerGroupBannerToStringFingerprint : ToStringFingerprint("Banner(type=")

internal object FreeConnectionsUpsellBannerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceField(ResourceType.STRING, "free_connections_info_banner_text"),
        methodCall(returnType = "Landroidx/constraintlayout/widget/ConstraintLayout;", location = MatchAfterWithin(3)),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object InlinedFreeConnectionsUpsellBannerFingerprint : Fingerprint(
    filters = listOf(
        resourceField(ResourceType.STRING, "free_connections_info_banner_text"),
        checkCast("Landroidx/constraintlayout/widget/ConstraintLayout;", MatchAfterWithin(5)),
    ),
)

private val upgradeOnboardingActivityClass = InstructionFilter { _, instruction ->
    instruction.opcode == Opcode.CONST_CLASS &&
        instruction.getReference<TypeReference>()?.type == UPGRADE_ONBOARDING_ACTIVITY
}

internal object UpgradeOnboardingLauncherFingerprint : Fingerprint(
    strings = listOf("upgrade trigger"),
    filters = listOf(upgradeOnboardingActivityClass),
)

internal fun launchOnboardingFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(newInstance(UpgradeOnboardingLauncherFingerprint.originalClassDef.type)),
)

private val switchOpcodes = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

private val onboardingLaunchKey: Int
    get() {
        val instructions = UpgradeOnboardingLauncherFingerprint.originalMethod.implementation!!.instructions.toList()
        val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        val switchAddress = addresses[instructions.indexOfFirst { it.opcode in switchOpcodes }]
        val (launcherClass) = UpgradeOnboardingLauncherFingerprint.instructionMatches
        val launchAddress = addresses[launcherClass.index]
        val cases = instructions.filterIsInstance<SwitchPayload>().single().switchElements
        val launchCase = cases.filter { switchAddress + it.offset <= launchAddress }.maxByOrNull { it.offset }
        return launchCase?.key ?: (cases.maxOf { it.key } + 1)
    }

internal fun onboardingLaunchCoroutineFingerprint() = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        newInstance(UpgradeOnboardingLauncherFingerprint.originalClassDef.type),
        literal(onboardingLaunchKey, location = MatchAfterWithin(2)),
    ),
)

internal object UpgradeDialogCreateFingerprint : Fingerprint(
    definingClass = "Lcom/protonvpn/android/ui/planupgrade/comparison_table/UpgradeDialogActivity",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(methodCall(name = "onCreate", parameters = listOf("Landroid/os/Bundle;"))),
)

internal object StreamingUpsellNotificationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/NotificationManager;", name = "areNotificationsEnabled"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        string("ShowStreamingRestrictionUpsell", location = MatchAfterWithin(8)),
    ),
)

internal object AccountSettingsViewStateToStringFingerprint : ToStringFingerprint("AccountSettingsViewState(userId=")

internal fun upgradeCarouselFingerprint() = freeUserCheckFingerprint(
    followingFilters = arrayOf(
        opcode(Opcode.DIV_INT_LIT8),
        opcode(Opcode.MUL_INT_LIT8, MatchAfterImmediately()),
    ),
)

internal object TvCountryStateToStringFingerprint : ToStringFingerprint("ViewState(countryCard=")

private fun textViewSetText(parameter: String) = methodCall(
    definingClass = "Landroid/widget/TextView;",
    name = "setText",
    parameters = listOf(parameter),
)

internal fun tvCountryPageFingerprint() = Fingerprint(
    returnType = "V",
    parameters = listOf(TvCountryStateToStringFingerprint.originalClassDef.type),
    filters = listOf(
        textViewSetText("Ljava/lang/CharSequence;"),
        textViewSetText("I"),
        methodCall(definingClass = "Landroid/view/View;", name = "setAlpha"),
    ),
)
