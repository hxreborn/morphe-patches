/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.export

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.netanalyzer.shared.propertyFields
import app.morphe.patches.netanalyzer.shared.registerAtLaunch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val INFORMATION_EXPORT_CLASS = "Lapp/hxreborn/extension/netanalyzer/export/InformationExport;"
private const val EXTERNAL_IP_CLASS = "Lapp/hxreborn/extension/netanalyzer/externalip/ExternalIp;"
private const val REGISTRATION_SEPARATOR = ";"
private const val LIST_SEPARATOR = ","
private const val CONNECTION_SLOT_FIELDS = 8
private val SIM_SLOTS = (1..4).map { "sim$it" }

private val CONNECTION_PROPERTIES = listOf(
    "name", "available", "address", "mask", "gateway", "dns", "addresses6", "gateway6", "dns6",
)
private val WIFI_PROPERTIES = listOf(
    "enabled", "supplicantState", "mac", "leaseTime", "ssid", "hidden", "bssid", "channel", "frequency",
    "wifiStandard", "linkSpeed", "rxLinkSpeed", "txLinkSpeed", "maxRxLinkSpeed", "maxTxLinkSpeed",
)
private val SIM_PROPERTIES = listOf(
    "available", "dataState", "dataActivity", "roaming", "simState", "simOperatorName", "simMccMnc",
    "simCountryIso", "operatorName", "mccMnc", "countryIso", "networkType", "phoneType",
)
private val PROXY_PROPERTIES = listOf("proxyHost", "proxyPort")

private fun ClassDef.fieldNames(properties: List<String>): String {
    val fields = propertyFields()
    return properties.joinToString(LIST_SEPARATOR) { property ->
        "$property=${fields[property] ?: throw PatchException("$type has no $property property")}"
    }
}

private fun connectionsGetter(netState: String, connectionType: String): Method =
    classDefBy(netState).methods.singleOrNull { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            classDefByOrNull(method.returnType)?.instanceFields?.toList()?.let { fields ->
                fields.size == CONNECTION_SLOT_FIELDS && fields.all { it.type == connectionType }
            } == true
    } ?: throw PatchException("$netState has no getter for $CONNECTION_SLOT_FIELDS $connectionType slots")

private fun Fingerprint.getter(): Method = match().originalMethod

internal fun registerInformationExport() {
    val connection = NetInfoToStringFingerprint.match().classDef
    val wifi = WifiNetInfoToStringFingerprint.match().classDef
    val sim = SimInfoToStringFingerprint.match().classDef
    val multiSim = MultiSimInfoToStringFingerprint.match().classDef
    val proxy = ProxySettingsToStringFingerprint.match().classDef
    val ipInfo = IpInfoToStringFingerprint.match().classDef

    val wifiGetter = informationGetterFingerprint(wifi.type).getter()
    val getters = listOf(
        connectionsGetter(wifiGetter.definingClass, connection.type),
        wifiGetter,
        informationGetterFingerprint(multiSim.type).getter(),
        proxyGetterFingerprint(proxy.type).getter(),
    )
    val netState = getters.map { it.definingClass }.distinct().singleOrNull()
        ?: throw PatchException("The network state getters are in ${getters.map { it.definingClass }.distinct()}, expected one class")

    val holder = externalIpHolderFingerprint(ipInfo.type).match()
    val (_, firstHolderStore, _, secondHolderStore) = holder.instructionMatches
    val holderStores = listOf(firstHolderStore, secondHolderStore).map { store ->
        store.fieldReference
    }
    if (holderStores.any { it.definingClass != holder.classDef.type }) {
        throw PatchException("${holder.classDef.type} stores its external IP holders in ${holderStores.map { it.definingClass }}, expected itself")
    }

    val flowType = holderStores.map { it.type }.distinct().singleOrNull()
        ?: throw PatchException("The external IP holders have types ${holderStores.map { it.type }}, expected one")
    val flowValue = classDefBy(flowType).methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            method.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("$flowType has no single parameterless method returning Object")
    mutableClassDefBy(EXTERNAL_IP_CLASS).replaceStub(
        "flowValue",
        1,
        """
            check-cast p0, $flowType
            invoke-virtual { p0 }, ${descriptor(flowValue)}
            move-result-object p0
            return-object p0
        """,
    )

    val registration = listOf(
        getters.joinToString(LIST_SEPARATOR) { it.name },
        holderStores.joinToString(LIST_SEPARATOR) { it.name },
        connection.fieldNames(CONNECTION_PROPERTIES),
        wifi.fieldNames(WIFI_PROPERTIES),
        sim.fieldNames(SIM_PROPERTIES),
        multiSim.fieldNames(SIM_SLOTS),
        proxy.fieldNames(PROXY_PROPERTIES),
    ).joinToString(REGISTRATION_SEPARATOR)

    registerAtLaunch(
        "$INFORMATION_EXPORT_CLASS->register(Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/String;)V",
        registration,
        listOf(netState, holder.classDef.type),
    )
}
