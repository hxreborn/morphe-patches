/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.what3words.misc.map

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val GOOGLE = "GOOGLE"
private const val MAPBOX = "MAPBOX"
private const val DEFAULT_VALUE_LOOKBEHIND = 3

@Suppress("unused")
val useMapboxMapPatch = patch(
    name = "Use Mapbox map",
    description = "Draws the map with Mapbox instead of Google Maps.",
) {
    compatibleWith(AppCompatibilities.WHAT3WORDS)

    execute {
        val (key, storePreference) = AppPrefsManagerFingerprint.instructionMatches
        val mapType = AppPrefsManagerFingerprint.method.instructions
            .subList(key.index - DEFAULT_VALUE_LOOKBEHIND, storePreference.index)
            .mapNotNull { it.getReference<FieldReference>() }
            .single { it.name == GOOGLE }
            .type

        if (classDefBy(mapType).staticFields.none { it.name == MAPBOX }) {
            throw PatchException("Map type enum has no $MAPBOX")
        }

        getMapTypeFingerprint(storePreference.fieldReference!!).method.addInstructions(
            0,
            """
                sget-object v0, $mapType->$MAPBOX:$mapType
                invoke-virtual { v0 }, $mapType->ordinal()I
                move-result v0
                return v0
            """,
        )
    }
}
