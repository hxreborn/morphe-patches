/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.serversorting

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.protonvpn.misc.anchors.ServerGroupToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.findPropertyField
import app.morphe.patches.protonvpn.misc.compose.snapshotStatesPatch
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnServerSortingExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

internal const val SERVER_SORTING_PACKAGE = "Lapp/hxreborn/extension/protonvpn/serversorting/"
internal const val SERVER_SORTING = "${SERVER_SORTING_PACKAGE}ServerSorting;"
private const val CONNECTING_DOMAIN = "Lcom/protonvpn/android/servers/api/ConnectingDomain;"
private const val PROTOCOL_SELECTION = "Lcom/protonvpn/android/vpn/ProtocolSelection;"
private const val OMITTED_PARAMETERS_PARAMETER = 10

private fun keepServerInRowItems(rowItemType: String): String {
    val serverField = mutableClassDefBy(rowItemType).addPublicField("hxServer", SERVER)
    serverItemFingerprint().match().run {
        val returnItem = instructionMatches.last()
        val item = returnItem.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructions(returnItem.index, "iput-object p0, v$item, $serverField")
    }
    countryItemFingerprint().keepBestScoredServer(serverField)
    cityItemFingerprint().keepBestScoredServer(serverField)
    return serverField
}

private fun Fingerprint.keepBestScoredServer(serverField: String) {
    val original = method
    val servers = original.parameterTypes.indexOfFirst { it.toString() == "Ljava/util/List;" }
    val stockMethod = original.cloneMutable(name = "hxStock${original.name}")
    classDef.methods.add(stockMethod)
    classDef.replaceMethod(
        original,
        original.parameterTypes.size + 2,
        """
            invoke-static/range { p0 .. p${original.parameterTypes.lastIndex} }, ${descriptor(stockMethod)}
            move-result-object v0
            if-eqz v0, :no_item
            invoke-static { p$servers }, ${SERVER_SORTING_PACKAGE}HostServers;->bestScored(Ljava/util/List;)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, $SERVER
            iput-object v1, v0, $serverField
            :no_item
            return-object v0
        """,
    )
}

private fun replaceServerStubs(rowItemType: String, serverField: String) {
    val serverGroup = ServerGroupToStringFingerprint.originalClassDef
    val searchMatch = classDefBy(rowItemType).methods.single { it.returnType == searchMatchType }
    val isScrolling = scrollInProgressFingerprint().originalMethod
    val rowItem = serverGroup.fields.single { it.type == rowItemType }

    mutableClassDefBy("${SERVER_SORTING_PACKAGE}HostServers;").apply {
        replaceStub("rowItem", 2, readIfInstance(serverGroup.type, descriptor(rowItem)))
        replaceStub("server", 2, readIfInstance(rowItemType, serverField))
        replaceStub("isServerRow", 1, "instance-of p0, p0, $serverItemType\nreturn p0")
        replaceStub("isScrolling", 1, returnValue(isScrolling.definingClass, descriptor(isScrolling)))
        replaceStub(
            "isAvailable",
            1,
            """
                check-cast p0, ${serverGroup.type}
                iget-boolean p0, p0, ${descriptor(findPropertyField(ServerGroupToStringFingerprint, "available"))}
                return p0
            """,
        )
        replaceStub(
            "isSearchResult",
            1,
            """
                check-cast p0, $rowItemType
                invoke-virtual { p0 }, ${descriptor(searchMatch)}
                move-result-object p0
                instance-of p0, p0, $searchMatchType
                return p0
            """,
        )
        replaceStub(
            "score",
            2,
            """
                check-cast p0, $SERVER
                invoke-virtual { p0 }, $SERVER->getScore()D
                move-result-wide v0
                return-wide v0
            """,
        )
        replaceStub("features", 1, returnValue(SERVER, "$SERVER->getFeatures()I"))
        replaceStub("load", 1, returnValue(SERVER, "$SERVER->getLoad()F"))
        replaceStub("isOnline", 1, returnValue(SERVER, "$SERVER->getOnline()Z"))
        replaceStub(
            "connectingDomains",
            1,
            """
                check-cast p0, $SERVER
                invoke-virtual { p0 }, $SERVER->getConnectingDomains()Ljava/util/List;
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub("isDomainOnline", 1, returnValue(CONNECTING_DOMAIN, "$CONNECTING_DOMAIN->isOnline()Z"))
        replaceStub(
            "entryIp",
            2,
            """
                check-cast p0, $CONNECTING_DOMAIN
                const/4 v0, 0x0
                invoke-virtual { p0, v0 }, $CONNECTING_DOMAIN->getEntryIp($PROTOCOL_SELECTION)Ljava/lang/String;
                move-result-object p0
                return-object p0
            """,
        )
    }
}

private fun readIfInstance(type: String, field: String) = """
    instance-of v0, p0, $type
    if-nez v0, :read
    const/4 v0, 0x0
    return-object v0
    :read
    check-cast p0, $type
    iget-object v0, p0, $field
    return-object v0
"""

private fun returnValue(type: String, getter: String) = """
    check-cast p0, $type
    invoke-virtual { p0 }, $getter
    move-result p0
    return p0
"""

private fun stopMeasuringWhenSheetChanges() = OpenListSetterFingerprint.method.addInstruction(
    0,
    "invoke-static { }, $SERVER_SORTING->onSheetChanged()V",
)

private fun sortListedRows() = ServerGroupItemsListFingerprint.match().run {
    val (itemsCopy, _, scrollStateCopy, _, defaultsEnd) = instructionMatches
    val items = itemsCopy.getInstruction<TwoRegisterInstruction>().registerA
    val scrollState = scrollStateCopy.getInstruction<TwoRegisterInstruction>().registerA
    val omitted = method.parameterRegister(OMITTED_PARAMETERS_PARAMETER)
    method.addInstructions(
        defaultsEnd.index + 1,
        """
            move/from16 t0, $omitted
            invoke-static { v$items, v$scrollState, t0 }, $SERVER_SORTING->sortedItems(Ljava/util/List;Ljava/lang/Object;I)Ljava/util/List;
            move-result-object v$items
        """,
    )
}

@Suppress("unused")
val sortServersByLatencyPatch: Patch = patch(
    name = "Sort servers by latency",
    description = "Shows latency, load and server features in the lists of countries, cities and servers, sorted by latency, load or both with a tap on the titles. " +
        "Measures latency by connecting to the listed servers, only while the VPN is off.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, snapshotStatesPatch, protonVpnServerSortingExtensionPatch, addResourcesPatch)

    execute {
        val rowItemType = ServerItemToStringFingerprint.originalClassDef.superclass!!
        addAppResources("protonvpn")
        fillAppliedPatch(VPN_SETTINGS_CLASS, "sortServers", sortServersByLatencyPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addServerSortingRow", "${SERVER_SORTING_PACKAGE}ServerSortingRow;")

        replaceServerStubs(rowItemType, keepServerInRowItems(rowItemType))
        sortListedRows()
        stopMeasuringWhenSheetChanges()
        showColumns()
    }
}
