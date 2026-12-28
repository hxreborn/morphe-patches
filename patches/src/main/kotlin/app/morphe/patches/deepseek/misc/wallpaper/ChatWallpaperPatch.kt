/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.wallpaper

import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.MainActivityCreateFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekWallpaperExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CHAT_WALLPAPER_CLASS = "Lapp/hxreborn/extension/deepseek/wallpaper/ChatWallpaper;"

private const val WALLPAPER_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/wallpaper/WallpaperRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val PAGE_BACKGROUND_HOOK = "$CHAT_WALLPAPER_CLASS->pageBackground(J)J"

private const val TRANSPARENT_BACKGROUND_HOOK = "$CHAT_WALLPAPER_CLASS->transparentBackground(J)J"

private const val DRAWER_DIM_HOOK = "$CHAT_WALLPAPER_CLASS->drawerDimAlpha(F)F"

private const val DRAW_RECT_ALPHA_OFFSET = 7

private fun InstructionMatch.pageColor(site: String): FieldReference {
    if (instruction.opcode != Opcode.IGET_WIDE) {
        throw PatchException("$site reads its page color with ${instruction.opcode}, expected iget-wide")
    }
    return instruction.getReference<FieldReference>()
        ?: throw PatchException("$site page color read carries no field reference")
}

private fun InstructionMatch.fiveRegisterCall(site: String) =
    instruction as? FiveRegisterInstruction
        ?: throw PatchException("$site background call is not a five register invoke")

private fun InstructionMatch.colorRegister() = (instruction as TwoRegisterInstruction).registerA

private fun MutableMethod.hookColor(read: InstructionMatch, hook: String) {
    val register = read.colorRegister()
    addInstructions(
        read.index + 1,
        """
            invoke-static { v$register, v${register + 1} }, $hook
            move-result-wide v$register
        """,
    )
}

private fun MutableMethod.hookColorParameter(site: String) {
    if (!AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("$site is not a static composable")
    }
    val colorIndex = parameterTypes.indexOfFirst { it == "J" }
    if (colorIndex < 0 || parameterTypes.count { it == "J" } != 1) {
        throw PatchException("$site does not take exactly one color parameter")
    }
    val register = parameterTypes.take(colorIndex).sumOf { if (it == "J" || it == "D") 2 else 1 }
    addInstructions(
        0,
        """
            invoke-static { p$register, p${register + 1} }, $TRANSPARENT_BACKGROUND_HOOK
            move-result-wide p$register
        """,
    )
}

@Suppress("unused")
val chatWallpaperPatch: Patch = patch(
    name = "Chat wallpaper",
    description = "Shows a picture of your choice behind the chat and sign-in pages. " +
        "A visibility slider blends it with the page color and a fit row places it on the full screen, " +
        "the top half or the bottom half. On tablets the sidebar sits on the picture too. " +
        "In-app Settings pages keep their solid color.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekWallpaperExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("chatWallpaper", chatWallpaperPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addChatWallpaperRows", WALLPAPER_ROWS_CLASS)
        mutableClassDefBy(PATCHES_SETTINGS_ACTIVITY_CLASS).replaceStub(
            "removeChatWallpaperPicture",
            1,
            """
                invoke-static { p0 }, $WALLPAPER_ROWS_CLASS->removeSavedPicture(Landroid/app/Activity;)V
                return-void
            """,
        )

        val chatPage = ChatPageBackgroundFingerprint.match()
        val (_, pageRead, pageCall) = chatPage.instructionMatches
        val pageField = pageRead.pageColor("ChatPage")
        val pageRegister = pageRead.colorRegister()
        if (pageCall.fiveRegisterCall("ChatPage").registerD != pageRegister) {
            throw PatchException("ChatPage background call does not take the page color in v$pageRegister")
        }

        val appEntry = AppEntryBackgroundFingerprint.match()
        val (_, groupedRead, _, appRead, appCall) = appEntry.instructionMatches
        if (groupedRead.pageColor("AppEntry grouped branch") == pageField) {
            throw PatchException("AppEntry grouped branch reads the same field as ChatPage")
        }
        if (appRead.pageColor("AppEntry") != pageField) {
            throw PatchException("AppEntry page branch does not read ${descriptor(pageField)}")
        }
        if (appCall.fiveRegisterCall("AppEntry").registerD != appRead.colorRegister()) {
            throw PatchException("AppEntry background call does not take the page color in v${appRead.colorRegister()}")
        }

        val scaffold = ChatScaffoldContainerFingerprint.match()
        val (_, _, scaffoldRead) = scaffold.instructionMatches
        if (scaffoldRead.pageColor("ChatScaffold") != pageField) {
            throw PatchException("ChatScaffold container does not read ${descriptor(pageField)}")
        }

        LandscapeDrawerBackgroundFingerprint.method.hookColorParameter("LandscapeNavigationDrawer")
        ChatDrawerContentFingerprint.method.hookColorParameter("ChatNavigationDrawerContent")
        BottomImeSpacerFingerprint.method.hookColorParameter("BottomImeInsetsSpacerWithDisclaimerLabel")
        BottomInsetsSpacerFingerprint.method.hookColorParameter("BottomInsetsSpacerWithoutIme")
        val topBar = ChatPageTopBarFingerprint.match()
        val (_, _, topBarRead) = topBar.instructionMatches
        if (topBarRead.pageColor("ChatPageTopBar") != pageField) {
            throw PatchException("ChatPageTopBar does not read ${descriptor(pageField)}")
        }
        topBar.method.hookColor(topBarRead, TRANSPARENT_BACKGROUND_HOOK)
        val input = ChatInputBackgroundFingerprint.match()
        val (_, inputCall) = input.instructionMatches
        val inputRegister = inputCall.fiveRegisterCall("ChatInput").registerC
        input.method.addInstructions(
            inputCall.index,
            """
                invoke-static { v$inputRegister, v${inputRegister + 1} }, $TRANSPARENT_BACKGROUND_HOOK
                move-result-wide v$inputRegister
            """,
        )
        val shadow = ContentShadowFingerprint.match().method
        shadow.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.CONST_WIDE_HIGH16 &&
                    (instruction as WideLiteralInstruction).wideLiteral == SHADOW_COLOR
            }
            .map { it.index }
            .asReversed()
            .forEach { index ->
                val register = shadow.getInstruction<OneRegisterInstruction>(index).registerA
                shadow.addInstructions(
                    index + 1,
                    """
                        invoke-static { v$register, v${register + 1} }, $TRANSPARENT_BACKGROUND_HOOK
                        move-result-wide v$register
                    """,
                )
            }
        val dim = DrawerContentDimFingerprint.match()
        val dimDraw = dim.instructionMatches.last()
        val dimCall = dimDraw.instruction as? RegisterRangeInstruction
            ?: throw PatchException("Drawer dim draw is not a range invoke")
        val dimAlpha = dimCall.startRegister + DRAW_RECT_ALPHA_OFFSET
        dim.method.addInstructions(
            dimDraw.index,
            """
                invoke-static { v$dimAlpha }, $DRAWER_DIM_HOOK
                move-result v$dimAlpha
            """,
        )
        appEntry.method.hookColor(appRead, PAGE_BACKGROUND_HOOK)
        chatPage.method.hookColor(pageRead, TRANSPARENT_BACKGROUND_HOOK)
        scaffold.method.hookColor(scaffoldRead, TRANSPARENT_BACKGROUND_HOOK)

        MainActivityCreateFingerprint.method.apply {
            addInstructionsAtControlFlowLabel(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
                "invoke-static { p0 }, $CHAT_WALLPAPER_CLASS->install(Landroid/app/Activity;)V",
            )
        }
    }
}
