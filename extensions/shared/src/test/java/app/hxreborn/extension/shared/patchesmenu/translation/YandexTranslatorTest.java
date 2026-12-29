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
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.update.FakeClock;
import app.hxreborn.extension.shared.patchesmenu.update.FakeTransport;
import app.hxreborn.extension.shared.patchesmenu.update.Transport;
import app.hxreborn.extension.shared.patchesmenu.update.TransportResponse;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class YandexTranslatorTest {

    private static final List<String> TEXTS = Arrays.asList("One", "Two & more");

    private final List<String> requests = new ArrayList<>();

    private TransportResponse response;

    private final YandexTranslator translator = new YandexTranslator(new Transport() {
        @Override
        public TransportResponse get(String url, String etag) {
            throw new AssertionError(url);
        }

        @Override
        public TransportResponse post(String url, String form) {
            YandexTranslatorTest.this.requests.add(url + " " + form);
            return YandexTranslatorTest.this.response;
        }
    }, new FakeClock());

    private void answer(String body) {
        this.response = FakeTransport.typed(200, "application/json; charset=utf-8", null, body);
    }

    @Test
    public void allTextsGoInOneRequestAndKeepTheirOrder() throws IOException {
        answer("{\"code\":200,\"text\":[\"一\",\" 二 \"]}");

        Assertions.assertThat(this.translator.translate(TEXTS, "zh-CN")).containsExactly("一", "二");
        Assertions.assertThat(this.requests).hasSize(1);
        Assertions.assertThat(this.requests.get(0))
            .startsWith(YandexTranslator.URL_PREFIX + "zh&ucid=")
            .endsWith(" text=One&text=Two+%26+more");
    }

    @Test
    public void incompleteOrUnreadableAnswersAreFailures() {
        for (String body : new String[] { "{\"code\":200,\"text\":[\"一\"]}", "{\"text\":[\"一\",\"\"]}",
                "{\"text\":[\"一\",null]}", "{\"code\":501}", "<html>" }) {
            answer(body);
            Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "ru")).isInstanceOf(IOException.class);
        }
    }

    @Test
    public void unsupportedLanguageIsAFailure() {
        this.response = FakeTransport.status(400);

        Assertions.assertThatThrownBy(() -> this.translator.translate(TEXTS, "as")).isInstanceOf(IOException.class);
    }

}
