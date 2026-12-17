/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.behavior

import app.morphe.patches.deepseek.shared.localTierRead
import com.android.tools.smali.dexlib2.AccessFlags

private const val STRING = "Ljava/lang/String;"

private const val OBJECT = "Ljava/lang/Object;"

private val STATIC_FLAGS = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)

private val INSTANCE_FLAGS = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)

private fun booleanGetter(key: String) = localTierRead(key, "Z", "Z", emptyList(), INSTANCE_FLAGS)

private fun remoteIngest(key: String) = localTierRead(key, "Z", "V", accessFlags = INSTANCE_FLAGS)

private fun lazyFlow(key: String) = localTierRead(key, "Z", OBJECT, emptyList(), INSTANCE_FLAGS)

private fun searchState(key: String, accessFlags: List<AccessFlags>) =
    localTierRead(key, STRING, accessFlags = accessFlags)

internal val SelectTextFingerprint = booleanGetter("select_text_without_markdown_syntax")

internal val SingleDollarMathFingerprint = booleanGetter("disable_single_dollar_latex")

internal val SelectionStyleIngestFingerprint = remoteIngest("inline_text_selection_enabled")

internal val SelectionStyleFlowFingerprint = lazyFlow("inline_text_selection_enabled")

internal val HtmlPreviewIngestFingerprint = remoteIngest("render_html_preview")

internal val HtmlPreviewFlowFingerprint = lazyFlow("render_html_preview")

internal val SearchAtLaunchFingerprint = searchState("search_state_on_launch", STATIC_FLAGS)

internal val SearchAtLoginFingerprint = searchState("search_state_on_login", STATIC_FLAGS)

internal val SearchInAutomaticChatFingerprint = searchState("search_state_on_automatically_created_chat", INSTANCE_FLAGS)

internal val SearchInManualChatFingerprint = searchState("search_state_on_manually_created_chat", INSTANCE_FLAGS)
