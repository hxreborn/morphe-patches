/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.ridmik.misc.settings.markPatchApplied
import app.morphe.patches.ridmik.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.doRecursively
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.io.File
import org.w3c.dom.Element

private const val AD_SLOT_ID = "@id/adsParent"

private val collapseAdSlotsPatch = patch {
    execute {
        val layouts = decode("res/layout*")
        val slotLayouts = layouts.filter { path -> AD_SLOT_ID in resourceFile(path).readText() }
        if (slotLayouts.isEmpty()) throw PatchException("No layout contains $AD_SLOT_ID")

        val slotLayoutReferences = mutableSetOf<String>()
        slotLayouts.forEach { path ->
            document(path).use { document ->
                if (document.documentElement.getAttribute("android:id") == AD_SLOT_ID) {
                    slotLayoutReferences += "@layout/${File(path).nameWithoutExtension}"
                }
                document.documentElement.hideMatching { it.getAttribute("android:id") == AD_SLOT_ID }
            }
        }

        layouts.filter { path -> slotLayoutReferences.any { it in resourceFile(path).readText() } }.forEach { path ->
            document(path).use { document ->
                document.documentElement.hideMatching {
                    it.tagName == "include" && it.getAttribute("layout") in slotLayoutReferences
                }
            }
        }
    }
}

private fun Element.hideMatching(predicate: (Element) -> Boolean) = doRecursively { node ->
    if (node is Element && predicate(node)) node.setAttribute("android:visibility", "gone")
}

@Suppress("unused")
val removeAdsPatch: Patch = patch(
    name = "Remove ads",
    description = "Removes banner, full-screen and app-open ads from the keyboard and the app, " +
        "and sponsored results in GIF search.",
) {
    compatibleWith(AppCompatibilities.RIDMIK_KEYBOARD)

    dependsOn(collapseAdSlotsPatch, spoofCertificateHeaderPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeAds", removeAdsPatch)
        KeyboardPremiumStatusFingerprint.method.returnEarly(true)
        AppPremiumStatusFingerprint.method.returnEarly(true)
        EmojiSearchAdLoadFingerprint.method.returnEarly()
        StoreAdRowFingerprint.method.returnEarly()

        GifAdsEnabledFingerprint.matchAll(2..2).forEach { match ->
            val (_, _, adsEnabledResult) = match.instructionMatches
            val resultIndex = adsEnabledResult.index
            val resultRegister = match.method.getInstruction<OneRegisterInstruction>(resultIndex).registerA
            match.method.addInstruction(resultIndex + 1, "const/4 v$resultRegister, 0x0")
        }
    }
}
