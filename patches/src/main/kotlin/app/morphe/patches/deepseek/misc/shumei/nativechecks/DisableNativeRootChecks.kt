/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.deepseek.misc.shumei.nativechecks")

internal fun disableNativeRootChecks() {
    val library = resourceFile(SMSDK_ARM64_LIBRARY, true)
    if (!library.exists()) throw PatchException("$SMSDK_ARM64_LIBRARY is missing")
    library.writeBytes(library.readBytes().withNativeRootChecksDisabled())

    listApkEntries("lib/")
        .filter { it.endsWith("/$SMSDK_LIBRARY_NAME") && it != SMSDK_ARM64_LIBRARY }
        .forEach { logger.info("Skipped ${it.removePrefix("lib/").substringBefore('/')}/$SMSDK_LIBRARY_NAME: only arm64-v8a is patched") }
}
