/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.navigationbar

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonPassFloatingNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.proton.FLOATING_BAR_CLASS
import app.morphe.patches.shared.misc.proton.FLOATING_BAR_TABS_CLASS
import app.morphe.patches.shared.misc.proton.attachFloatingBar
import app.morphe.patches.shared.misc.proton.hideFloatingBarUnderModalSheets
import app.morphe.patches.shared.misc.proton.installFloatingBar
import app.morphe.patches.shared.misc.proton.installFloatingBarPlaceholder
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.registerWidth
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val OBJECT = "Ljava/lang/Object;"

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(protonPassFloatingNavigationBarExtensionPatch, patchesSettingsPatch)

    var contentPadding: Match? = null

    execute {
        markPatchMetadata("floatingNavigationBar", floatingNavigationBarPatch)
        installFloatingBar("$PASS_NAVIGATION_BAR_CLASS->defaultTabs()$FLOATING_BAR_TABS_CLASS", enabledByDefault = false)
        AppContentPaddingFingerprint.clearMatch()
        contentPadding = AppContentPaddingFingerprint.match()
        matchHomeBottomBar().let { match ->
            bridgeBottomNavigation(match)
            installPassTabSource(match)
        }
        installPassIconRecorders()
        installPassTabIcons()
        attachFloatingBar(MainActivityOnCreateFingerprint.method)
        hideFloatingBarUnderModalSheets()
        removeNavigationTransitions()
        mutableClassDefBy(FLOATING_BAR_CLASS).replaceStub(
            "hiddenFraction",
            1,
            """
                invoke-static { }, $AUTO_HIDE->hiddenFraction()F
                move-result v0
                return v0
            """,
        )
    }
    finalize {
        installFloatingContentPadding(checkNotNull(contentPadding))
    }

}

private fun bridgeBottomNavigation(homeBottomBar: Match) {
    val (navigationCall) = homeBottomBar.instructionMatches
    val navigation = navigationCall.methodReference
    val call = navigationCall.getInstruction<RegisterRangeInstruction>()
    if (call.opcode != Opcode.INVOKE_STATIC_RANGE) {
        throw PatchException("Expected a static range call to the bottom navigation in ${descriptor(homeBottomBar.method)}")
    }
    val parameters = navigation.parameterTypes.map(CharSequence::toString)
    val sizes = parameters.map { it.registerWidth() }
    val composerRegister = sizes.take(parameters.dropLastWhile { it == "I" }.lastIndex).sum()
    installFloatingBarPlaceholder(parameters.first(), addNavigationInset = true)
    val bridge = mutableClassDefBy(PASS_NAVIGATION_BAR_CLASS).addStaticMethod(
        "bottomNavigation",
        parameters,
        "V",
        sizes.sum(),
        """
            invoke-static { p0, p$composerRegister }, $FLOATING_BAR_CLASS->placeholder($OBJECT$OBJECT)$OBJECT
            move-result-object p0
            check-cast p0, ${parameters.first()}
            invoke-static/range { p0 .. p${sizes.sum() - 1} }, ${descriptor(navigation)}
            return-void
        """,
    )
    homeBottomBar.method.replaceInstruction(
        navigationCall.index,
        "invoke-static/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }, $bridge",
    )
}
