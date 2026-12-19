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
package hx.util;

import java.io.IOException;

import hx.testing.PrivateLogs;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class LogsTest {

    @Test
    public void warnsWithoutTheResponseWhenItIsNotJson() {
        // given
        JSONException failure = parseFailure();

        // when
        Logs.warn("play-info not read", failure);

        // then
        PrivateLogs.assertWarnedWithoutContents("play-info not read, response not parsed");
    }

    @Test
    public void warnsWithoutTheValueWhenANumberIsNotParsed() {
        // when
        Logs.warn("origin not probed", new NumberFormatException("For input string: \"private\""));

        // then
        PrivateLogs.assertLogOmits("private");
    }

    @Test
    public void attachesAnInputOutputFailure() {
        // given
        IOException failure = new IOException("HTTP 500");

        // when
        Logs.warn("play-info not read", failure);

        // then
        Assertions.assertThat(ShadowLog.getLogs())
            .anyMatch((entry) -> "play-info not read".equals(entry.msg) && entry.throwable == failure);
    }

    private static JSONException parseFailure() {
        try {
            new JSONObject(PrivateLogs.UNTERMINATED_JSON);
        } catch (JSONException ex) {
            return ex;
        }
        throw new AssertionError("the unterminated response parsed");
    }

}
