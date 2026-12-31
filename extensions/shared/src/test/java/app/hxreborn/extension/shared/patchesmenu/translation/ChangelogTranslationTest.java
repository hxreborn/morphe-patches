/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.content.SharedPreferences;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.PatchNameLookup;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.RepositoryCache;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class ChangelogTranslationTest {

    private static final ChangeEntry SEARCH_BAR = new ChangeEntry(ChangeType.NEW, "Floating navigation bar",
            "Add a glass search bar", "abc1234");

    private static final ChangeEntry SCROLL_EDGES = new ChangeEntry(ChangeType.FIX, "Patches menu",
            "Fade the scroll edges", null);

    private static final ChangeEntry TOOL_CALLS = new ChangeEntry(ChangeType.NEW, null, "Add support for tool calls",
            null);

    private static final PatchNameLookup PATCH_NAMES = (name) -> {
        switch (name) {
            case "Patches menu":
                return "Меню патчей";
            case "Hide ads":
                return "Скрыть рекламу";
            default:
                return null;
        }
    };

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences(RepositoryCache.FILE_NAME, Context.MODE_PRIVATE);

    private final List<List<String>> requests = new ArrayList<>();

    private final Map<String, String> answers = new HashMap<>();

    private TextTranslator translator = this::prefixed;

    private static List<ChangelogRelease> releases(ChangeEntry... changes) {
        return Collections.singletonList(new ChangelogRelease("1.95.0", "2026-12-02", true, Arrays.asList(changes)));
    }

    private static ChangeEntry bump(String text) {
        return new ChangeEntry(ChangeType.BUMP, null, text, null);
    }

    private static ChangeEntry fix(String text) {
        return new ChangeEntry(ChangeType.FIX, null, text, null);
    }

    private static List<String> texts(List<ChangelogRelease> releases) {
        List<String> texts = new ArrayList<>();
        for (ChangelogRelease release : releases) {
            for (ChangeEntry change : release.changes) {
                texts.add(change.text);
            }
        }
        return texts;
    }

    private ChangelogTranslation translation(String language) {
        return new ChangelogTranslation(() -> language, PATCH_NAMES, new SavedTranslations(this.preferences),
                (texts, target) -> this.translator.translate(texts, target), Runnable::run, Runnable::run);
    }

    private List<String> prefixed(List<String> texts, String language) {
        this.requests.add(new ArrayList<>(texts));
        List<String> translated = new ArrayList<>();
        for (String text : texts) {
            String answer = this.answers.get(text);
            translated.add((answer != null) ? answer : language + " " + text);
        }
        return translated;
    }

    private static boolean fetch(ChangelogTranslation translation, List<ChangelogRelease> releases) {
        List<Boolean> results = new ArrayList<>();
        translation.fetchMissing(releases, results::add);
        Assertions.assertThat(results).hasSize(1);
        return results.get(0);
    }

    @Test
    public void entriesAreNotTranslatedBeforeAFetch() {
        ChangelogTranslation russian = translation("ru");

        Assertions.assertThat(russian.isOffered(releases(SEARCH_BAR))).isTrue();
        Assertions.assertThat(russian.translated(releases(SEARCH_BAR)).complete).isFalse();
        Assertions.assertThat(russian.translated(releases(SEARCH_BAR)).releases).isEqualTo(releases(SEARCH_BAR));
        Assertions.assertThat(this.requests).isEmpty();
    }

    @Test
    public void fetchedTextsAreSavedAndShownLaterWithoutARequest() {
        List<ChangelogRelease> releases = releases(SEARCH_BAR, SCROLL_EDGES);

        Assertions.assertThat(fetch(translation("ru"), releases)).isTrue();

        ChangelogTranslation reopened = translation("ru");
        List<ChangelogRelease> translated = reopened.translated(releases).releases;
        Assertions.assertThat(texts(translated))
            .containsExactly("ru Add a glass search bar", "ru Fade the scroll edges");
        Assertions.assertThat(translated.get(0).changes.get(0).sha).isEqualTo("abc1234");
        Assertions.assertThat(translated.get(0).installed).isTrue();
        Assertions.assertThat(fetch(reopened, releases)).isTrue();
        Assertions.assertThat(this.requests)
            .containsExactly(Arrays.asList("Add a glass search bar", "Fade the scroll edges"));
    }

    @Test
    public void onlyEntriesThatAreNotSavedAreRequested() {
        fetch(translation("ru"), releases(SEARCH_BAR));

        fetch(translation("ru"), releases(SEARCH_BAR, SCROLL_EDGES));

        Assertions.assertThat(this.requests)
            .containsExactly(Collections.singletonList("Add a glass search bar"),
                    Collections.singletonList("Fade the scroll edges"));
    }

    @Test
    public void savedTextsOfAnotherListAreKept() {
        fetch(translation("ru"), releases(SEARCH_BAR, SCROLL_EDGES));

        fetch(translation("ru"), releases(SCROLL_EDGES, TOOL_CALLS));

        Assertions.assertThat(translation("ru").translated(releases(SEARCH_BAR, SCROLL_EDGES, TOOL_CALLS)).complete)
            .isTrue();
    }

    @Test
    public void onlyTheRequestedTextsAreKeptAboveTheLimit() {
        ChangeEntry[] many = new ChangeEntry[ChangelogTranslation.MAX_SAVED_TEXTS];
        for (int index = 0; index < many.length; index++) {
            many[index] = fix("Entry " + index);
        }
        fetch(translation("ru"), releases(many));
        Assertions.assertThat(new SavedTranslations(this.preferences).read("ru")).hasSize(many.length);

        fetch(translation("ru"), releases(SCROLL_EDGES, TOOL_CALLS));

        Assertions.assertThat(new SavedTranslations(this.preferences).read("ru"))
            .containsOnlyKeys("Fade the scroll edges", "Add support for tool calls");
    }

    @Test
    public void anotherLanguageNeverShowsTheSavedTexts() {
        List<ChangelogRelease> releases = releases(SEARCH_BAR);
        fetch(translation("ru"), releases);

        Assertions.assertThat(translation("bg").translated(releases).complete).isFalse();
        Assertions.assertThat(translation("bg").translated(releases).releases).isEqualTo(releases);

        fetch(translation("bg"), releases);
        Assertions.assertThat(texts(translation("bg").translated(releases).releases))
            .containsExactly("bg Add a glass search bar");
        Assertions.assertThat(translation("ru").translated(releases).releases).isEqualTo(releases);
    }

    @Test
    public void versionLineIsTranslatedWithItsVersionsUnchanged() {
        List<ChangelogRelease> releases = releases(bump("Add support for 2.11.1"),
                bump("Add support for 5.20.39.0 and 5.20.57.0"), bump("Add experimental support for 2.3"),
                bump("Add support for v7.11.1-Build-1-gms-release"));
        this.answers.put("Add support for 2.11.1", "Добавить поддержку 2.11.1");
        this.answers.put("Add support for 5.20.39.0 and 5.20.57.0", "Добавить поддержку 5.20.39.0 и 5.20.57.0");
        this.answers.put("Add experimental support for 2.3", "Добавить экспериментальную поддержку 2.3");
        this.answers.put("Add support for v7.11.1-Build-1-gms-release",
                "Добавить поддержку v7.11.1-Build-1-gms-release");

        Assertions.assertThat(fetch(translation("ru"), releases)).isTrue();

        Assertions.assertThat(texts(translation("ru").translated(releases).releases))
            .containsExactly("Добавить поддержку 2.11.1", "Добавить поддержку 5.20.39.0 и 5.20.57.0",
                    "Добавить экспериментальную поддержку 2.3", "Добавить поддержку v7.11.1-Build-1-gms-release");
    }

    @Test
    public void versionLineWhoseAnswerChangesAVersionStaysEnglish() {
        List<ChangelogRelease> releases = releases(bump("Add support for 2.11.1"),
                bump("Add support for 5.20.39.0 and 5.20.57.0"), SCROLL_EDGES);
        this.answers.put("Add support for 2.11.1", "إضافة دعم ٢.١١.١");
        this.answers.put("Add support for 5.20.39.0 and 5.20.57.0", "إضافة دعم 5.20.39.0 و5.20.57");

        fetch(translation("ar"), releases);

        Assertions.assertThat(texts(translation("ar").translated(releases).releases))
            .containsExactly("Add support for 2.11.1", "Add support for 5.20.39.0 and 5.20.57.0",
                    "ar Fade the scroll edges");
    }

    @Test
    public void savedTranslationOfTheOldVersionLineIsNotShownOnTheNewOne() {
        fetch(translation("ru"), releases(bump("DeepSeek 2.11.1")));

        List<ChangelogRelease> releases = releases(bump("Add support for 2.11.1"));

        Assertions.assertThat(translation("ru").translated(releases).complete).isFalse();
        Assertions.assertThat(translation("ru").translated(releases).releases).isEqualTo(releases);
        fetch(translation("ru"), releases);
        Assertions.assertThat(texts(translation("ru").translated(releases).releases))
            .containsExactly("ru Add support for 2.11.1");
    }

    @Test
    public void translationIsNotOfferedWhenNothingNeedsSending() {
        Assertions.assertThat(translation("ru").isOffered(Collections.<ChangelogRelease>emptyList())).isFalse();
    }

    @Test
    public void patchNameTheMenuKnowsIsKeptOutOfTheRequest() {
        List<ChangelogRelease> releases = releases(new ChangeEntry(ChangeType.NEW, null, "Add Hide ads patch", null),
                new ChangeEntry(ChangeType.NEW, null, "Add `Hide ads` patch", null),
                new ChangeEntry(ChangeType.NEW, null, "Add Mystery patch", null));

        fetch(translation("ru"), releases);

        Assertions.assertThat(this.requests).containsExactly(Arrays.asList("Add patch", "Add Mystery patch"));
        Assertions.assertThat(texts(translation("ru").translated(releases).releases))
            .containsExactly("ru Add patch: Скрыть рекламу", "ru Add patch: Скрыть рекламу", "ru Add Mystery patch");
    }

    @Test
    public void patchNameAboveATranslatedEntryIsTheMenuName() {
        List<ChangelogRelease> releases = releases(SEARCH_BAR, SCROLL_EDGES);
        fetch(translation("ru"), releases);

        List<ChangeEntry> translated = translation("ru").translated(releases).releases.get(0).changes;

        Assertions.assertThat(translated.get(0).scope).isEqualTo("Floating navigation bar");
        Assertions.assertThat(translated.get(1).scope).isEqualTo("Меню патчей");
        Assertions.assertThat(this.requests.toString()).doesNotContain("Patches menu");
    }

    @Test
    public void codeSpanIsSentWithoutMarksAndShownAsWritten() {
        List<ChangelogRelease> releases = releases(fix("Remove `7.10.4` to `7.11.10` app targets"));
        this.answers.put("Remove 7.10.4 to 7.11.10 app targets", "Удалить цели версий 7.10.4\u20137.11.10.");

        fetch(translation("ru"), releases);

        Assertions.assertThat(this.requests)
            .containsExactly(Collections.singletonList("Remove 7.10.4 to 7.11.10 app targets"));
        Assertions.assertThat(texts(translation("ru").translated(releases).releases))
            .containsExactly("Удалить цели версий `7.10.4`\u2013`7.11.10`");
    }

    @Test
    public void entryWithAChangedNumberStaysEnglishAndIsNotAskedAgain() {
        List<ChangelogRelease> releases = releases(fix("Raise the limit to 126.48 MB"), SCROLL_EDGES);
        this.answers.put("Raise the limit to 126.48 MB", "Поднимите лимит до 126,48 МБ");

        Assertions.assertThat(fetch(translation("ru"), releases)).isTrue();

        Assertions.assertThat(texts(translation("ru").translated(releases).releases))
            .containsExactly("Raise the limit to 126.48 MB", "ru Fade the scroll edges");
        fetch(translation("ru"), releases);
        Assertions.assertThat(this.requests).hasSize(1);
    }

    @Test
    public void answerThatChangesNoTextIsAFailureAndIsNotSaved() {
        List<ChangelogRelease> releases = releases(SEARCH_BAR, SCROLL_EDGES);
        this.answers.put("Add a glass search bar", "Add a glass search bar");
        this.answers.put("Fade the scroll edges", "Fade the scroll edges");

        Assertions.assertThat(fetch(translation("xx"), releases)).isFalse();

        Assertions.assertThat(translation("xx").translated(releases).complete).isFalse();
        Assertions.assertThat(this.preferences.contains(SavedTranslations.KEY)).isFalse();
    }

    @Test
    public void answerWhoseEveryTextIsRejectedIsAFailureAndIsAskedAgain() {
        List<ChangelogRelease> releases = releases(fix("Raise the limit to 126.48 MB"));
        this.answers.put("Raise the limit to 126.48 MB", "Поднимите лимит до 126,48 МБ");

        Assertions.assertThat(fetch(translation("ru"), releases)).isFalse();
        Assertions.assertThat(fetch(translation("ru"), releases)).isFalse();

        Assertions.assertThat(this.requests).hasSize(2);
        Assertions.assertThat(this.preferences.contains(SavedTranslations.KEY)).isFalse();
    }

    @Test
    public void answerThatArrivesAfterTheSavedTextsWereClearedIsNotSaved() {
        List<ChangelogRelease> releases = releases(SEARCH_BAR);
        this.translator = (texts, language) -> {
            SavedTranslations.clear(this.preferences);
            return prefixed(texts, language);
        };

        Assertions.assertThat(fetch(translation("ru"), releases)).isFalse();
        Assertions.assertThat(translation("ru").translated(releases).complete).isFalse();

        this.translator = this::prefixed;
        Assertions.assertThat(fetch(translation("ru"), releases)).isTrue();
    }

    @Test
    public void answerWithTheWrongCountNeverReachesAnEntry() {
        List<ChangelogRelease> releases = releases(SEARCH_BAR, SCROLL_EDGES);
        this.translator = (texts, language) -> Collections.singletonList("ru Fade the scroll edges");

        Assertions.assertThat(fetch(translation("ru"), releases)).isFalse();

        Assertions.assertThat(translation("ru").translated(releases).releases).isEqualTo(releases);
        Assertions.assertThat(this.preferences.contains(SavedTranslations.KEY)).isFalse();
    }

    @Test
    public void failedRequestKeepsTheSavedTextsAndLeavesTheNewEntryEnglish() {
        fetch(translation("ru"), releases(SEARCH_BAR));
        this.translator = (texts, language) -> {
            throw new IOException("offline");
        };

        Assertions.assertThat(fetch(translation("ru"), releases(SEARCH_BAR, SCROLL_EDGES))).isFalse();

        Assertions.assertThat(translation("ru").translated(releases(SEARCH_BAR, SCROLL_EDGES)).complete).isFalse();
        Assertions.assertThat(translation("ru").translated(releases(SEARCH_BAR, SCROLL_EDGES)).releases.get(0).changes)
            .containsExactly(
                    new ChangeEntry(ChangeType.NEW, "Floating navigation bar", "ru Add a glass search bar", "abc1234"),
                    SCROLL_EDGES);
    }

    @Test
    public void crashingTranslatorStillAnswersWithAFailure() {
        this.translator = (texts, language) -> {
            throw new IllegalStateException("broken");
        };

        Assertions.assertThat(fetch(translation("ru"), releases(SEARCH_BAR))).isFalse();
    }

    @Test
    public void unreadableSavedTextsAreFetchedAgain() {
        this.preferences.edit().putString(SavedTranslations.KEY, "{\"language\":\"ru\",\"texts\":[").commit();
        List<ChangelogRelease> releases = releases(SEARCH_BAR);

        Assertions.assertThat(translation("ru").translated(releases).complete).isFalse();
        Assertions.assertThat(fetch(translation("ru"), releases)).isTrue();
        Assertions.assertThat(texts(translation("ru").translated(releases).releases))
            .containsExactly("ru Add a glass search bar");
    }

    @Test
    public void longChangelogIsSentInSeveralRequestsAndKeepsItsOrder() {
        ChangeEntry[] changes = new ChangeEntry[120];
        for (int index = 0; index < changes.length; index++) {
            changes[index] = fix("Keep the scroll position of screen " + index + " after the list reloads again");
        }
        List<ChangelogRelease> releases = releases(changes);

        Assertions.assertThat(fetch(translation("ru"), releases)).isTrue();

        Assertions.assertThat(this.requests.size()).isGreaterThan(1);
        List<String> translated = texts(translation("ru").translated(releases).releases);
        for (int index = 0; index < changes.length; index++) {
            Assertions.assertThat(translated.get(index)).isEqualTo("ru " + changes[index].text);
        }
    }

}
