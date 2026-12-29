/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.country

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.findPropertyField
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import com.android.tools.smali.dexlib2.Opcode

private const val SERVER_MANAGER = "Lcom/protonvpn/android/utils/ServerManager;"

internal object ConnectionDetailsToStringFingerprint : ToStringFingerprint("Connected(userIp=")

internal object ConnectionLabelsToStringFingerprint : ToStringFingerprint("ConnectIntentViewStateBase(primaryLabel=")

internal object GatewayLabelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(
        string("Gateway(gatewayName=", StringComparisonType.STARTS_WITH),
        string(", country="),
    ),
)

internal object ProfileLabelToStringFingerprint : ToStringFingerprint("Profile(name=")

internal object ProfileOverrideToStringFingerprint : ToStringFingerprint("ProfileOverrideInfo(primaryLabel=")

internal object ReconnectionToStringFingerprint : ToStringFingerprint("ReconnectionInformation(fromServerName=")

private object CountryHighlightInfoToStringFingerprint : ToStringFingerprint("CountryHighlightInfo(country=")

internal object MapRendererConfigToStringFingerprint : ToStringFingerprint("MapRendererConfig(background=")

internal object MapRenderDataToStringFingerprint : ToStringFingerprint("RenderData(region=")

private object TvLocationToStringFingerprint : ToStringFingerprint("Location(label=")

private val highlightType
    get() = findPropertyField(CountryHighlightInfoToStringFingerprint, "highlight").type

private fun exitCountryCall(location: InstructionLocation = InstructionLocation.MatchAfterAnywhere()) =
    methodCall(definingClass = SERVER, name = "getExitCountry", location = location)

internal fun ownCountryMapHighlightFingerprint() = Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(type = highlightType, opcode = Opcode.SGET_OBJECT),
        opcode(Opcode.INVOKE_DIRECT, MatchAfterImmediately()),
    ),
)

internal fun vpnCountryMapHighlightFingerprint() = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(type = highlightType, opcode = Opcode.SGET_OBJECT),
        exitCountryCall(MatchAfterWithin(12)),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal fun mapDrawFingerprint() = Fingerprint(
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    isStatic = false,
    filters = listOf(
        fieldAccess(type = MapRenderDataToStringFingerprint.originalClassDef.type, opcode = Opcode.IGET_OBJECT),
        fieldAccess(type = "Ljava/util/List;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(type = "Landroid/graphics/Bitmap;", opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(3)),
        methodCall(definingClass = "Ljava/util/Iterator;", name = "next"),
        opcode(Opcode.CHECK_CAST, MatchAfterWithin(2)),
    ),
)

internal object ServerDisplayNameFingerprint : Fingerprint(
    definingClass = SERVER,
    name = "getDisplayName",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object QuickTileServerNameFingerprint : Fingerprint(
    definingClass = "Lcom/protonvpn/android/components/QuickTileService;",
    returnType = "V",
    isStatic = false,
    filters = listOf(
        methodCall(definingClass = "Lcom/protonvpn/android/quicktile/QuickTileDataStore\$Data;", name = "getServerName"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object ConnectedDotFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(parameters = listOf("I", "Z"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        resourceLiteral(ResourceType.DRAWABLE, "ic_active_dot"),
        resourceLiteral(ResourceType.STRING, "accessibility_item_connected"),
        opcode(Opcode.GOTO),
        opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
        opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
    ),
)

internal object ServerListVersionFingerprint : Fingerprint(
    definingClass = SERVER_MANAGER,
    name = "<init>",
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Integer;", name = "valueOf"),
        fieldAccess(definingClass = SERVER_MANAGER, opcode = Opcode.IPUT_OBJECT, location = MatchAfterWithin(4)),
        methodCall(parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Z"),
    ),
)

internal object TvConnectedCountryFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        exitCountryCall(),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.GOTO, MatchAfterImmediately()),
        string("", location = MatchAfterImmediately()),
    ),
)

internal object TvQuickConnectCountryFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            parameters = listOf(
                SERVER_MANAGER,
                "L",
                "Lcom/protonvpn/android/vpn/ProtocolSelection;",
                "Ljava/util/List;",
                "Lcom/protonvpn/android/models/profiles/Profile;",
            ),
            returnType = "Ljava/lang/String;",
        ),
        exitCountryCall(),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately()),
    ),
)

internal fun tvLocationFingerprint(): Fingerprint {
    val locationType = TvLocationToStringFingerprint.originalClassDef.type
    return Fingerprint(
        name = "invokeSuspend",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("Ljava/lang/Object;"),
        filters = listOf(
            exitCountryCall(),
            methodCall(definingClass = locationType, name = "<init>"),
            methodCall(definingClass = locationType, name = "<init>"),
        ),
    )
}
