/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.clone

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.string
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.renameCloneConstStrings
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.clone.renameCloneStaticStrings
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.RandomAccessFile
import org.w3c.dom.Element

private const val SETTINGS_ROW_XML = "res/xml/settings_general.xml"

private const val STRINGS_XML = "res/values/strings.xml"
private const val ACCOUNT_TYPE_STRING = "ACCOUNT_TYPE"
private const val STRING_CLASS = "Ljava/lang/String;"
private const val CONCAT_METHOD = "concat"

private const val NATIVE_LIBRARY_PREFIX = "lib/"
private const val NATIVE_ENGINE_LIBRARY_SUFFIX = "/libVoipEngineNative.so"

private val APP_LABELS = setOf("Viber", "@string/app_name")

@Suppress("unused")
val cloneAppPatch: Patch = patch(
    name = "Clone app",
    description = "Installs Viber as a separate app with its own data. " +
        "The copy starts as a linked device when Link as secondary device is included. Also applies Spoof signature.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    availability(requireStandardInstall)

    val clone = cloneOptions(
        AppCompatibilities.VIBER,
        "Viber",
        cloneNameOf = { "com.viber.voi$it" },
        fitOriginalLength = true,
        labelSuffixOf = { it.takeLastWhile(Char::isDigit).ifEmpty { it } },
    )

    val renames = mutableMapOf<String, String>()

    dependsOn(
        patchesSettingsPatch,
        spoofSignaturePatch,
        patch {
            execute {
                renames.clear()
                document("AndroidManifest.xml").use { it.renameCloneManifest(clone, APP_LABELS, renames) }

                document(STRINGS_XML).use { document ->
                    document.getElementsByTagName("string").asSequence()
                        .filterIsInstance<Element>()
                        .single { it.getAttribute("name") == ACCOUNT_TYPE_STRING }
                        .textContent = clone.clonePackageName
                }
            }
        },
    )

    execute {
        markPatchApplied("cloneApp", cloneAppPatch)

        listApkEntries(NATIVE_LIBRARY_PREFIX)
            .filter { it.endsWith(NATIVE_ENGINE_LIBRARY_SUFFIX) }
            .ifEmpty { throw PatchException("No native engine library under $NATIVE_LIBRARY_PREFIX") }
            .forEach { entry ->
                val library = resourceFile(entry)
                val edit = locateNativePackageName(
                    entry,
                    library.readBytes(),
                    clone.originalPackageName,
                    clone.clonePackageName,
                )
                RandomAccessFile(library, "rw").use {
                    it.seek(edit.offset.toLong())
                    it.write(edit.bytes)
                }
            }
    }

    finalize {
        renameCloneConstStrings(renames)

        val renamed = replaceStrings(string(clone.originalPackageName)) { method, index, _ ->
            val next = method.implementation?.instructions?.elementAtOrNull(index + 1)
            val concatenated = (next as? ReferenceInstruction)?.reference
                .let { it is MethodReference && it.definingClass == STRING_CLASS && it.name == CONCAT_METHOD }
            clone.clonePackageName.takeUnless { concatenated }
        }
        if (renamed == 0) throw PatchException("No ${clone.originalPackageName} string found to rename")

        RingtoneProviderFingerprint.originalClassDef
            .renameCloneStaticStrings(renames) { RingtoneProviderFingerprint.classDef }

        EntityContentUriFingerprint.method.addInstructions(0, entityAuthoritySwapSmali(renames))

        document(SETTINGS_ROW_XML).use { document ->
            document.getElementsByTagName("intent").asSequence()
                .filterIsInstance<Element>()
                .filter { it.getAttribute("android:targetPackage") == clone.originalPackageName }
                .forEach { it.setAttribute("android:targetPackage", clone.clonePackageName) }
        }
    }
}

private fun entityAuthoritySwapSmali(renames: Map<String, String>): String = buildString {
    renames.entries.forEachIndexed { index, (original, clone) ->
        appendLine("const-string v0, \"$original\"")
        appendLine("invoke-virtual { p0, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v0")
        appendLine("if-eqz v0, :next$index")
        appendLine("const-string p0, \"$clone\"")
        appendLine(":next$index")
    }
    append("nop")
}
