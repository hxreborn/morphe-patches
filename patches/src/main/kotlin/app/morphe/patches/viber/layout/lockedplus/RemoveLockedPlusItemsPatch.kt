/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.lockedplus

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val STATUS_LAYOUT = "fragment_online_read_settings"

private val lockedItems = mapOf(
    STATUS_LAYOUT to listOf(
        "online_status_invisible_btn",
        "online_status_invisible_btn_divider",
        "read_status_invisible_btn",
        "read_status_invisible_btn_divider",
        "read_status_description",
    ),
    "fragment_viber_plus_settings" to listOf(
        "hide_badge_btn",
        "hide_badge_divider",
        "invisible_mode_btn",
        "invisible_mode_divider",
        "support_btn",
        "support_divider",
    ),
)

@Suppress("unused")
val removeLockedPlusItemsPatch: Patch = patch(
    name = "Remove locked Plus items",
    description = "Removes Invisible status options, Plus badge settings and locked Plus entries.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeLockedPlusItems", removeLockedPlusItemsPatch)
        val publicLayoutIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            lockedItems.keys.forEach { publicIds.createPublicId("layout", trimmedName(it)) }
            publicIds.getDefinedIds()
        }
        lockedItems.forEach { (layout, ids) ->
            val trimmedLayout = trimmedName(layout)
            resourceFile("res/layout/$layout.xml")
                .copyTo(resourceFile("res/layout/$trimmedLayout.xml", false), overwrite = true)
            document("res/layout/$trimmedLayout.xml").use { document ->
                ids.forEach { id -> document.hideItem(id) }
                if (layout == STATUS_LAYOUT) document.fillBackground()
            }
            val trimmedLayoutId = publicLayoutIds.getValue("layout" to trimmedLayout)
            inflateLayoutFingerprint(layout).match().apply {
                val layoutLiteral = instructionMatches.single()
                val layoutIndex = layoutLiteral.index
                val layoutRegister = layoutLiteral.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(
                    layoutIndex + 1,
                    """
                        invoke-static { }, $VIBER_SETTINGS_CLASS->removeLockedPlusItems()Z
                        move-result t0
                        if-eqz t0, :stock
                        const v$layoutRegister, $trimmedLayoutId
                    """,
                    ExternalLabel("stock", layoutIndex + 1),
                )
            }
        }
    }
}

private fun trimmedName(layout: String) = "hx_viber_$layout"

private fun Document.hideItem(id: String) {
    val rows = getElementsByTagName("*").asSequence()
        .filterIsInstance<Element>()
        .filter { it.getAttribute("android:id") == "@id/$id" }.toList()
    val row = rows.singleOrNull() ?: throw PatchException("Expected one @id/$id, found ${rows.size}")
    val container = createElement("FrameLayout").apply {
        setAttribute("android:layout_width", "match_parent")
        setAttribute("android:layout_height", "wrap_content")
        setAttribute("android:visibility", "gone")
    }
    row.parentNode.replaceChild(container, row)
    container.appendChild(row)
}

private fun Document.fillBackground() {
    documentElement.setAttribute("android:background", "?onlineReadButtonBackgroundColor")
    documentElement.childNodes.asSequence().filterIsInstance<Element>().single()
        .setAttribute("android:background", "?onlineReadBackground")
}
