/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.browser

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.groundNewsOpenArticlesInBrowserExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/groundnews/browser"
private const val SOURCE_OPENER_CLASS = "$EXTENSION_PACKAGE/SourceOpener;"
private const val OPENS_OUTSIDE_STORY = "hxOpensOutsideStory"

private const val CURRENT_BACK_STACK_ENTRY =
    "$NAV_CONTROLLER_CLASS->getCurrentBackStackEntry()Landroidx/navigation/NavBackStackEntry;"

private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val OBSERVER = "Landroidx/lifecycle/Observer;"
private const val LIVE_DATA = "Landroidx/lifecycle/LiveData;"
private const val CREATION_EXTRAS = "Landroidx/lifecycle/viewmodel/CreationExtras;"
private const val EMPTY_CREATION_EXTRAS = "Landroidx/lifecycle/viewmodel/CreationExtras\$Empty;"
private const val SORT_ORDER = "Lcom/ground/multiplatform/repository/type/SortOder;"
private const val SOURCE = "Lcom/ground/multiplatform/ui/domain/source/Source;"
private const val SOURCE_FINDER = "Lcom/ground/source/viewmodel/EventSourceModel;"
private const val OPEN_TRACKER = "Lcom/ground/source/viewmodel/SourceFragmentViewModel;"
private const val VIEW_MODEL_FACTORY = "Lcom/ground/source/viewmodel/SourceViewModelFactory;"
private const val SOURCE_COMPONENT = "Lcom/ground/source/dagger/SourceComponent;"
private const val SOURCE_COMPONENT_BUILDER = "Lcom/ground/source/dagger/DaggerSourceComponent\$Builder;"
private const val SOURCE_FRAGMENT = "Lcom/ground/source/fragment/WebSourceFragment;"
private const val CORE_COMPONENT = "Lvc/ucic/dagger/CoreComponent;"

private val coverageByPageMethod = mapOf(
    "openPremiumSourceActivity" to "all",
    "openFactualitySourceActivity" to "factuality",
    "openGlobeSourceActivity" to "global",
    "openRecommendedSourceActivity" to "recommendation",
    "openSpectrumSourceActivity" to "spectrum",
)

@Suppress("unused")
val openArticlesInBrowserPatch = patch(
    name = "Open articles in browser",
    description = "Opens news articles in the default browser instead of the built-in page.",
    default = false,
) {
    compatibleWith(AppCompatibilities.GROUND_NEWS)
    dependsOn(groundNewsOpenArticlesInBrowserExtensionPatch)

    execute {
        val openArticle = OpenArticleFingerprint.match()
        val navigateMatch = openArticle.instructionMatches.single()
        val navigateRegisters = navigateMatch.instruction.argumentRegisters().joinToString { "v$it" }
        val navigateSafe = descriptor(navigateMatch.instruction.getReference<MethodReference>()!!)
        openArticle.method.apply {
            removeInstruction(navigateMatch.index)
            addInstructions(
                navigateMatch.index,
                """
                    move-object/from16 t0, p3
                    invoke-static { $navigateRegisters, t0 }, $SOURCE_OPENER_CLASS->navigate(${OBJECT}ILandroid/os/Bundle;Landroid/app/Activity;)Z
                """,
            )
        }

        coverageByPageMethod.forEach { (method, coverage) -> replaceArticlePage(method, coverage) }

        OpenPrimarySourcePageFingerprint.method.openInBrowserFirst(
            """
                invoke-virtual { p2 }, $PRIMARY_SOURCE_REQUEST_CLASS->getUrl()$STRING
                move-result-object t0
                invoke-static { p1, t0 }, $SOURCE_OPENER_CLASS->openUrl($CONTEXT$STRING)Z
            """,
        )
        OpenStoryPrimarySourceFingerprint.method.openInBrowserFirst(
            """
                invoke-virtual { p0 }, Landroidx/fragment/app/Fragment;->requireContext()$CONTEXT
                move-result-object t0
                invoke-virtual { p1 }, $PRIMARY_SOURCE_REQUEST_CLASS->getUrl()$STRING
                move-result-object t1
                invoke-static { t0, t1 }, $SOURCE_OPENER_CLASS->openUrl($CONTEXT$STRING)Z
            """,
        )
        OpenFragmentCoverageArticleFingerprint.method.openInBrowserFirst(
            """
                invoke-virtual { p0 }, Landroidx/fragment/app/Fragment;->requireContext()$CONTEXT
                move-result-object t0
                invoke-static { t0, p2, p3 }, $SOURCE_OPENER_CLASS->openUnlistedArticle($CONTEXT$STRING$STRING)Z
            """,
        )
        OpenActivityCoverageArticleFingerprint.method.openInBrowserFirst(
            "invoke-static { p0, p2, p3 }, $SOURCE_OPENER_CLASS->openUnlistedArticle($CONTEXT$STRING$STRING)Z",
        )

        addOpensOutsideStory()
        mutableClassDefBy("$EXTENSION_PACKAGE/SourceLookup;").interfaces.add(OBSERVER)
        mutableClassDefBy("$EXTENSION_PACKAGE/HostSources;").apply {
            connectNavigation(navigateSafe)
            connectViewModels()
            connectSourceFinder()
            connectTracking()
        }
    }
}

private fun replaceArticlePage(methodName: String, coverage: String) {
    val match = OpenArticlePageFingerprint(methodName).match()
    val startPage = match.instructionMatches.last()
    val registers = startPage.instruction.argumentRegisters().joinToString { "v$it" }
    match.method.apply {
        removeInstruction(startPage.index)
        addInstructions(
            startPage.index,
            """
                const-string t0, "$coverage"
                invoke-static { $registers, t0 }, $SOURCE_OPENER_CLASS->openArticlePage(${CONTEXT}Landroid/content/Intent;$STRING)V
            """,
        )
    }
}

private fun MutableMethod.openInBrowserFirst(open: String) = addInstructionsWithLabels(
    0,
    """
        $open
        move-result t0
        if-eqz t0, :built_in_page
        return-void
    """,
    ExternalLabel("built_in_page", getInstruction(0)),
)

private fun addOpensOutsideStory() {
    val match = IsNotFromEventFingerprint.match()
    val currentScreenCheck = match.originalMethod.cloneMutable(name = OPENS_OUTSIDE_STORY)
    val previousEntry = match.instructionMatches.single()
    val navController = previousEntry.instruction.argumentRegisters().single()
    currentScreenCheck.replaceInstruction(
        previousEntry.index,
        "invoke-virtual { v$navController }, $CURRENT_BACK_STACK_ENTRY",
    )
    match.classDef.methods.add(currentScreenCheck)
}

private fun MutableClass.connectNavigation(navigateSafe: String) {
    replaceStub(
        "currentScreen",
        1,
        """
            check-cast p0, $NAV_CONTROLLER_CLASS
            invoke-virtual { p0 }, $CURRENT_BACK_STACK_ENTRY
            move-result-object p0
            return-object p0
        """,
    )
    replaceStub(
        "navigateInApp",
        3,
        """
            check-cast p0, $NAV_CONTROLLER_CLASS
            invoke-static { p0, p1, p2 }, $navigateSafe
            return-void
        """,
    )
    replaceStub(
        "opensOutsideStory",
        1,
        """
            check-cast p0, $FRAGMENT_ACTIVITY
            invoke-static { p0 }, $EVENT_OPEN_CLASS->$OPENS_OUTSIDE_STORY($FRAGMENT_ACTIVITY)Z
            move-result p0
            return p0
        """,
    )
}

private fun MutableClass.connectViewModels() {
    replaceStub(
        "createViewModelFactory",
        3,
        """
            invoke-static { }, Lcom/ground/source/dagger/DaggerSourceComponent;->builder()$SOURCE_COMPONENT_BUILDER
            move-result-object v0
            check-cast p0, Lvc/ucic/dagger/CoreInjector;
            invoke-interface { p0 }, Lvc/ucic/dagger/CoreInjector;->getCoreComponent()$CORE_COMPONENT
            move-result-object v1
            invoke-virtual { v0, v1 }, $SOURCE_COMPONENT_BUILDER->coreComponent($CORE_COMPONENT)$SOURCE_COMPONENT_BUILDER
            invoke-virtual { v0 }, $SOURCE_COMPONENT_BUILDER->build()$SOURCE_COMPONENT
            move-result-object v0
            new-instance v1, $SOURCE_FRAGMENT
            invoke-direct { v1 }, $SOURCE_FRAGMENT-><init>()V
            invoke-interface { v0, v1 }, $SOURCE_COMPONENT->inject($SOURCE_FRAGMENT)V
            invoke-virtual { v1 }, $SOURCE_FRAGMENT->getViewModelFactory()$VIEW_MODEL_FACTORY
            move-result-object v0
            return-object v0
        """,
    )
    mapOf("createSourceFinder" to SOURCE_FINDER, "createOpenTracker" to OPEN_TRACKER).forEach { (stub, viewModel) ->
        replaceStub(
            stub,
            3,
            """
                check-cast p0, $VIEW_MODEL_FACTORY
                const-class v0, $viewModel
                sget-object v1, $EMPTY_CREATION_EXTRAS->INSTANCE:$EMPTY_CREATION_EXTRAS
                invoke-virtual { p0, v0, v1 }, $VIEW_MODEL_FACTORY->create(Ljava/lang/Class;$CREATION_EXTRAS)Landroidx/lifecycle/ViewModel;
                move-result-object v0
                return-object v0
            """,
        )
    }
}

private fun MutableClass.connectSourceFinder() {
    mapOf(
        "observeSelectedSource" to "observeForever",
        "stopObservingSelectedSource" to "removeObserver",
    ).forEach { (stub, liveDataMethod) ->
        replaceStub(
            stub,
            2,
            """
                check-cast p0, $SOURCE_FINDER
                invoke-virtual { p0 }, $SOURCE_FINDER->getSelectedSourceLiveData()$LIVE_DATA
                move-result-object p0
                check-cast p1, $OBSERVER
                invoke-virtual { p0, p1 }, $LIVE_DATA->$liveDataMethod($OBSERVER)V
                return-void
            """,
        )
    }
    replaceStub(
        "findSource",
        6,
        """
            check-cast p0, $SOURCE_FINDER
            if-nez p3, :sorted
            sget-object p3, $SORT_ORDER->UNKNOWN:$SORT_ORDER
            :sorted
            check-cast p3, $SORT_ORDER
            invoke-virtual/range { p0 .. p5 }, $SOURCE_FINDER->fetchEventForSource($STRING$STRING${SORT_ORDER}Ljava/util/List;$STRING)V
            return-void
        """,
    )
    replaceStub(
        "articleUrl",
        1,
        """
            check-cast p0, $SOURCE
            invoke-virtual { p0 }, $SOURCE->getUrl()$STRING
            move-result-object p0
            return-object p0
        """,
    )
}

private fun MutableClass.connectTracking() {
    replaceStub(
        "trackArticleOpened",
        2,
        """
            check-cast p0, $OPEN_TRACKER
            check-cast p1, $SOURCE
            invoke-virtual { p0, p1 }, $OPEN_TRACKER->setSource($SOURCE)V
            return-void
        """,
    )
    replaceStub(
        "trackStoryOpened",
        2,
        """
            check-cast p0, $SOURCE_FINDER
            invoke-virtual { p0, p1 }, $SOURCE_FINDER->trackSourceOpened($STRING)V
            return-void
        """,
    )
}
