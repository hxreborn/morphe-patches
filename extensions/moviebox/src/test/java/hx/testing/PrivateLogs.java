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
package hx.testing;

import org.assertj.core.api.Assertions;
import org.robolectric.shadows.ShadowLog;

public final class PrivateLogs {

    private static final String MARKER = "private-response-marker";

    public static final String UNTERMINATED_JSON = "{\"token\":\"" + MARKER + "\"";

    private PrivateLogs() {
    }

    public static void assertWarnedWithoutContents(String warning) {
        Assertions.assertThat(ShadowLog.getLogs())
            .anyMatch((entry) -> warning.equals(entry.msg) && entry.throwable == null);
        assertLogOmits(MARKER);
    }

    public static void assertLogOmits(String value) {
        Assertions.assertThat(ShadowLog.getLogs())
            .noneMatch((entry) -> entry.msg.contains(value) || throwableMentions(entry.throwable, value));
    }

    private static boolean throwableMentions(Throwable throwable, String value) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            if (String.valueOf(cause.getMessage()).contains(value)) {
                return true;
            }
        }
        return false;
    }

}
