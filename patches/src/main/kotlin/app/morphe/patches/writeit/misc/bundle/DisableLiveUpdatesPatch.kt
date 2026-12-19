/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.writeit.misc.bundle

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val JAVASCRIPT_DIRECTORY = "assets/public/_nuxt"
internal const val IDENTIFIER = "[A-Za-z_$][A-Za-z0-9_$]*"

private const val CAPACITOR_CONFIG = "assets/capacitor.config.json"

private val backgroundUpdateStrategy = Regex(
    """("autoUpdateStrategy"\s*:\s*)"background"""",
)

internal val disableLiveUpdatesPatch = patch {
    execute {
        val disableDeploy = DisableDeployFingerprint.match()
        val (_, deployDisabledConstant) = disableDeploy.instructionMatches
        val deployDisabledRegister = deployDisabledConstant.getInstruction<OneRegisterInstruction>().registerA
        disableDeploy.method.replaceInstruction(deployDisabledConstant.index, "const/4 v$deployDisabledRegister, 0x1")

        val capacitorConfig = resourceFile(CAPACITOR_CONFIG)
        capacitorConfig.writeText(disableLiveUpdates(capacitorConfig.readText(), capacitorConfig.name))
    }
}

internal fun disableLiveUpdates(config: String, fileName: String): String {
    val strategyMatch = backgroundUpdateStrategy.uniqueMatch(config, fileName, "live update strategy")
    val (strategyPrefix) = strategyMatch.destructured
    return config.replaceRange(strategyMatch.range, "$strategyPrefix\"none\"")
}

internal fun Regex.uniqueMatch(source: String, fileName: String, label: String): MatchResult {
    val matches = findAll(source).toList()
    return matches.singleOrNull() ?: throw PatchException(
        "$fileName: $label found ${if (matches.isEmpty()) "no match" else "${matches.size} matches"}",
    )
}
