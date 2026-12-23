/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.restrictions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonvpn.misc.anchors.resourceField
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TV_PACKAGE = "Lcom/protonvpn/android/tv"
private const val TV_UPSELL_ACTIVITY = "$TV_PACKAGE/upsell/TvUpsellActivity;"

private const val BADGE_BRANCH_DISTANCE = 6
private const val ENUM_FIELD_DISTANCE = 5
private const val UPSELL_READ_DISTANCE = 4

internal enum class TvSetting(val activity: String, val title: String, val enumName: String) {
    NET_SHIELD("netshield/TvSettingsNetShieldActivity", "settings_netshield_title", "NetShield"),
    SPLIT_TUNNELING(
        "splittunneling/TvSettingsSplitTunnelingActivity",
        "tv_card_split_tunneling_label",
        "SplitTunneling",
    ),
    LAN_CONNECTIONS("lanconnections/TvSettingsLanConnectionsActivity", "tv_card_lan_connections_label", "Lan"),
    CUSTOM_DNS("customdns/TvSettingsCustomDnsActivity", "settings_custom_dns_title", "CustomDns"),
}

private object TvPaidSettingOpenerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "Ljava/lang/Class;"),
    filters = listOf(
        opcode(Opcode.IGET_BOOLEAN),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = TV_UPSELL_ACTIVITY,
            location = MatchAfterWithin(UPSELL_READ_DISTANCE),
        ),
    ),
)

private fun tvSettingBadgeFingerprint(setting: TvSetting) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "Z", "Z", "L"),
    filters = listOf(
        resourceField(ResourceType.STRING, setting.title),
        opcode(Opcode.IF_EQZ, MatchAfterWithin(BADGE_BRANCH_DISTANCE)),
    ),
)

private fun tvSettingEnumFingerprint(setting: TvSetting) = Fingerprint(
    name = "<clinit>",
    strings = listOf("SplitTunneling", "AutoConnect", "ReportIssue", "SignOut"),
    filters = listOf(
        string(setting.enumName),
        opcode(Opcode.SPUT_OBJECT, MatchAfterWithin(ENUM_FIELD_DISTANCE)),
    ),
)

private fun tvSettingRowFingerprint(settingType: String) = Fingerprint(
    parameters = listOf("L", settingType, "Z", "Ljava/lang/Integer;"),
    isStatic = true,
)

internal fun unlockTvSetting(setting: TvSetting) {
    openWithoutUpsell(setting)
    hidePlusBadge(setting)
    unlockRedesignedRow(setting)
}

private fun openWithoutUpsell(setting: TvSetting) = TvPaidSettingOpenerFingerprint.match().run {
    val restricted = instructionMatches.first()
    val register = restricted.getInstruction<OneRegisterInstruction>().registerA
    val next = restricted.index + 1
    method.addInstructions(
        next,
        """
            const-class t0, $TV_PACKAGE/settings/${setting.activity};
            if-ne p3, t0, :other_setting
            const/4 v$register, 0x0
        """,
        ExternalLabel("other_setting", method.getInstruction(next)),
    )
}

private fun hidePlusBadge(setting: TvSetting) = tvSettingBadgeFingerprint(setting).match().run {
    val badgeBranch = instructionMatches.last().index
    val settingIcon = method.getInstruction<BuilderOffsetInstruction>(badgeBranch).target
    method.replaceInstruction(badgeBranch, BuilderInstruction10t(Opcode.GOTO, settingIcon))
}

private fun unlockRedesignedRow(setting: TvSetting) {
    val settingField = tvSettingEnumFingerprint(setting).match().instructionMatches.last().fieldReference
    tvSettingRowFingerprint(settingField.type).method.apply {
        addInstructions(
            0,
            """
                sget-object t0, $settingField
                if-ne p1, t0, :other_setting
                const/4 p2, 0x0
            """,
            ExternalLabel("other_setting", getInstruction(0)),
        )
    }
}
