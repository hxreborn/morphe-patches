/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ilovepdf.misc.gallery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess

internal const val FILE_SELECTION_FRAGMENT = "Lcom/android/ilovepdf/ui/fragment/FileSelectionContainerFragment;"
internal const val FILE_SELECTION_ACTIVITY = "Lcom/android/ilovepdf/ui/activity/FileSelectionActivity;"
internal const val FILE_MODEL = "Lcom/android/ilovepdf/presentation/models/FileModel;"
internal const val MATERIAL_TOOLBAR = "Lcom/google/android/material/appbar/MaterialToolbar;"

internal open class SetupTopBarFingerprint(screen: String) : Fingerprint(
    definingClass = screen,
    name = "setupTopBar",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = screen, name = "binding"),
        fieldAccess(name = "topAppBar", type = MATERIAL_TOOLBAR),
    ),
)

internal object SetupToolTopBarFingerprint : SetupTopBarFingerprint(FILE_SELECTION_FRAGMENT)

internal object SetupImageChooserTopBarFingerprint : SetupTopBarFingerprint(FILE_SELECTION_ACTIVITY)

internal object SelectFileFingerprint : Fingerprint(
    definingClass = "Lcom/android/ilovepdf/presentation/viewmodel/FileSelectionSharedViewModelImpl;",
    name = "onSelectDoc",
    returnType = "V",
    parameters = listOf(FILE_MODEL),
)

internal object ConvertPathToFileModelFingerprint : Fingerprint(
    definingClass = "Lcom/android/ilovepdf/utils/PathToFileModelConverter;",
    name = "convertPathToFileModel",
    returnType = FILE_MODEL,
    parameters = listOf("Ljava/lang/String;"),
)
