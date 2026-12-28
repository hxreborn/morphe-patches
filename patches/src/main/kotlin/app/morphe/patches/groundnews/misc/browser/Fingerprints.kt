/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.browser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val EVENT_OPEN_CLASS = "Lcom/ground/eventlist/open/EventOpenKt;"
internal const val NAV_CONTROLLER_CLASS = "Landroidx/navigation/NavController;"
internal const val PRIMARY_SOURCE_REQUEST_CLASS = "Lcom/ground/multiplatform/ui/viewmodel/PrimarySourceRequest;"
private const val APP_NAVIGATION_CLASS = "Lvc/ucic/UCICAppNavigation;"
private const val STORY_FRAGMENT_CLASS = "Lcom/ground/event/FragmentStoryV1;"
internal const val FRAGMENT_ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"
private const val STRING = "Ljava/lang/String;"

internal object OpenArticleFingerprint : Fingerprint(
    definingClass = "Lcom/ground/eventlist/open/SourceOpenKt;",
    name = "openArticle",
    isStatic = true,
    returnType = "V",
    parameters = listOf("I", "I", "I", FRAGMENT_ACTIVITY, "L", "L", STRING, "L", "Ljava/util/List;"),
    filters = listOf(
        methodCall(
            name = "navigateSafe",
            parameters = listOf(NAV_CONTROLLER_CLASS, "I", "Landroid/os/Bundle;"),
            returnType = "Z",
        ),
    ),
)

internal class OpenArticlePageFingerprint(name: String) : Fingerprint(
    definingClass = APP_NAVIGATION_CLASS,
    name = name,
    returnType = "V",
    filters = listOf(
        methodCall(name = "newIntent", returnType = "Landroid/content/Intent;"),
        methodCall(smali = "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V"),
    ),
)

internal object OpenPrimarySourcePageFingerprint : Fingerprint(
    definingClass = APP_NAVIGATION_CLASS,
    name = "openPrimarySourceActivity",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", PRIMARY_SOURCE_REQUEST_CLASS, STRING),
)

internal object OpenStoryPrimarySourceFingerprint : Fingerprint(
    definingClass = STORY_FRAGMENT_CLASS,
    name = "openPrimarySource",
    isStatic = false,
    returnType = "V",
    parameters = listOf(PRIMARY_SOURCE_REQUEST_CLASS),
)

internal object OpenFragmentCoverageArticleFingerprint : Fingerprint(
    definingClass = STORY_FRAGMENT_CLASS,
    name = "openCoverageArticle",
    isStatic = false,
    returnType = "V",
    parameters = listOf(STRING, STRING, STRING),
)

internal object OpenActivityCoverageArticleFingerprint : Fingerprint(
    definingClass = "Lcom/ground/event/ActivityStoryV1;",
    isStatic = false,
    returnType = "V",
    parameters = listOf(STRING, STRING, STRING),
    filters = listOf(methodCall(definingClass = "Lkotlin/text/StringsKt;", name = "isBlank")),
)

internal object IsNotFromEventFingerprint : Fingerprint(
    definingClass = EVENT_OPEN_CLASS,
    name = "isNotFromEvent",
    returnType = "Z",
    parameters = listOf(FRAGMENT_ACTIVITY),
    filters = listOf(methodCall(definingClass = NAV_CONTROLLER_CLASS, name = "getPreviousBackStackEntry")),
)
