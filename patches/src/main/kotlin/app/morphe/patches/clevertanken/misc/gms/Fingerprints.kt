/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val BASE_MAP_FRAGMENT = "Lde/mobilesoftwareag/clevertanken/fragments/BaseMapFragment;"

internal object LoadMapsRendererFingerprint : Fingerprint(
    returnType = "Landroid/content/Context;",
    parameters = listOf("Landroid/content/Context;", "Lcom/google/android/gms/maps/MapsInitializer\$Renderer;"),
    isStatic = true,
    filters = listOf(
        string("com.google.android.gms.maps_core_dynamite"),
        methodCall(definingClass = "Lcom/google/android/gms/dynamite/DynamiteModule;", name = "load"),
        fieldAccess(type = "Landroid/content/Context;", opcode = Opcode.SPUT_OBJECT),
    ),
)

internal object CheckMapServicesFingerprint : Fingerprint(
    definingClass = BASE_MAP_FRAGMENT,
    name = "onCreate",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
            name = "isGooglePlayServicesAvailable",
        ),
    ),
)

internal object ShowMissingMapServicesFingerprint : Fingerprint(
    definingClass = BASE_MAP_FRAGMENT,
    name = "showNoGooglePlayServicesDialog",
)

internal object ShowPositionFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/maps/GoogleMap;",
    name = "setMyLocationEnabled",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Z"),
)
