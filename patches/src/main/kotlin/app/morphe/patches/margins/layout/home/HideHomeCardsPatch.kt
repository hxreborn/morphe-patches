/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.margins.layout.home

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.hermes.hermesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.expo.disableOtaUpdatesPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val UNDEFINED_REGISTER = "02"

private class HomeChildren(private val arrayRegister: String, childRegisters: String) {
    private val childRegisters = childRegisters.split(" ")

    fun definitions(hiddenIndices: List<Int> = emptyList()) =
        childRegisters.withIndex().joinToString(" ") { (index, register) ->
            "5A $arrayRegister ${if (index in hiddenIndices) UNDEFINED_REGISTER else register} %02X".format(index)
        }
}

private val HOME_CHILDREN_BY_VERSION_CODE = mapOf(
    "142" to HomeChildren("40", "45 3D 44 3C 3B 3A 38 43 37 17 42 41"),
    "145" to HomeChildren("3E", "43 3B 42 3A 39 38 36 41 35 15 40 3F"),
)

private enum class HomeCard(
    val optionKey: String,
    val label: String,
    val childIndices: List<Int>,
) {
    SEARCH_BY_VIBES("hideSearchByVibes", "Search by Vibes", listOf(4)),
    YOU_MIGHT_ALSO_LIKE("hideYouMightAlsoLike", "You Might Also Like", listOf(6)),
    BOOK_CLUBS("hideBookClubs", "Book clubs", listOf(7, 8)),
}

@Suppress("unused")
val hideHomeCardsPatch = patch(
    name = "Hide home cards",
    description = "Hides Search by Vibes, You Might Also Like and Book clubs from the Home tab. " +
        "Each card has its own option. Disables OTA updates.",
) {
    compatibleWith(AppCompatibilities.MARGINS)
    availability(requireStandardInstall)

    val hideCardOptions = HomeCard.entries.associateWith { card ->
        booleanOption(
            key = card.optionKey,
            default = true,
            title = "Hide ${card.label}",
            description = "Hides the ${card.label} card from the Home tab.",
        )
    }

    dependsOn(
        removePairipProtectionPatch,
        spoofCertificateHeaderPatch,
        disableOtaUpdatesPatch,
        hermesPatch {
            val hiddenIndices = hideCardOptions
                .filterValues { it.value == true }
                .keys
                .flatMap { it.childIndices }

            val homeChildren = HOME_CHILDREN_BY_VERSION_CODE[packageMetadata.versionCode]
                ?: throw PatchException("The Home cards of version ${packageMetadata.versionName} are not supported")

            setOf(homeChildren.definitions() to homeChildren.definitions(hiddenIndices))
        },
    )
}
