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
import java.util.Collections;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.update.FakeClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class FallbackTranslatorTest {

    private static final List<String> TEXTS = Collections.singletonList("One");

    private final FakeClock clock = new FakeClock();

    private final List<String> asked = new ArrayList<>();

    private boolean googleBlocked;

    private boolean fallbackBlocked;

    private final FallbackTranslator translator = new FallbackTranslator(
            (texts, language) -> answer("google", this.googleBlocked),
            (texts, language) -> answer("fallback", this.fallbackBlocked), this.clock);

    private List<String> answer(String service, boolean blocked) throws IOException {
        this.asked.add(service);
        if (blocked) {
            throw new IOException("blocked");
        }
        return Collections.singletonList(service);
    }

    @Test
    public void fallbackIsNotAskedWhileGoogleAnswers() throws IOException {
        Assertions.assertThat(this.translator.translate(TEXTS, "ru")).containsExactly("google");
        Assertions.assertThat(this.asked).containsExactly("google");
    }

    @Test
    public void blockedGoogleIsNotTriedAgainForHalfAnHour() throws IOException {
        this.googleBlocked = true;
        Assertions.assertThat(this.translator.translate(TEXTS, "zh-CN")).containsExactly("fallback");
        this.translator.translate(TEXTS, "zh-CN");
        Assertions.assertThat(this.asked).containsExactly("google", "fallback", "fallback");
        this.asked.clear();
        this.googleBlocked = false;

        this.clock.advance(FallbackTranslator.FALLBACK_FIRST_MS);

        Assertions.assertThat(this.translator.translate(TEXTS, "zh-CN")).containsExactly("google");
    }

    @Test
    public void googleIsTriedAgainAtOnceWhenTheFallbackStopsAnswering() throws IOException {
        this.googleBlocked = true;
        this.translator.translate(TEXTS, "zh-CN");
        this.googleBlocked = false;
        this.fallbackBlocked = true;

        Assertions.assertThat(this.translator.translate(TEXTS, "zh-CN")).containsExactly("google");
    }

    @Test
    public void phoneWithoutInternetStillStartsWithGoogleOnceItIsBack() throws IOException {
        this.googleBlocked = true;
        this.fallbackBlocked = true;
        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru")).isInstanceOf(IOException.class);
        this.googleBlocked = false;
        this.fallbackBlocked = false;

        Assertions.assertThat(this.translator.translate(TEXTS, "ru")).containsExactly("google");
    }

    @Test
    public void onlyAutomaticSwitchesBetweenServices() {
        Assertions.assertThat(ChangelogTranslation.translator(TranslationService.AUTOMATIC))
            .isInstanceOf(FallbackTranslator.class);
        Assertions.assertThat(ChangelogTranslation.translator(TranslationService.GOOGLE))
            .isInstanceOf(GoogleTranslator.class);
        Assertions.assertThat(ChangelogTranslation.translator(TranslationService.YANDEX))
            .isInstanceOf(YandexTranslator.class);
    }

}
