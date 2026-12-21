/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.settings.returnWhenEnabled
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PATCH_SETTINGS_CLASS = "Lapp/hxreborn/extension/aliexpress/PatchSettings;"
private const val DARK_THEME_CLASS = "Lapp/hxreborn/extension/aliexpress/theme/DarkTheme;"
private const val TEMPLATE_NODES_CLASS = "Lapp/hxreborn/extension/aliexpress/theme/TemplateNodes;"
private const val LIGHT_THEME_PARENT_PREFIX = "@android:style/Theme.Material.Light"
private const val LIGHT_MARKER = ".Light"

private val themeResourcesPatch = patch {
    execute {
        decode("res/layout*", "res/drawable*", "res/color*", "res/values*/styles.xml", "res/values*/colors.xml")
        DarkResources(resourceFile("res")).rewrite()
        document("res/values/styles.xml").use { base ->
            document("res/values-night/styles.xml").use { night ->
                val styles = base.getElementsByTagName("style")
                val lightStyles = (0 until styles.length).map { styles.item(it) }.filter {
                    it.attributes.getNamedItem("parent")?.nodeValue?.startsWith(LIGHT_THEME_PARENT_PREFIX) == true
                }
                lightStyles.forEach { style ->
                    val darkStyle = night.importNode(style, true)
                    val parent = darkStyle.attributes.getNamedItem("parent")
                    parent.nodeValue = parent.nodeValue.replace(LIGHT_MARKER, "")
                    night.documentElement.appendChild(darkStyle)
                }
            }
        }
    }
}

@Suppress("unused")
val darkThemePatch: Patch = patch(
    name = "Fix dark mode",
    description = "Fixes the screens and web pages the built-in Dark mode leaves white. Requires Android 10 or later.",
) {
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(spoofSignaturePatch, themeResourcesPatch)

    execute {
        markPatchApplied("darkTheme", darkThemePatch)
        ActivityConfigurationFingerprint.method.returnWhenEnabled("$DARK_THEME_CLASS->followsDarkMode()Z")
        DefaultNightModeFingerprint.method.returnWhenEnabled("$DARK_THEME_CLASS->followsDarkMode()Z")
        val darkModeEnabledMatch = DarkModeEnabledFingerprint.matchOrNull(DefaultNightModeFingerprint.match().classDef)
        if (darkModeEnabledMatch == null) {
            val serverFlag = DarkModeServerFlagFingerprint.method
            serverFlag.findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { index ->
                val register = serverFlag.getInstruction<OneRegisterInstruction>(index).registerA
                serverFlag.addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static { v$register }, $DARK_THEME_CLASS->enableDarkMode(Z)Z
                        move-result v$register
                    """.trimIndent(),
                )
            }
        } else {
            val (deviceSupportsDark, serverAllowsDark) = darkModeEnabledMatch.instructionMatches
            val darkModeEnabled = darkModeEnabledMatch.method
            darkModeEnabled.addInstructions(
                0,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->darkTheme()Z
                    move-result v0
                    if-eqz v0, :original
                    invoke-virtual { p0 }, ${darkModeEnabled.getInstruction<ReferenceInstruction>(deviceSupportsDark.index).reference}
                    move-result v0
                    if-eqz v0, :record
                    invoke-static { }, ${darkModeEnabled.getInstruction<ReferenceInstruction>(serverAllowsDark.index).reference}
                    move-result v0
                    :record
                    invoke-static { v0 }, $DARK_THEME_CLASS->recordHostDarkMode(Z)V
                    invoke-static { }, $DARK_THEME_CLASS->nativeSwitchOn()Z
                    move-result v0
                    return v0
                """.trimIndent(),
                ExternalLabel("original", darkModeEnabled.getInstruction(0)),
            )
        }
        val nativeSwitch = NativeDarkSwitchFingerprint.method
        nativeSwitch.addInstructions(
            0,
            """
                invoke-static { }, $PATCH_SETTINGS_CLASS->darkTheme()Z
                move-result v0
                if-eqz v0, :original
                invoke-static { }, $DARK_THEME_CLASS->nativeSwitchOn()Z
                move-result v0
                return v0
            """.trimIndent(),
            ExternalLabel("original", nativeSwitch.getInstruction(0)),
        )
        NavigationBarFillerFingerprint.match().let { match ->
            val (_, setBackground) = match.instructionMatches
            val fill = match.method.getInstruction<FiveRegisterInstruction>(setBackground.index)
            match.method.replaceInstruction(
                setBackground.index,
                "invoke-static { v${fill.registerC}, v${fill.registerD} }, $DARK_THEME_CLASS->fillNavigationBar(Landroid/view/View;I)V",
            )
        }
        TemplateColorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p2, p3 }, $DARK_THEME_CLASS->templateColor(Ljava/lang/Object;II)I
                move-result p3
            """.trimIndent(),
        )
        WebPageAttachFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $DARK_THEME_CLASS->coverWebPage(Landroid/view/View;)V",
        )
        WebPageMessageFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $DARK_THEME_CLASS->revealWebPage(Landroid/view/View;Landroid/os/Message;)V",
        )
        BackdropImageFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p2 }, $DARK_THEME_CLASS->dimBackdropImage(Ljava/lang/Object;Landroid/view/View;)V",
        )
        SearchBackdropImageFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p2 }, $DARK_THEME_CLASS->dimSearchBackdropImage(Ljava/lang/Object;Landroid/view/View;)V",
        )
        AccountBackdropFingerprint.match().let { match ->
            val (_, castBackdrop) = match.instructionMatches
            val backdrop = castBackdrop.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(
                castBackdrop.index + 1,
                "invoke-static { v$backdrop }, $DARK_THEME_CLASS->dimAccountBackdrop(Landroid/widget/ImageView;)V",
            )
        }
        ProfileActivityFingerprint.match().let { match ->
            val (setClickListener) = match.instructionMatches
            val backButton = setClickListener.getInstruction<FiveRegisterInstruction>().registerC
            match.method.addInstruction(
                setClickListener.index + 1,
                "invoke-static { v$backButton }, $DARK_THEME_CLASS->lightenProfileBackArrow(Landroid/view/View;)V",
            )
        }
        LightStatusBarAppearanceFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $DARK_THEME_CLASS->lightStatusBars(Z)Z
                move-result p1
            """.trimIndent(),
        )
        DarkStatusBarIconsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $DARK_THEME_CLASS->showsLightStatusBarIcons(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :original
                invoke-static { p0 }, ${descriptor(LightStatusBarIconsFingerprint.originalMethod)}
                return-void
            """.trimIndent(),
            ExternalLabel("original", DarkStatusBarIconsFingerprint.method.getInstruction(0)),
        )
        QuantityControlFingerprint.match().let { match ->
            val (returnVoid) = match.instructionMatches
            match.method.addInstruction(
                returnVoid.index,
                "invoke-static { p0 }, $DARK_THEME_CLASS->darkenQuantityControl(Landroid/widget/LinearLayout;)V",
            )
        }
        mutableClassDefBy(DARK_THEME_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("pageStatusId" to "page_status"),
        )
        replaceTemplateNodeStubs()
        mutableClassDefBy(PATCH_SETTINGS_CLASS).replaceStub(
            "initializeNightMode",
            1,
            """
                const/4 v0, -0x1
                invoke-static { v0 }, $SET_DEFAULT_NIGHT_MODE
                return-void
            """.trimIndent(),
        )
    }
}

private fun replaceTemplateNodeStubs() {
    val parent = TemplateParentFingerprint.originalMethod
    val children = TemplateChildrenFingerprint.originalMethod
    val backgroundColor = TemplateBackgroundColorFingerprint.originalMethod
    val runtimeContext = TemplateRuntimeContextFingerprint.originalMethod
    val androidContext = TemplateAndroidContextFingerprint.originalMethod
    val profileActivity = ProfileActivityFingerprint.match().classDef.type
    val homeImageNode = BackdropImageFingerprint.match().classDef.type
    with(mutableClassDefBy(TEMPLATE_NODES_CLASS)) {
        replaceStub(
            "isHomeImageNode",
            2,
            """
                instance-of v0, p0, $homeImageNode
                return v0
            """.trimIndent(),
        )
        replaceStub(
            "parentOf",
            1,
            """
                check-cast p0, ${parent.definingClass}
                invoke-virtual { p0 }, ${descriptor(parent)}
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )
        replaceStub(
            "childrenOf",
            1,
            """
                check-cast p0, ${children.definingClass}
                invoke-virtual { p0 }, ${descriptor(children)}
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )
        replaceStub(
            "backgroundColorOf",
            1,
            """
                check-cast p0, ${backgroundColor.definingClass}
                invoke-virtual { p0 }, ${descriptor(backgroundColor)}
                move-result p0
                return p0
            """.trimIndent(),
        )
        replaceStub(
            "onProfileScreen",
            1,
            """
                check-cast p0, ${runtimeContext.definingClass}
                invoke-virtual { p0 }, ${descriptor(runtimeContext)}
                move-result-object p0
                if-eqz p0, :none
                invoke-virtual { p0 }, ${descriptor(androidContext)}
                move-result-object p0
                instance-of p0, p0, $profileActivity
                return p0
                :none
                const/4 p0, 0x0
                return p0
            """.trimIndent(),
        )
    }
}
