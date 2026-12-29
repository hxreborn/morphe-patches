/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.country

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonvpn.misc.anchors.findPropertyField
import app.morphe.patches.protonvpn.misc.connectionpreferences.ConnectionCardViewStateToStringFingerprint
import app.morphe.patches.protonvpn.misc.ipaddress.LocationTextToStringFingerprint
import app.morphe.patches.protonvpn.misc.restrictions.filterConstructorProperty
import app.morphe.patches.protonvpn.misc.restrictions.filterReturnValue
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnCountryExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val RECT = "Landroid/graphics/RectF;"

private const val COUNTRY_PACKAGE = "Lapp/hxreborn/extension/protonvpn/country/"
private const val OWN_COUNTRY_CLASS = "${COUNTRY_PACKAGE}OwnCountry;"
private const val VPN_COUNTRY_CLASS = "${COUNTRY_PACKAGE}VpnCountry;"
private const val HIDDEN_MAP_CLASS = "${COUNTRY_PACKAGE}map/HiddenMap;"
private const val STOCK_MAP_CLASS = "${COUNTRY_PACKAGE}map/StockMap;"

private const val OWN_COUNTRY_NAME = "$OWN_COUNTRY_CLASS->displayedName($STRING)$STRING"
private const val OWN_MAP_COUNTRY = "$OWN_COUNTRY_CLASS->mapCountry($STRING)$STRING"
private const val VPN_COUNTRY_NAME = "$VPN_COUNTRY_CLASS->displayedName($STRING)$STRING"
private const val VPN_MAP_COUNTRY = "$VPN_COUNTRY_CLASS->mapCountry($STRING)$STRING"
private const val VPN_CONNECTION_LABELS = "$VPN_COUNTRY_CLASS->connectionLabels($OBJECT)$OBJECT"

@Suppress("unused")
val hideCountryPatch: Patch = patch(
    name = "Hide country",
    description = "Hides your own country on Home and the map. " +
        "A second switch hides the country and server you are connected to. " +
        "The empty map can be a globe you can spin, a drifting map or a tour of other countries.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, protonVpnCountryExtensionPatch)

    execute {
        fillAppliedPatch(VPN_SETTINGS_CLASS, "hideCountry", hideCountryPatch, withDescription = false)
        forwardStub(VPN_SETTINGS_CLASS, "addCountryRows", "${COUNTRY_PACKAGE}CountryRows;")
        fillLabelsNamed()
        fillWithoutCountry()
        hookServerListVersion()

        filterConstructorProperty(LocationTextToStringFingerprint, "country", OWN_COUNTRY_NAME)
        ownCountryMapHighlightFingerprint().match().run {
            val (_, createHighlight) = instructionMatches
            val country = createHighlight.instruction.argumentRegister(1)
            method.addInstructions(createHighlight.index, filterRegister(country, OWN_MAP_COUNTRY))
        }

        hideVpnCountryOnPhone()
        hideVpnCountryOnTv()
        drawHiddenMap()
    }
}

private fun fillLabelsNamed() {
    val labelsConstructor = ConnectionLabelsToStringFingerprint.constructor
    val featuresField = ConnectionLabelsToStringFingerprint.originalClassDef.instanceFields
        .single { it.type == "Ljava/util/Set;" }
    val labelsType = labelsConstructor.definingClass
    val gatewayConstructor = GatewayLabelToStringFingerprint.constructor
    val gatewayType = gatewayConstructor.definingClass
    mutableClassDefBy(VPN_COUNTRY_CLASS).replaceStub(
        "labelsNamed",
        6,
        """
            check-cast p0, $labelsType
            iget-object v0, p0, $featuresField
            new-instance v1, $gatewayType
            const/4 v2, 0x0
            invoke-direct { v1, p1, v2 }, $gatewayConstructor
            new-instance v3, $labelsType
            invoke-direct { v3, v1, v2, v0 }, $labelsConstructor
            return-object v3
        """,
    )
}

private fun fillWithoutCountry() {
    val profileConstructor = ProfileLabelToStringFingerprint.constructor
    val profileType = profileConstructor.definingClass
    val profileFields = profileConstructor.assignedFields()
    val countryField = profileFields.filter { it?.type == STRING }[1]
    val arguments = profileFields.withIndex().joinToString("\n") { (index, field) ->
        when {
            field == null -> "const/4 v${index + 1}, 0x0"
            field == countryField -> "const-string v${index + 1}, \"\""
            field.type == "Z" -> "iget-boolean v${index + 1}, p0, $field"
            else -> "iget-object v${index + 1}, p0, $field"
        }
    }
    mutableClassDefBy(VPN_COUNTRY_CLASS).replaceStub(
        "withoutCountry",
        profileFields.size + 2,
        """
            check-cast p0, $profileType
            new-instance v0, $profileType
            $arguments
            invoke-direct/range { v0 .. v${profileFields.size} }, $profileConstructor
            return-object v0
        """,
    )
}

private fun hookServerListVersion() {
    ServerListVersionFingerprint.match().run {
        val (_, assignment, update) = instructionMatches
        val register = assignment.getInstruction<TwoRegisterInstruction>().registerA
        val updateMethod = update.getInstruction<ReferenceInstruction>().reference as MethodReference
        val versionType = updateMethod.definingClass
        method.addInstructions(
            assignment.index + 1,
            "invoke-static { v$register }, $VPN_COUNTRY_CLASS->setServerListVersion($OBJECT)V",
        )
        mutableClassDefBy(VPN_COUNTRY_CLASS).replaceStub(
            "increment",
            3,
            """
                check-cast p0, $versionType
                invoke-virtual { p0 }, $versionType->getValue()$OBJECT
                move-result-object v0
                check-cast v0, Ljava/lang/Integer;
                invoke-virtual { v0 }, Ljava/lang/Integer;->intValue()I
                move-result v0
                add-int/lit8 v0, v0, 0x1
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                const/4 v1, 0x0
                invoke-virtual { p0, v1, v0 }, $updateMethod
                return-void
            """,
        )
    }
}

private fun hideVpnCountryOnPhone() {
    filterConstructorProperty(
        ConnectionCardViewStateToStringFingerprint,
        "connectIntentViewState",
        "$VPN_COUNTRY_CLASS->cardLabels(${OBJECT}Z)$OBJECT",
        listOf(findPropertyField(ConnectionCardViewStateToStringFingerprint, "isConnectedOrConnecting")),
    )

    val labelsType = ConnectionLabelsToStringFingerprint.originalClassDef.type
    ConnectionDetailsToStringFingerprint.constructor.apply {
        val userIp = parameterTypes.indexOfFirst { it == STRING }
        filterParameters(STRING, VPN_COUNTRY_NAME, firstIndex = userIp + 1)
        filterParameters(labelsType, VPN_CONNECTION_LABELS)
    }
    ReconnectionToStringFingerprint.constructor.filterParameters(STRING, VPN_COUNTRY_NAME)
    filterConstructorProperty(
        ProfileOverrideToStringFingerprint,
        "primaryLabel",
        "$VPN_COUNTRY_CLASS->profileLabel($OBJECT)$OBJECT",
    )

    vpnCountryMapHighlightFingerprint().match().filterResult(2, VPN_MAP_COUNTRY)
    ServerDisplayNameFingerprint.method.filterReturnValue(VPN_COUNTRY_NAME)

    QuickTileServerNameFingerprint.match().run {
        val (_, serverName) = instructionMatches
        val register = serverName.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructions(
            serverName.index + 1,
            """
                invoke-static { p0, v$register }, $VPN_COUNTRY_CLASS->tileServerName(Landroid/content/Context;$STRING)$STRING
                move-result-object v$register
            """,
        )
    }

    ConnectedDotFingerprint.match().run {
        val (_, shouldDraw, skipIfUnchanged) = instructionMatches
        val endGroup = instructionMatches.last()
        val register = shouldDraw.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructionsWithLabels(
            skipIfUnchanged.index + 1,
            """
                invoke-static { }, $VPN_COUNTRY_CLASS->isHidden()Z
                move-result v$register
                if-nez v$register, :end_group
            """,
            ExternalLabel("end_group", method.getInstruction(endGroup.index)),
        )
    }
}

private fun hideVpnCountryOnTv() {
    TvConnectedCountryFingerprint.match().filterResult(1, VPN_MAP_COUNTRY)
    TvQuickConnectCountryFingerprint.match()
        .filterResult(2, "$VPN_COUNTRY_CLASS->quickConnectCountry($STRING)$STRING")

    tvLocationFingerprint().match().run {
        val (_, vpnLocation, ownLocation) = instructionMatches
        listOf(ownLocation to OWN_COUNTRY_NAME, vpnLocation to VPN_COUNTRY_NAME).forEach { (location, filter) ->
            val label = location.instruction.argumentRegister(1)
            method.addInstructionsAtControlFlowLabel(location.index, filterRegister(label, filter))
        }
    }
}

private fun drawHiddenMap() {
    MapRendererConfigToStringFingerprint.constructor.run {
        addInstructions(
            implementation!!.instructions.lastIndex,
            "invoke-static { p1, p2, p3, p4 }, $HIDDEN_MAP_CLASS->setColors(IIII)V",
        )
    }
    mapDrawFingerprint().match().run {
        val (renderData, _, bitmap, _, pin) = instructionMatches
        val renderDataField = renderData.getInstruction<ReferenceInstruction>().reference as FieldReference
        val pinType = pin.getInstruction<ReferenceInstruction>().reference.toString()
        val register = bitmap.getInstruction<TwoRegisterInstruction>().registerA
        method.addInstructionsWithLabels(
            bitmap.index,
            """
                invoke-static/range { p0 .. p1 }, $HIDDEN_MAP_CLASS->draw(Landroid/view/View;Landroid/graphics/Canvas;)Z
                move-result v$register
                if-eqz v$register, :stock
                return-void
            """,
            ExternalLabel("stock", method.getInstruction(bitmap.index)),
        )
        fillStockMap(classDef, renderDataField, pinType)
    }
}

private fun fillStockMap(mapView: ClassDef, shownDataField: FieldReference, pinType: String) {
    val pendingDataField = mapView.instanceFields
        .single { it.type == shownDataField.type && it.name != shownDataField.name }
    val regionType = findPropertyField(MapRenderDataToStringFingerprint, "region").type
    val pinPosition = classDefBy(pinType).instanceFields.single { it.type == regionType }
    val toRect = classDefBy(regionType).methods
        .single { it.returnType == RECT && it.parameterTypes.isEmpty() }
    val paintsField = mapView.instanceFields.single { it.type == "Ljava/util/LinkedHashMap;" }

    mutableClassDefBy(STOCK_MAP_CLASS).run {
        fun fillFromRenderData(property: String, dataField: FieldReference, read: String = "") {
            val field = findPropertyField(MapRenderDataToStringFingerprint, property)
            replaceStub(
                property,
                2,
                """
                    check-cast p0, ${mapView.type}
                    iget-object v0, p0, $dataField
                    iget-object v0, v0, $field
                    $read
                    return-object v0
                """,
            )
        }

        val readRect = """
            invoke-virtual { v0 }, $toRect
            move-result-object v0
        """
        fillFromRenderData("region", shownDataField, readRect)
        fillFromRenderData("pins", shownDataField)
        fillFromRenderData("stage", pendingDataField)
        replaceStub(
            "pinPosition",
            2,
            """
                check-cast p0, $pinType
                iget-object v0, p0, $pinPosition
                $readRect
                return-object v0
            """,
        )
        replaceStub(
            "pinPaint",
            3,
            """
                check-cast p0, ${mapView.type}
                iget-object v0, p0, $paintsField
                invoke-interface { v0, p1 }, Ljava/util/Map;->get($OBJECT)$OBJECT
                move-result-object v0
                return-object v0
            """,
        )
    }
}

private val Fingerprint.constructor
    get() = classDef.methods.single { it.name == "<init>" }

private fun filterRegister(register: Int, filter: String) = """
    invoke-static { v$register }, $filter
    move-result-object v$register
"""

private fun Match.filterResult(resultMatch: Int, filter: String) {
    val result = instructionMatches[resultMatch]
    val register = result.getInstruction<OneRegisterInstruction>().registerA
    method.addInstructions(result.index + 1, filterRegister(register, filter))
}

private fun MutableMethod.filterParameters(type: String, filter: String, firstIndex: Int = 0) {
    for (index in firstIndex..parameterTypes.lastIndex) {
        if (parameterTypes[index].toString() != type) continue
        val parameter = parameterRegister(index)
        addInstructions(
            0,
            """
                invoke-static { $parameter }, $filter
                move-result-object $parameter
                check-cast $parameter, $type
            """,
        )
    }
}

private fun MutableMethod.assignedFields(): List<FieldReference?> {
    val fields = implementation!!.instructions
        .filter { it.opcode.name.startsWith("iput") }
        .associate { (it as TwoRegisterInstruction).registerA to (it as ReferenceInstruction).reference as FieldReference }
    return parameterTypes.indices.map { fields[parameterRegisterNumber(it)] }
}
