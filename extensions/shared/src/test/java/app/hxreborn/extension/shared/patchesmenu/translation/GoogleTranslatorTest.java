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
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.update.FakeClock;
import app.hxreborn.extension.shared.patchesmenu.update.FakeTransport;
import app.hxreborn.extension.shared.patchesmenu.update.TransportResponse;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class GoogleTranslatorTest {

    private static final String DICTIONARY = GoogleService.DICTIONARY.urlPrefix + "ru";

    private static final String GTX = GoogleService.GTX.urlPrefix + "ru";

    private static final List<String> TEXTS = Arrays.asList("One", "Two");

    private static final String DICTIONARY_ANSWER = "[\"Один\",\"Два\"]";

    private static final String GTX_ANSWER = "[[[\"Один\\n\",\"One\\n\",null,null,3],[\"Два\",\"Two\",null,null,3]],"
            + "null,\"en\"]";

    private static final int REFUSED = 403;

    private static final int TOO_MANY_REQUESTS = 429;

    private final FakeTransport transport = new FakeTransport();

    private final FakeClock clock = new FakeClock();

    private final GoogleTranslator translator = new GoogleTranslator(this.transport, this.clock);

    private static TransportResponse answer(String body) {
        return FakeTransport.typed(200, "application/json", null, body);
    }

    @Test
    public void firstServiceGetsOneQueryPerTextAndIsReadInOrder() throws IOException {
        this.transport.enqueue(DICTIONARY, answer("[\"Один \",\"Д\u200bва\"]"));

        List<String> translated = this.translator.translate(Arrays.asList("Keep 100% & more", "Add switch"), "ru");

        Assertions.assertThat(translated).containsExactly("Один", "Два");
        Assertions.assertThat(this.transport.requests)
            .containsExactly(DICTIONARY + " q=Keep+100%25+%26+more&q=Add+switch");
    }

    @Test
    public void secondServiceAnswersWhenTheFirstRefuses() throws IOException {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(REFUSED));
        this.transport.enqueue(GTX, answer(GTX_ANSWER));

        Assertions.assertThat(this.translator.translate(TEXTS, "ru")).containsExactly("Один", "Два");
        Assertions.assertThat(this.transport.requests)
            .containsExactly(DICTIONARY + " q=One&q=Two", GTX + " q=One%0ATwo");
    }

    @Test
    public void unreadableOrIncompleteAnswerMovesOnToTheSecondService() throws IOException {
        for (String body : new String[] { "<html>", "{}", "[\"Один\"]", "[\"Один\",\" \"]",
                "[[\"Один\",\"en\"],\"Два\"]", "[\"Один\",null]" }) {
            this.transport.enqueue(DICTIONARY, answer(body));
            this.transport.enqueue(GTX, answer(GTX_ANSWER));

            Assertions.assertThat(this.translator.translate(TEXTS, "ru")).as(body).containsExactly("Один", "Два");
        }
    }

    @Test
    public void mergedLinesOfTheSecondServiceAreAskedAgainInHalves() throws IOException {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(REFUSED));
        this.transport.enqueue(GTX, answer("[[[\"Один Два\",\"One Two\"]],null,\"en\"]"));
        this.transport.enqueue(GTX, answer("[[[\"Один\",\"One\"]],null,\"en\"]"));
        this.transport.enqueue(GTX, answer("[[[\"Два\",\"Two\"]],null,\"en\"]"));

        Assertions.assertThat(this.translator.translate(TEXTS, "ru")).containsExactly("Один", "Два");
        Assertions.assertThat(this.transport.requests)
            .containsExactly(DICTIONARY + " q=One&q=Two", GTX + " q=One%0ATwo", GTX + " q=One", GTX + " q=Two");
    }

    @Test
    public void answerOfTheSecondServiceWithAMissingSentenceIsRejected() {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(REFUSED));
        this.transport.enqueue(GTX, answer("[[[\"Исправить \",\"Fix \"],[null,\"crash\"]],null,\"en\"]"));

        Assertions.assertThatThrownBy(() -> this.translator.translate(Arrays.asList("Fix crash"), "ru"))
            .isInstanceOf(IOException.class);
    }

    @Test
    public void textTheSecondServiceKeepsSplittingIsRejected() {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(REFUSED));
        this.transport.enqueue(GTX, answer("[[[\"Один\\nОдин\",\"One\"]],null,\"en\"]"));

        Assertions.assertThatThrownBy(() -> this.translator.translate(Arrays.asList("One"), "ru"))
            .isInstanceOf(IOException.class);
    }

    @Test
    public void serviceThatAnswered429RestsBeforeItIsAskedAgain() throws IOException {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(TOO_MANY_REQUESTS));
        this.transport.enqueue(GTX, answer(GTX_ANSWER));
        this.translator.translate(TEXTS, "ru");
        this.clock.advance(GoogleTranslator.REST_AFTER_REFUSAL_MS - 1);
        this.transport.enqueue(GTX, answer(GTX_ANSWER));

        this.translator.translate(TEXTS, "ru");

        Assertions.assertThat(this.transport.requests).hasSize(3);
        this.clock.advance(1);
        this.transport.enqueue(DICTIONARY, answer(DICTIONARY_ANSWER));
        Assertions.assertThat(this.translator.translate(TEXTS, "ru")).containsExactly("Один", "Два");
        Assertions.assertThat(this.transport.requests).hasSize(4);
    }

    @Test
    public void noRequestIsSentWhileBothServicesRest() {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(TOO_MANY_REQUESTS));
        this.transport.enqueue(GTX, FakeTransport.status(TOO_MANY_REQUESTS));
        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru")).isInstanceOf(IOException.class);

        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru")).isInstanceOf(IOException.class);

        Assertions.assertThat(this.transport.requests).hasSize(2);
    }

    @Test
    public void refusalWithoutA429IsAskedAgainNextTime() throws IOException {
        this.transport.enqueue(DICTIONARY, FakeTransport.status(REFUSED));
        this.transport.enqueue(GTX, answer(GTX_ANSWER));
        this.translator.translate(TEXTS, "ru");
        this.transport.enqueue(DICTIONARY, answer(DICTIONARY_ANSWER));

        this.translator.translate(TEXTS, "ru");

        Assertions.assertThat(this.transport.requests).hasSize(3);
    }

    @Test
    public void unreachableFirstServiceTriesTheSecond() throws IOException {
        this.transport.enqueue(DICTIONARY, new IOException("blocked"));
        this.transport.enqueue(GTX, answer(GTX_ANSWER));

        Assertions.assertThat(this.translator.translate(TEXTS, "ru")).containsExactly("Один", "Два");
    }

    @Test
    public void silentFirstServiceIsNotFollowedByASecondWait() {
        this.transport.enqueue(DICTIONARY, new SocketTimeoutException("blocked"));

        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru"))
            .isInstanceOf(SocketTimeoutException.class);
        Assertions.assertThat(this.transport.requests).hasSize(1);
    }

    @Test
    public void unreachableServicesAreAFailure() {
        this.transport.enqueue(DICTIONARY, new IOException("offline"));
        this.transport.enqueue(GTX, new IOException("offline"));

        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru")).isInstanceOf(IOException.class);
    }

    @Test
    public void rejectedAnswerIsLoggedWithoutItsText() {
        this.transport.enqueue(DICTIONARY, answer("[\"private-marker\""));
        this.transport.enqueue(GTX, answer("private-marker"));

        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru")).isInstanceOf(IOException.class);

        List<ShadowLog.LogItem> logged = ShadowLog.getLogsForTag(SettingsRows.LOG_TAG);
        Assertions.assertThat(logged).hasSize(2);
        for (ShadowLog.LogItem item : logged) {
            Assertions.assertThat(item.msg).doesNotContain("private-marker");
            Assertions.assertThat(item.throwable).isNull();
        }
    }

    @Test
    public void languageIsNamedAsTheServiceKnowsIt() {
        String[][] expected = { { "ru-RU", "ru" }, { "nb-NO", "nb" }, { "pt-BR", "pt" }, { "pt-PT", "pt-PT" },
                { "zh-CN", "zh-CN" }, { "zh-TW", "zh-TW" }, { "zh-HK", "zh-TW" }, { "zh-Hant-SG", "zh-TW" },
                { "zh-Hans-HK", "zh-CN" } };
        for (String[] pair : expected) {
            List<Locale> reader = Collections.singletonList(Locale.forLanguageTag(pair[0]));

            Assertions.assertThat(TranslationLanguage.code(reader)).as(pair[0]).isEqualTo(pair[1]);
        }
    }

    @Test
    public void languageGoogleRefusesGivesWayToTheNextOne() {
        Assertions
            .assertThat(TranslationLanguage
                .code(Arrays.asList(Locale.forLanguageTag("rm-CH"), Locale.forLanguageTag("de-CH"))))
            .isEqualTo("de");
        Assertions.assertThat(TranslationLanguage.code(Arrays.asList(Locale.forLanguageTag("ast-ES"), Locale.US)))
            .isNull();
    }

    @Test
    public void punjabiOfPakistanIsWrittenInArabicScript() {
        for (String tag : new String[] { "pa-Arab-PK", "pa-PK" }) {
            Assertions.assertThat(TranslationLanguage.code(Arrays.asList(Locale.forLanguageTag(tag))))
                .isEqualTo("pa-Arab");
        }
        Assertions.assertThat(TranslationLanguage.code(Arrays.asList(Locale.forLanguageTag("pa-IN")))).isEqualTo("pa");
    }

    @Test
    public void firstLanguageThatIsNotEnglishIsTranslatedInto() {
        List<Locale> reader = Arrays.asList(Locale.ROOT, Locale.UK, Locale.forLanguageTag("es-ES"), Locale.GERMANY);

        Assertions.assertThat(TranslationLanguage.code(reader)).isEqualTo("es");
        Assertions.assertThat(TranslationLanguage.code(Arrays.asList(Locale.ROOT, Locale.UK, Locale.US))).isNull();
    }

}
