/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/patreon/search/SearchSuggestions;"

@Suppress("unused")
val hideSearchSuggestionsPatch: Patch = patch(
    name = "Hide search suggestions",
    description = "Removes suggested creators and topics from Explore.",
) {
    compatibleWith(AppCompatibilities.PATREON)
    dependsOn(patchesSettingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS_DESCRIPTOR, hideSearchSuggestionsPatch)
        val constructor = ExploreSectionConstructorFingerprint.method
        val (displayType, sectionType) = constructor.parameterTypes.slice(5..6).map { classDefBy(it.toString()) }
        if (displayType.fields.none { it.name == "TWO_ROW_TOPIC_CAROUSEL" } ||
            sectionType.fields.none { it.name == "SUGGESTED_CAMPAIGNS" }
        ) {
            throw PatchException("Explore section constructor parameters are not the display type and section type")
        }
        constructor.addInstructions(
            0,
            """
                invoke-static/range { p6 .. p8 }, $EXTENSION_CLASS_DESCRIPTOR->filterItems(Ljava/lang/Enum;Ljava/lang/Enum;Ljava/util/List;)Ljava/util/List;
                move-result-object p8
            """,
        )
    }
}
