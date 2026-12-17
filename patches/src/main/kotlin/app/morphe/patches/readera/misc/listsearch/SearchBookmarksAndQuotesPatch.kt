/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.listsearch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.readera.shared.stringNameByEnglishText
import app.morphe.patches.readera.shared.stringResourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.readeraSearchBookmarksAndQuotesExtensionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val LIST_SEARCH = "Lapp/hxreborn/extension/readera/listsearch/ListSearch;"
private const val SEARCH_VIEW = "Landroidx/appcompat/widget/SearchView;"
private val SEARCH_VIEW_METHODS = listOf("setIconifiedByDefault", "setQueryHint")
private const val BASE_ADAPTER = "Landroid/widget/BaseAdapter;"
private const val BOOKMARKS_EMPTY_TEXT = "To add a bookmark, tap the upper right corner while reading"
private const val QUOTES_EMPTY_TEXT = "All added quotes will be here"
private const val NOTHING_FOUND_TEXT = "Nothing found"
private const val SEARCH_HINT_TEXT = "Search…"

private var emptyTextIds = emptyList<Long>()
private var nothingFoundName = ""
private var searchHintName = ""
private val bookListStringsPatch = patch {
    execute {
        emptyTextIds = listOf(stringResourceId(BOOKMARKS_EMPTY_TEXT), stringResourceId(QUOTES_EMPTY_TEXT))
        nothingFoundName = stringNameByEnglishText(NOTHING_FOUND_TEXT)
        searchHintName = stringNameByEnglishText(SEARCH_HINT_TEXT)
    }
}

private class RowType(val type: String, val texts: List<FieldReference>)

private fun addSearchToBookList(emptyText: Long): RowType {
    val page = bookListPageFingerprint(emptyText).matchAll(1..1).single().method
    val adapter = page.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { (it as ReferenceInstruction).getReference<TypeReference>()!!.type }
        .singleOrNull { classDefBy(it).superclass == BASE_ADAPTER }
        ?: throw PatchException("Expected one row adapter created in ${page.definingClass}")

    page.findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { returnIndex ->
        val pageRegister = page.getInstruction<OneRegisterInstruction>(returnIndex).registerA
        page.addInstructionsAtControlFlowLabel(
            returnIndex,
            """
                invoke-static { p0, v$pageRegister }, $LIST_SEARCH->addSearchField(Ljava/lang/Object;Landroid/view/View;)Landroid/view/View;
                move-result-object v$pageRegister
            """,
        )
    }

    listOf(
        Triple("getCount", "size", "$LIST_SEARCH->filterRows(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;"),
        Triple("getItem", "get", "$LIST_SEARCH->filteredRows(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;"),
    ).forEach { (method, listMethod, rowsCall) ->
        val rows = bookListRowsFingerprint(adapter, method, listMethod).matchAll(1..1).single()
        val listRead = rows.instructionMatches.single()
        val listRegister = listRead.getInstruction<FiveRegisterInstruction>().registerC
        rows.method.addInstructions(
            listRead.index,
            """
                invoke-static { p0, v$listRegister }, $rowsCall
                move-result-object v$listRegister
            """,
        )
    }

    val scroll = bookListScrollFingerprint(page.definingClass).matchAll(1..1).single()
    val position = scroll.instructionMatches.first()
    val indexOf = position.getInstruction<FiveRegisterInstruction>()
    scroll.method.replaceInstruction(
        position.index,
        "invoke-static { p0, v${indexOf.registerC}, v${indexOf.registerD} }, " +
            "$LIST_SEARCH->rowPosition(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;)I",
    )

    val rowView = bookListRowViewFingerprint(adapter).matchAll(1..1).single()
    val instructions = rowView.method.instructions.toList()
    val rowType = instructions.drop(rowView.instructionMatches.single().index)
        .first { it.opcode == Opcode.CHECK_CAST }
        .let { (it as ReferenceInstruction).getReference<TypeReference>()!!.type }
    val texts = instructions.filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).getReference<FieldReference>()!! }
        .filter { it.definingClass == rowType && it.type == "Ljava/lang/String;" }
        .distinct()
    if (texts.isEmpty()) throw PatchException("No row text read in ${rowView.method.definingClass}.getView")
    return RowType(rowType, texts)
}

@Suppress("unused")
val searchBookmarksAndQuotesPatch = patch(
    name = "Search bookmarks and quotes",
    description = "Adds a search field to the Bookmarks and Quotes tabs inside a book. " +
        "The tab then lists only rows whose text or note contains what you type.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(
        patchesSettingsPatch,
        disableSignatureChecksPatch,
        readeraSearchBookmarksAndQuotesExtensionPatch,
        bookListStringsPatch,
    )

    execute {
        registerReadEraPatch(
            "Search bookmarks and quotes",
            "Adds a search field to the Bookmarks and Quotes tabs inside a book",
        )
        val searchView = classDefByOrNull(SEARCH_VIEW)
            ?.takeIf { view -> view.methods.map { it.name }.containsAll(SEARCH_VIEW_METHODS) }
            ?: throw PatchException("Expected $SEARCH_VIEW with $SEARCH_VIEW_METHODS")

        val rowTypes = emptyTextIds.map(::addSearchToBookList)

        mutableClassDefBy(LIST_SEARCH).apply {
            replaceResourceIdStubs(
                ResourceType.STRING,
                mapOf("nothingFoundId" to nothingFoundName, "searchHintId" to searchHintName),
            )
            replaceStub(
                "newSearchView",
                4,
                """
                    new-instance v0, ${searchView.type}
                    invoke-direct { v0, p0 }, ${searchView.type}-><init>(Landroid/content/Context;)V
                    const/4 v1, 0x0
                    invoke-virtual { v0, v1 }, ${searchView.type}->setIconifiedByDefault(Z)V
                    invoke-virtual { v0, p1 }, ${searchView.type}->setQueryHint(Ljava/lang/CharSequence;)V
                    return-object v0
                """,
            )
            replaceStub(
                "searchTexts",
                4,
                rowTypes.withIndex().joinToString("\n") { (index, row) ->
                    """
                        instance-of v0, p0, ${row.type}
                        if-eqz v0, :not_row_$index
                        check-cast p0, ${row.type}
                        const/16 v0, ${row.texts.size}
                        new-array v0, v0, [Ljava/lang/String;
                    """ + row.texts.withIndex().joinToString("\n") { (position, text) ->
                        """
                            iget-object v1, p0, ${descriptor(text)}
                            const/16 v2, $position
                            aput-object v1, v0, v2
                        """
                    } + """
                        return-object v0
                        :not_row_$index
                    """
                } + """
                    const/4 v0, 0x0
                    new-array v0, v0, [Ljava/lang/String;
                    return-object v0
                """,
            )
        }
    }
}
