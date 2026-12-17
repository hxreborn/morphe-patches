/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vllo.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.vllo.misc.pairip.restoreStartupPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

private val hideStoreButtonPatch = patch {
    execute {
        val layouts = listDecodableFiles("res/layout*/controller_main_v6.xml")
        check(layouts.isNotEmpty()) { "No main-screen layout found" }
        layouts.forEach { layout ->
            document(layout).use { document ->
                val images = document.getElementsByTagName("ImageView")
                (0 until images.length)
                    .map { images.item(it) as Element }
                    .single { it.getAttribute("android:id") == "@id/btn_premium_icon" }
                    .setAttribute("android:visibility", "gone")
            }
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks premium editing features, removes ads and the export watermark, and skips " +
        "the ad before importing audio. Hides the store button. The AI tools are not included.",
) {
    compatibleWith(AppCompatibilities.VLLO)

    dependsOn(restoreStartupPatch, removePairipProtectionPatch, hideStoreButtonPatch)

    availability(requireArm64)

    execute {
        val (allFeaturesWrite) = EntitlementEnumFingerprint.match().instructionMatches
        val allFeatures = allFeaturesWrite.getInstruction<ReferenceInstruction>().getReference<FieldReference>()!!

        premiumEntitlementCheckFingerprint(allFeatures.definingClass, allFeatures.name)
            .method.returnEarly(true)
    }
}
