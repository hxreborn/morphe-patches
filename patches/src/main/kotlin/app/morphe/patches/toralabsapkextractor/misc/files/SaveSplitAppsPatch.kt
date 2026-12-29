/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.toralabsApkExtractorSaveSplitAppsExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.replaceMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/toralabsapkextractor/files"
private const val APP_SAVER = "$EXTENSION_PACKAGE/AppSaver;"
private const val SOURCE_APK = "$EXTENSION_PACKAGE/SourceApk;"

internal const val CONTEXT = "Landroid/content/Context;"
internal const val URI = "Landroid/net/Uri;"
internal const val FILE = "Ljava/io/File;"
internal const val FILE_INPUT_STREAM = "Ljava/io/FileInputStream;"

private const val SAVE_PARAMETERS = "$CONTEXT${URI}Ljava/lang/String;$FILE_INPUT_STREAM"

@Suppress("unused")
val saveSplitAppsPatch = patch(
    name = "Save split apps",
    description = "Saves every part of an app that comes in several APK files as one .apks file. " +
        "Shows when an app could not be saved.",
) {
    dependsOn(toralabsApkExtractorSaveSplitAppsExtensionPatch)
    compatibleWith(AppCompatibilities.TORALABS_APK_EXTRACTOR)

    execute {
        listOf(OpenAppFingerprint, OpenSelectedAppsFingerprint).forEach { it.passSourceApk() }

        val (contextRead, _, savedUriWrite) = SaveAppFingerprint.instructionMatches
        val contextField = contextRead.fieldReference
        val savedUriField = savedUriWrite.fieldReference

        shareWithStoredType(contextField.toString())
        shareOnlySavedApp(savedUriField.toString())
        saveSelectedApps()

        SaveAppFingerprint.classDef.replaceMethod(
            SaveAppFingerprint.method,
            5,
            """
                iget-object v0, p0, $contextField
                invoke-static { v0, p1, p2, p3 }, $APP_SAVER->save($SAVE_PARAMETERS)$URI
                move-result-object v0
                iput-object v0, p0, $savedUriField
                return-void
            """,
        )
    }
}

private fun Fingerprint.passSourceApk() = match().run {
    val (newStream, openStream) = instructionMatches
    val (streamRegister, fileRegister) = openStream.instruction.argumentRegisters()

    method.replaceInstruction(newStream.index, "new-instance v$streamRegister, $SOURCE_APK")
    method.replaceInstruction(
        openStream.index,
        "invoke-direct { v$streamRegister, v$fileRegister }, $SOURCE_APK-><init>($FILE)V",
    )
}

private fun shareWithStoredType(contextField: String) =
    ShareSavedAppFingerprint.matchAll(2..2).forEach { match ->
        val (_, apkType, savedUriRead) = match.instructionMatches
        val typeRegister = (apkType.instruction as OneRegisterInstruction).registerA
        val ownerRegister = (savedUriRead.instruction as TwoRegisterInstruction).registerB

        match.method.addInstructions(
            apkType.index + 1,
            """
                iget-object t0, v$ownerRegister, $contextField
                iget-object v$typeRegister, v$ownerRegister, ${savedUriRead.fieldReference}
                invoke-static { t0, v$typeRegister }, $APP_SAVER->shareType($CONTEXT$URI)Ljava/lang/String;
                move-result-object v$typeRegister
            """,
        )
    }

private fun shareOnlySavedApp(savedUriField: String) = ShowSaveResultFingerprint.match().run {
    val shareRequested = instructionMatches.first()
    val (shareRegister, ownerRegister) = (shareRequested.instruction as TwoRegisterInstruction)
        .let { it.registerA to it.registerB }

    method.addInstructions(
        shareRequested.index + 1,
        """
            iget-object t0, v$ownerRegister, $savedUriField
            invoke-static { v$shareRegister, t0 }, $APP_SAVER->canShare(Z$URI)Z
            move-result v$shareRegister
        """,
    )
}

private fun saveSelectedApps() = SaveSelectedAppsFingerprint.match().run {
    val (appendCount, openFolder, createFile, readApk, closeFile) = instructionMatches
    val (contextRegister, folderRegister) = openFolder.instruction.argumentRegisters()
    val nameRegister = createFile.instruction.argumentRegister(2)
    val sourceRegister = readApk.instruction.argumentRegister(0)
    val (messageRegister, countRegister) = appendCount.instruction.argumentRegisters()

    method.removeInstructions(openFolder.index + 1, closeFile.index - openFolder.index)
    method.replaceInstruction(
        openFolder.index,
        "invoke-static { v$contextRegister, v$folderRegister, v$nameRegister, v$sourceRegister }, " +
            "$APP_SAVER->saveSelected($SAVE_PARAMETERS)V",
    )
    method.replaceInstruction(
        appendCount.index,
        "invoke-virtual { v$messageRegister, v$countRegister }, " +
            "Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;",
    )
    method.addInstructions(
        appendCount.index,
        """
            invoke-static { v$countRegister }, $APP_SAVER->finishSelected(I)Ljava/lang/String;
            move-result-object v$countRegister
        """,
    )
}
