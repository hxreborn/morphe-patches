/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.filenames

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.teraboxMultiLineFileNamesExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.replaceArrayStub
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/terabox/files/MultiLineFileNames;"
private const val CONSTRAINT_LAYOUT = "Landroidx/constraintlayout/widget/ConstraintLayout;"
private const val FILE_NAME_LINES = "3"
private const val FIXED_HEIGHT_ROW_LAYOUT = "layout_file_item_linear"
private const val LIST_ITEM_FACTORIES = 2

private val GROWING_ROW_LAYOUTS = listOf("item_filelist_test_b", "item_dubox_file_list_test_b")
private val ROW_LAYOUTS = GROWING_ROW_LAYOUTS + FIXED_HEIGHT_ROW_LAYOUT
private val ROW_ADAPTERS = listOf("FileListAdapter", "MyDuboxAdapter", "OfflineFileAdapter")

@Suppress("unused")
val multiLineFileNamesPatch: Patch = patch(
    name = "Multi-line file names",
    description = "Shows long file names on up to three lines in Files and search results.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch, teraboxMultiLineFileNamesExtensionPatch)

    execute {
        markPatchApplied("multiLineFileNames", multiLineFileNamesPatch)
        FileListTitleFingerprint.match().apply {
            val (singleLineCall) = instructionMatches
            val fileName = singleLineCall.instruction.argumentRegister(0)
            method.replaceInstruction(
                singleLineCall.index,
                "invoke-static { v$fileName }, $EXTENSION_CLASS->limitToSingleLine(Landroid/widget/TextView;)V",
            )
        }

        ROW_LAYOUTS.forEach { layout ->
            resourceFile("res/layout/$layout.xml")
                .copyTo(resourceFile("res/layout/${multiLine(layout)}.xml", false), overwrite = true)
        }
        val layoutIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            ROW_LAYOUTS.forEach { publicIds.createPublicId("layout", multiLine(it)) }
            publicIds.getDefinedIds()
        }
        mutableClassDefBy(EXTENSION_CLASS).apply {
            fun replaceLayouts(stub: String, layouts: List<String>) =
                replaceArrayStub(stub, "I", Int.SIZE_BYTES, layouts.map { layoutIds.getValue("layout" to it).toString() })

            replaceLayouts("stockRowLayouts", ROW_LAYOUTS)
            replaceLayouts("multiLineRowLayouts", ROW_LAYOUTS.map(::multiLine))
        }
        ROW_ADAPTERS.forEach { rowInflateFingerprint(it).match().chooseRowLayout() }
        ListItemInflateFingerprint.matchAll(LIST_ITEM_FACTORIES..LIST_ITEM_FACTORIES).forEach { it.chooseRowLayout() }
        if (packageMetadata.versionName != "4.31.0") {
            FilesRowHeightFingerprint.match().growWithFileName()
        }

        GROWING_ROW_LAYOUTS.forEach { layout ->
            document("res/layout/${multiLine(layout)}.xml").use { it.elementWithId("text1").wrapFileName() }
        }

        document("res/layout/${multiLine(FIXED_HEIGHT_ROW_LAYOUT)}.xml").use { document ->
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

private fun multiLine(layout: String) = "hx_terabox_multi_line_$layout"

private fun Match.chooseRowLayout() {
    val (inflate) = instructionMatches
    val layout = inflate.instruction.argumentRegister(1)
    method.addInstructions(
        inflate.index,
        """
            invoke-static { v$layout }, $EXTENSION_CLASS->rowLayout(I)I
            move-result v$layout
        """,
    )
}

private fun Match.growWithFileName() {
    val setHeight = instructionMatches.last()
    val height = setHeight.getInstruction<TwoRegisterInstruction>().registerA
    method.addInstructions(
        setHeight.index,
        """
            check-cast p1, $CONSTRAINT_LAYOUT
            invoke-virtual { p1, v$height }, $CONSTRAINT_LAYOUT->setMinHeight(I)V
            invoke-static { v$height }, $EXTENSION_CLASS->rowHeight(I)I
            move-result v$height
        """,
    )
}

private fun Document.elementWithId(id: String): Element =
    getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/$id")

private fun Element.wrapFileName() {
    removeAttribute("android:singleLine")
    setAttribute("android:maxLines", FILE_NAME_LINES)
}
