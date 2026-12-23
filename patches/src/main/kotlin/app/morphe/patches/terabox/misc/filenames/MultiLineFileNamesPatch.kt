/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.filenames

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val FILE_NAME_LINES = "3"

private val GROWING_ROW_LAYOUTS = listOf("item_filelist_test_b", "item_dubox_file_list_test_b")

@Suppress("unused")
val multiLineFileNamesPatch: Patch = patch(
    name = "Multi-line file names",
    description = "Shows long file names on up to three lines in Files and search results.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("multiLineFileNames", multiLineFileNamesPatch)
        FileListTitleFingerprint.match().apply {
            val (singleLineCall) = instructionMatches
            method.removeInstruction(singleLineCall.index)
        }

        GROWING_ROW_LAYOUTS.forEach { layout ->
            document("res/layout/$layout.xml").use { it.elementWithId("text1").wrapFileName() }
        }

        document("res/layout/layout_file_item_linear.xml").use { document ->
            document.elementWithId("top_title_tv").wrapFileName()
            document.documentElement.apply {
                setAttribute("android:minHeight", getAttribute("android:layout_height"))
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:paddingTop", "@dimen/dimen_8dp")
                setAttribute("android:paddingBottom", "@dimen/dimen_8dp")
            }
            document.elementWithId("select_button").apply {
                setAttribute("android:layout_height", "0dp")
                listOf("android:paddingTop", "android:paddingBottom", "android:paddingVertical").forEach(::removeAttribute)
            }
            document.elementWithId("fl_top_title_container").apply {
                setAttribute("app:layout_constraintTop_toTopOf", "parent")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/bottom_sub_title_container")
                setAttribute("app:layout_constraintVertical_chainStyle", "packed")
            }
            document.elementWithId("bottom_sub_title_container").apply {
                setAttribute("app:layout_constraintTop_toBottomOf", "@id/fl_top_title_container")
                setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
            }
        }
    }
}

private fun Document.elementWithId(id: String): Element =
    getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/$id")

private fun Element.wrapFileName() {
    removeAttribute("android:singleLine")
    setAttribute("android:maxLines", FILE_NAME_LINES)
}
