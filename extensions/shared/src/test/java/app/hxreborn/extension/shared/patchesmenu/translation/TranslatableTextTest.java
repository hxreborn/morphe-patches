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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class TranslatableTextTest {

    @Test
    public void requestHoldsTheSentenceWithoutCodeMarks() {
        Assertions.assertThat(TranslatableText.request("Remove `7.10.4` to `7.11.10` app targets"))
            .isEqualTo("Remove 7.10.4 to 7.11.10 app targets");
    }

    @Test
    public void codeSpansComeBackMarkedAsWritten() {
        Assertions
            .assertThat(TranslatableText.accept("Remove `7.10.4` to `7.11.10` app targets",
                    "Удалить цели версий 7.10.4–7.11.10"))
            .isEqualTo("Удалить цели версий `7.10.4`–`7.11.10`");
    }

    @Test
    public void repeatedCodeSpanIsMarkedOnce() {
        Assertions.assertThat(TranslatableText.accept("Move `a.b` after `a.b`", "Переместить a.b после a.b"))
            .isEqualTo("Переместить `a.b` после `a.b`");
    }

    @Test
    public void codeSpanInsideAnotherOneIsMarkedOnItsOwn() {
        for (String source : new String[] { "Replace `foo.bar` with `foo`", "Replace `foo` with `foo.bar`" }) {
            Assertions.assertThat(TranslatableText.accept(source, "Заменить foo.bar на foo"))
                .isEqualTo("Заменить `foo.bar` на `foo`");
        }
    }

    @Test
    public void codeSpanKeepsItsCaseBesideTheSameNameInAnotherCase() {
        Assertions.assertThat(TranslatableText.accept("Use `android` for Android", "Utiliser android pour ANDROID"))
            .isEqualTo("Utiliser `android` pour Android");
    }

    @Test
    public void fullStopTheSourceLacksIsDropped() {
        Assertions.assertThat(TranslatableText.accept("Add support for Android TV", "Добавить поддержку Android TV."))
            .isEqualTo("Добавить поддержку Android TV");
        Assertions.assertThat(TranslatableText.accept("Add a search bar", "添加搜索栏\u3002")).isEqualTo("添加搜索栏");
        Assertions.assertThat(TranslatableText.accept("Wait. Then retry.", "Подождите. Повторите."))
            .isEqualTo("Подождите. Повторите.");
    }

    @Test
    public void entryStaysEnglishWhenANumberOrVersionComesBackChanged() {
        String[][] changed = { { "Raise the limit to 126.48 MB", "Поднимите лимит до 126,48 МБ" },
                { "Offer `8.22.05` from Android 8", "Предложение 22.8.05 с Android 8" },
                { "Add support for v7.9.0-Build-1-gms-release", "Добавить поддержку v7.9.0-Сборка-1-gms-release" },
                { "Use MicroG 8 by default", "Используйте MicroG восемь по умолчанию" } };
        for (String[] pair : changed) {
            Assertions.assertThat(TranslatableText.accept(pair[0], pair[1])).as(pair[0]).isEqualTo(pair[0]);
        }
    }

    @Test
    public void realVersionLineIsTranslatedOnlyWhenEveryVersionComesBackUnchanged() {
        String joyn = "Add support for 6.10.1-AOS-JOYN_AT-2348723";
        String fddb = "Add support for v7.11.3-Build-1-gms-release";
        String viber = "Add support for 29.9.0.0 and 29.10.1-b.0";
        String[][] kept = { { joyn, "Добавить поддержку 6.10.1-AOS-JOYN_AT-2348723" },
                { fddb, "Добавить поддержку v7.11.3-Build-1-gms-release" },
                { viber, "Добавить поддержку 29.9.0.0 и 29.10.1-b.0" } };
        for (String[] pair : kept) {
            Assertions.assertThat(TranslatableText.accept(pair[0], pair[1])).isEqualTo(pair[1]);
        }
        String[][] changed = { { joyn, "Добавить поддержку 6.10.1-AOS-JOYN_AT" },
                { joyn, "Добавить поддержку 6.10.1-АОС-JOYN_AT-2348723" },
                { joyn, "Добавить поддержку 6,10,1-AOS-JOYN_AT-2348723" },
                { fddb, "Добавлена поддержка версии 7.11.3-Build-1-gms-release" },
                { viber, "Добавить поддержку 29.9.0.0" }, { viber, "Ajouter 29.9.0.0 et 29.10.1-b. 0" },
                { "Add support for 1.29.1", "Добавить поддержку 1,29,1" },
                { "Add support for 1.29.1", "\u0625\u0636\u0627\u0641\u0629 \u0661.\u0662\u0669.\u0661" },
                { "Add support for 1.29.1", "\u09E7.\u09E8\u09EF.\u09E7 \u09B8\u09AE\u09B0\u09CD\u09A5\u09A8" } };
        for (String[] pair : changed) {
            Assertions.assertThat(TranslatableText.accept(pair[0], pair[1])).as(pair[1]).isEqualTo(pair[0]);
        }
    }

    @Test
    public void numberInsideALongerNumberCountsAsChanged() {
        Assertions.assertThat(TranslatableText.accept("Keep 1 message", "Оставить 10 сообщений"))
            .isEqualTo("Keep 1 message");
        Assertions.assertThat(TranslatableText.accept("Support 2.11", "Поддержка 2.11.1")).isEqualTo("Support 2.11");
        Assertions.assertThat(TranslatableText.accept("Support 2.11", "支持2.11版本")).isEqualTo("支持2.11版本");
    }

    @Test
    public void entryStaysEnglishWhenACodeSpanComesBackChanged() {
        String source = "Rename `Hide ads` to `Remove ads`";

        Assertions.assertThat(TranslatableText.accept(source, "Переименовать Скрыть рекламу в Удалить рекламу"))
            .isEqualTo(source);
    }

    @Test
    public void wordAfterANumberMayBeTranslated() {
        Assertions
            .assertThat(TranslatableText.accept("Add a 64-bit build for Android 14",
                    "Добавить 64-битную сборку для Android 14"))
            .isEqualTo("Добавить 64-битную сборку для Android 14");
    }

    @Test
    public void nameKeepsItsSpellingWhenOnlyItsCaseChanged() {
        Assertions
            .assertThat(TranslatableText.restoreNameCasing("Show which MicroG version ChatGPT and Viber need",
                    "Покажите, какая версия microg нужна CHATGPT и ViBer"))
            .isEqualTo("Покажите, какая версия MicroG нужна ChatGPT и Viber");
    }

    @Test
    public void oneLetterWordKeepsTheCaseOfTheTranslation() {
        Assertions
            .assertThat(TranslatableText.restoreNameCasing("Hide the I agree button", "Ukryj przycisk i zgadzam się"))
            .isEqualTo("Ukryj przycisk i zgadzam się");
    }

    @Test
    public void textsAreGroupedInOrderWithinTheRequestSize() {
        List<String> texts = Arrays.asList("aaaa", "bbbb", "cccccccccccc", "dd");

        Assertions.assertThat(TranslatableText.chunks(texts, 9))
            .containsExactly(Arrays.asList("aaaa", "bbbb"), Collections.singletonList("cccccccccccc"),
                    Collections.singletonList("dd"));
        Assertions.assertThat(TranslatableText.chunks(Collections.<String>emptyList(), 9)).isEmpty();
    }

}
