/*
 * Copyright (C) 2026 Hoo-dles
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hoo-dles/morphe-patches:
 * https://github.com/hoo-dles/morphe-patches/commit/3ad54cf13090739041b9f74c64c95e9994a0d980
 * Commit 3ad54cf13090739041b9f74c64c95e9994a0d980 (2026-07-27),
 * patches/src/main/kotlin/hoodles/morphe/patches/protonvpn/splittunneling/Fingerprints.kt
 */
package app.morphe.patches.protonvpn.misc.splittunneling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.propertyRead
import app.morphe.patches.protonvpn.misc.anchors.resourceField
import app.morphe.patches.protonvpn.misc.restrictions.restrictionGuardFingerprint
import com.android.tools.smali.dexlib2.Opcode

internal object SplitTunnelingViewStateFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(resourceField(ResourceType.STRING, "settings_split_tunneling_title")),
)

internal fun splitTunnelingRestrictionFingerprint() = restrictionGuardFingerprint("getSplitTunneling")

internal object SplitTunnelingSettingsToStringFingerprint : ToStringFingerprint("SplitTunnelingSettings(isEnabled=")

internal fun appsSplitTunnelingFingerprint() = Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L",
        "L",
        "Ljava/lang/String;",
        SplitTunnelingSettingsToStringFingerprint.originalClassDef.type,
        "Z",
    ),
    filters = listOf(
        // Field reads, not getter calls: Proton 5.22.3.0 release builds
        // inline the included/excluded getters and remove the methods, so
        // requiring a getter failed the whole rules patch. The fields are
        // identified structurally from the toString labels, not by name.
        propertyRead(SplitTunnelingSettingsToStringFingerprint, "includedApps"),
        propertyRead(SplitTunnelingSettingsToStringFingerprint, "excludedApps"),
    ),
)

private const val SPLIT_TUNNEL_IPS_ACTIVITY = "Lcom/protonvpn/android/ui/settings/SettingsSplitTunnelIpsActivity;"
private const val SPLIT_TUNNEL_APPS_ACTIVITY = "Lcom/protonvpn/android/ui/settings/SettingsSplitTunnelAppsActivity;"
private const val IPS_TO_APPS_ACTIVITY_DISTANCE = 30

internal object SplitTunnelingResultHandlerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = SPLIT_TUNNEL_IPS_ACTIVITY, opcode = Opcode.SGET_OBJECT),
        fieldAccess(
            definingClass = SPLIT_TUNNEL_APPS_ACTIVITY,
            opcode = Opcode.SGET_OBJECT,
            location = MatchAfterWithin(IPS_TO_APPS_ACTIVITY_DISTANCE),
        ),
    ),
)

private const val SUMMARY_TO_ICON_DISTANCE = 30
private const val SETTINGS_ITEM_CALL_DISTANCE = 8

internal object IncludedAppsRowFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            returnType = "Ljava/lang/String;",
            parameters = listOf("Ljava/util/List;", "L"),
        ),
        resourceField(
            ResourceType.DRAWABLE,
            "ic_proton_mobile",
            location = MatchAfterWithin(SUMMARY_TO_ICON_DISTANCE),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf("L", "I", "Ljava/lang/String;", "L", "L", "Z", "Z", "Z", "L", "L", "I", "I"),
            location = MatchAfterWithin(SETTINGS_ITEM_CALL_DISTANCE),
        ),
    ),
)
