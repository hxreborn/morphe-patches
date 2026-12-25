/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.punto.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.util.StringUtils.escapeString

private const val PREMIUM_PRODUCT = "premium_unlock"
private const val PREMIUM_PURCHASES_JSON =
    """{"purchases":[{"productIdentifier":"$PREMIUM_PRODUCT","purchaseState":"1","isAcknowledged":true}]}"""

private const val JAVASCRIPT_DIRECTORY = "assets/public/assets"
private const val IDENTIFIER = "[A-Za-z_$][A-Za-z0-9_$]*"

private val restorePurchasesButton = Regex(
    """onClick:($IDENTIFIER),disabled:($IDENTIFIER),className:"[^"]*",""" +
        """children:$IDENTIFIER\(\2\?"loading":"restorePurchases"\)""",
)

private val rateRow = Regex(
    """onClick:\(\)=>window\.open\("https://play\.google\.com/store/apps/details\?id=[^"]+","_blank"\)""" +
        """((?:(?!onClick:).)*)"rateMe"\)\}\),""" +
        """$IDENTIFIER\.jsx\("p",\{className:"[^"]*",children:$IDENTIFIER\("rateMeSubtitle"\)\}\)""",
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Removes ads, the premium card and the premium pop-up, puts Restore Purchases in place of " +
        "the Rate row in Settings, and unlocks all colors and the Golden Theme.",
) {
    compatibleWith(AppCompatibilities.PUNTO)
    dependsOn(removePairipProtectionPatch)

    execute {
        decode("$JAVASCRIPT_DIRECTORY/*.js")
        val scripts = resourceFile(JAVASCRIPT_DIRECTORY).listFiles { file -> file.extension == "js" }.orEmpty()
        requirePremiumProduct(scripts.asSequence().map { script -> script.readText() })

        GetPurchasesFingerprint.match().method.addInstructions(
            0,
            """
                new-instance v0, Lcom/getcapacitor/JSObject;
                const-string v1, "${escapeString(PREMIUM_PURCHASES_JSON)}"
                invoke-direct { v0, v1 }, Lcom/getcapacitor/JSObject;-><init>(Ljava/lang/String;)V
                invoke-virtual { p1, v0 }, Lcom/getcapacitor/PluginCall;->resolve(Lcom/getcapacitor/JSObject;)V
                return-void
            """,
        )

        val settingsPage = scripts.singleOrNull { script -> script.name.startsWith("SettingsPage-") }
            ?: throw PatchException("Expected one SettingsPage script in $JAVASCRIPT_DIRECTORY")
        settingsPage.writeText(replaceRateRowWithRestorePurchases(settingsPage.readText()))
    }
}

internal fun requirePremiumProduct(scripts: Sequence<String>) {
    if (scripts.none { javascript -> "\"$PREMIUM_PRODUCT\"" in javascript }) {
        throw PatchException(
            "No script in $JAVASCRIPT_DIRECTORY contains the product ID $PREMIUM_PRODUCT. " +
                "The app may have renamed its premium product, which would leave ads on.",
        )
    }
}

internal fun replaceRateRowWithRestorePurchases(javascript: String): String {
    val (restoreHandler, restoring) = restorePurchasesButton.singleMatch(javascript, "Restore Purchases button")
        .destructured
    val row = rateRow.singleMatch(javascript, "Rate row")
    val (beforeTitle) = row.destructured
    return javascript.replaceRange(
        row.range,
        "onClick:$restoreHandler,disabled:$restoring$beforeTitle\"restorePurchases\")})",
    )
}

private fun Regex.singleMatch(source: String, target: String): MatchResult {
    val matches = findAll(source).toList()
    return matches.singleOrNull() ?: throw PatchException("$target: expected one match, found ${matches.size}")
}
