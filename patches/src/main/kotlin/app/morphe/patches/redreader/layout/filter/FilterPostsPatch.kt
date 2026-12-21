/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.redreader.layout.filter

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.redreaderSettingsExtensionPatch
import app.morphe.patches.shared.misc.fillPatchNameIfPresent
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/redreader/filter/PostFilter;"
private const val SETTINGS_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/redreader/PatchSettings;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.redreader.settings.PatchesSettingsActivity"
internal const val SETTINGS_ACTIVITY_TYPE = "Lapp/hxreborn/extension/redreader/settings/PatchesSettingsActivity;"
private const val SETTINGS_THEME = "RR.Settings"
private const val PREFERENCES_ACTIVITY = ".settings.SettingsActivity"
private val ICON_RESOURCES = arrayOf(
    "hx_redreader_ic_forum.xml",
    "hx_redreader_ic_label.xml",
    "hx_redreader_ic_link.xml",
    "hx_redreader_ic_person.xml",
    "hx_redreader_ic_reset.xml",
    "hx_redreader_ic_title.xml",
)
private val settingsHostActivity = ComponentHost(
    "activity",
    ".activities.ChangelogActivity",
    mapOf("configChanges" to "keyboardHidden|orientation|screenSize"),
)

private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

private val filterResourcesPatch = patch {
    dependsOn(redreaderSettingsExtensionPatch, hostedComponents.patch, sharedPatchesAboutExtensionPatch)
    execute {
        addAboutRow(AppCompatibilities.REDREADER, AppCompatibilities.REDREADER_ALPHA)
        hostedComponents.host(SETTINGS_ACTIVITY, settingsHostActivity)
        copyResources("redreader", ResourceGroup("drawable", *ICON_RESOURCES))
        hostedComponents.routeLaunchesFrom(PREFERENCES_ACTIVITY)
        mutableClassDefBy(SETTINGS_ACTIVITY_TYPE).replaceResourceIdStubs(
            ResourceType.STYLE,
            mapOf("settingsTheme" to SETTINGS_THEME),
        )
        val packageName = document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val activity = document.createElement("activity")
            activity.setAttribute("android:name", SETTINGS_ACTIVITY)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@style/$SETTINGS_THEME")
            application.appendChild(activity)
            document.documentElement.getAttribute("package")
        }
        document("res/xml/prefs_root.xml").use { document ->
            val screen = document.documentElement
            val preference = document.createElement("Preference")
            preference.setAttribute("android:key", "hx_redreader_patches")
            preference.setAttribute("android:title", "hxreborn patches")
            val intent = document.createElement("intent")
            intent.setAttribute("android:targetPackage", packageName)
            intent.setAttribute("android:targetClass", SETTINGS_ACTIVITY)
            preference.appendChild(intent)
            screen.insertBefore(preference, screen.firstChild)
        }
    }
}

@Suppress("unused")
val filterPostsPatch: Patch = patch(
    name = "Filter posts",
    description = "Filters posts by title keyword, subreddit name, post flair, author or link domain, with regular expression support.",
) {
    dependsOn(redreaderSettingsExtensionPatch)
    compatibleWith(AppCompatibilities.REDREADER, AppCompatibilities.REDREADER_ALPHA)
    dependsOn(filterResourcesPatch)

    execute {
        fillPatchNameIfPresent(SETTINGS_ACTIVITY_TYPE, "filterPostsName", filterPostsPatch)
        mutableClassDefBy("Lapp/hxreborn/extension/redreader/settings/SettingsStyle;").apply {
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_action_back_dark"))
            replaceResourceIdStubs(ResourceType.ATTR, mapOf("accentAttribute" to "colorAccent"))
        }
        val listing = PostListingFingerprint
        val (_, postId, _, addResult) = listing.instructionMatches
        listing.method.apply {
            val postRegister = getInstruction<TwoRegisterInstruction>(postId.index).registerB
            val resultRegister = getInstruction<OneRegisterInstruction>(addResult.index).registerA
            addInstructions(addResult.index + 1, """
                invoke-static { v$postRegister, v$resultRegister }, $EXTENSION_CLASS_DESCRIPTOR->keepPost(Ljava/lang/Object;Z)Z
                move-result v$resultRegister
            """)
        }
        ApplicationCreateFingerprint.method.addInstruction(
            ApplicationCreateFingerprint.instructionMatches.single().index + 1,
            "invoke-static { p0 }, $SETTINGS_CLASS_DESCRIPTOR->initialize(Landroid/content/Context;)V",
        )

        val postClass = PostToStringFingerprint.classDef
        val encodedStringClass = EncodedStringToStringFingerprint.classDef
        val decodedField = encodedStringClass.fields.single { it.name == "decoded" && it.type == "Ljava/lang/String;" }
        val postFilterClass = mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR)
        mapOf(
            "title" to "title",
            "subreddit" to "subreddit",
            "flair" to "link_flair_text",
            "author" to "author",
            "domain" to "domain",
        ).forEach { (stubName, fieldName) ->
            val field = postClass.fields.single { it.name == fieldName && it.type == encodedStringClass.type }
            postFilterClass.replaceStub(stubName, 2, """
                check-cast p0, ${postClass.type}
                iget-object v0, p0, ${descriptor(field)}
                if-eqz v0, :missing
                iget-object v0, v0, ${descriptor(decodedField)}
                return-object v0
                :missing
                const/4 v0, 0x0
                return-object v0
            """)
        }
    }
}
