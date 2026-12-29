/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

internal const val REACT_HOST_DELEGATE_CLASS = "Lexpo/modules/ExpoReactHostFactory\$ExpoReactHostDelegate;"
internal const val JS_BUNDLE_LOADER_CLASS = "Lcom/facebook/react/bridge/JSBundleLoader;"
internal const val TV_DARK_BACKGROUND = 0xFF070809L

internal object TvPaletteFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(literal(TV_DARK_BACKGROUND)),
)

internal object GetJsBundleLoaderFingerprint : Fingerprint(
    definingClass = REACT_HOST_DELEGATE_CLASS,
    name = "getJsBundleLoader",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = JS_BUNDLE_LOADER_CLASS,
    parameters = emptyList(),
)
