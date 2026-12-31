/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.serversorting

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.protonvpn.misc.anchors.ServerGroupToStringFingerprint
import app.morphe.patches.protonvpn.misc.compose.snapshotStatesPatch
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnServerSortingExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SERVER_SORTING_PACKAGE = "Lapp/hxreborn/extension/protonvpn/serversorting/"
private const val SERVER_SORTING = "${SERVER_SORTING_PACKAGE}ServerSorting;"
private const val CONNECTING_DOMAIN = "Lcom/protonvpn/android/servers/api/ConnectingDomain;"
private const val PROTOCOL_SELECTION = "Lcom/protonvpn/android/vpn/ProtocolSelection;"
private const val LIST_PARAMETER = 1
private const val SCROLL_STATE_PARAMETER = 2
private const val OMITTED_PARAMETERS_PARAMETER = 10
private const val OMITTED_SCROLL_STATE = "0x4"
private const val HEADER_ARGUMENT = 0
private const val COMPOSER_ARGUMENT = 3
private const val PADDING_BELOW_BUTTONS_DP = 4f

private fun keepServerInRowItem(): String {
    val serverField = ServerItemToStringFingerprint.classDef.addPublicField("hxServer", SERVER)
    serverItemFingerprint().match().run {
        val returnItem = instructionMatches.last()
        val item = returnItem.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructions(returnItem.index, "iput-object p0, v$item, $serverField")
    }
    return serverField
}

private fun replaceServerStubs(serverField: String) {
    val serverGroup = ServerGroupToStringFingerprint.originalClassDef
    val rowItemType = ServerItemToStringFingerprint.originalClassDef.superclass
    val isScrolling = scrollInProgressFingerprint().originalMethod
    val rowItem = serverGroup.fields.single { it.type == rowItemType }

    mutableClassDefBy("${SERVER_SORTING_PACKAGE}HostServers;").apply {
        replaceStub("rowItem", 2, readIfInstance(serverGroup.type, descriptor(rowItem)))
        replaceStub("server", 2, readIfInstance(serverItemType, serverField))
        replaceStub("isScrolling", 1, returnFlag(isScrolling.definingClass, descriptor(isScrolling)))
        replaceStub("isOnline", 1, returnFlag(SERVER, "$SERVER->getOnline()Z"))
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
        replaceStub("isDomainOnline", 1, returnFlag(CONNECTING_DOMAIN, "$CONNECTING_DOMAIN->isOnline()Z"))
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

private fun returnFlag(type: String, getter: String) = """
    check-cast p0, $type
    invoke-virtual { p0 }, $getter
    move-result p0
    return p0
"""

private fun replaceSortButtonStubs() {
    val filterButton = FilterButtonToStringFingerprint.originalClassDef
    val constructor = filterButton.methods.single { it.name == "<init>" }
    val (filterType, _, _, _, clickType) = constructor.parameterTypes.map(CharSequence::toString)
    val header = headerRowFingerprint().match()
    val (modifier, padding) = header.instructionMatches
    val composerType = header.originalMethod.parameterTypes[COMPOSER_ARGUMENT]

    mutableClassDefBy("${SERVER_SORTING_PACKAGE}SortButtons;").apply {
        replaceStub("filterType", 1, "const-class v0, $filterType\nreturn-object v0")
        replaceStub("clickType", 1, "const-class v0, $clickType\nreturn-object v0")
        replaceStub(
            "filterButton",
            11,
            """
                new-instance v0, ${filterButton.type}
                move-object v1, p0
                check-cast v1, $filterType
                move v2, p1
                move v3, p2
                move v4, p3
                move-object v5, p4
                check-cast v5, $clickType
                invoke-direct/range { v0 .. v5 }, ${descriptor(constructor)}
                return-object v0
            """,
        )
        replaceStub(
            "showRow",
            9,
            """
                sget-object v0, ${descriptor(modifier.fieldReference)}
                const/4 v1, 0x0
                move v2, p1
                const/4 v3, 0x0
                const v4, ${PADDING_BELOW_BUTTONS_DP.toRawBits()}
                const/4 v5, 0x0
                invoke-static/range { v0 .. v5 }, ${descriptor(padding.methodReference)}
                move-result-object v0
                check-cast p2, $composerType
                invoke-static { v5, p2, v0, p0 }, ${descriptor(filterButtonsRowFingerprint().originalMethod)}
                return-void
            """,
        )
    }
}

private fun stopMeasuringWhenListChanges() = OpenListSetterFingerprint.method.addInstruction(
    0,
    "invoke-static { }, $SERVER_SORTING->onListChanged()V",
)

private fun addSortButtons() = listItemFingerprint().match().run {
    val headerCall = instructionMatches.last()
    val header = headerCall.instruction.argumentRegister(HEADER_ARGUMENT)
    val composer = headerCall.instruction.argumentRegister(COMPOSER_ARGUMENT)
    method.addInstructions(
        headerCall.index,
        "invoke-static { v$header, v$composer }, " +
            "$SERVER_SORTING->addSortButtons(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}

private fun sortSheetServerList() = ServerGroupItemsListFingerprint.method.apply {
    val items = parameterRegister(LIST_PARAMETER)
    val scrollState = parameterRegister(SCROLL_STATE_PARAMETER)
    addInstructionsWithLabels(
        0,
        """
            and-int/lit8 v0, ${parameterRegister(OMITTED_PARAMETERS_PARAMETER)}, $OMITTED_SCROLL_STATE
            if-nez v0, :outside_sheet
            invoke-static/range { $items .. $scrollState }, $SERVER_SORTING->sortedItems(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
            move-result-object $items
        """,
        ExternalLabel("outside_sheet", getInstruction(0)),
    )
}

private fun showLatencyBelowServerName() = rowCaptionFingerprint().match().run {
    val (_, serverCheck, _, captionCheck) = instructionMatches
    val rowItem = serverCheck.getInstruction<TwoRegisterInstruction>().registerB
    val caption = captionCheck.getInstruction<OneRegisterInstruction>().registerA
    val free = method.findFreeRegister(captionCheck.index, rowItem, caption)
    if (rowItem > 15 || free > 15) throw PatchException("No low registers for the caption in ${descriptor(method)}")
    method.addInstructionsAtControlFlowLabel(
        captionCheck.index,
        """
            move-object/from16 v$free, v$caption
            invoke-static { v$rowItem, v$free }, $SERVER_SORTING->caption(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$free
            move-object/from16 v$caption, v$free
        """,
    )
}

@Suppress("unused")
val sortServersByLatencyPatch: Patch = patch(
    name = "Sort servers by latency",
    description = "Shows the latency of each server and adds buttons to sort a server list by load or latency. " +
        "Measures latency by connecting to the servers in the open list, only while the VPN is off.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, snapshotStatesPatch, protonVpnServerSortingExtensionPatch, addResourcesPatch)

    execute {
        addAppResources("protonvpn")
        fillAppliedPatch(VPN_SETTINGS_CLASS, "sortServers", sortServersByLatencyPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addServerSortingRow", "${SERVER_SORTING_PACKAGE}ServerSortingRow;")

        replaceServerStubs(keepServerInRowItem())
        replaceSortButtonStubs()
        sortSheetServerList()
        stopMeasuringWhenListChanges()
        addSortButtons()
        showLatencyBelowServerName()
    }
}
