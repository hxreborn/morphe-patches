/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.punto.misc.premium

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UnlockPremiumPatchTest {

    private val restoreButton =
        """e.jsx("button",{onClick:H,disabled:R,className:"link",children:t(R?"loading":"restorePurchases")})"""
    private val shareRow = """e.jsxs("button",{onClick:share,children:t("promoShare")})"""

    private fun row(onClick: String, labels: String) =
        """e.jsxs("button",{onClick:$onClick,className:"row",children:[e.jsx(Fe,{size:18}),$labels]})"""

    private val rateRow = row(
        """()=>window.open("https://play.google.com/store/apps/details?id=com.meloni.punto.app","_blank")""",
        """e.jsx("span",{children:t("rateMe")}),e.jsx("p",{className:"text",children:t("rateMeSubtitle")})""",
    )

    @Test
    fun replacesRateRowWithRestorePurchases() {
        val restoreRow = row("H,disabled:R", """e.jsx("span",{children:t("restorePurchases")})""")

        assertEquals(
            "$restoreButton,$restoreRow,$shareRow",
            replaceRateRowWithRestorePurchases("$restoreButton,$rateRow,$shareRow"),
        )
    }

    @Test
    fun rejectsSettingsPageWithoutRateRow() {
        assertFailsWith<PatchException> {
            replaceRateRowWithRestorePurchases("$restoreButton,$shareRow")
        }
    }

    @Test
    fun acceptsScriptsWithPremiumProduct() {
        requirePremiumProduct(sequenceOf("const a=1", """const co="premium_unlock""""))
    }

    @Test
    fun rejectsScriptsWithRenamedPremiumProduct() {
        assertFailsWith<PatchException> {
            requirePremiumProduct(sequenceOf("const a=1", """const co="premium_unlock_v2""""))
        }
    }
}
