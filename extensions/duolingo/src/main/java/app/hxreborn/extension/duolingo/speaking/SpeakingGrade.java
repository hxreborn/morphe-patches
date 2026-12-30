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
package app.hxreborn.extension.duolingo.speaking;

import java.util.Objects;

import app.hxreborn.extension.duolingo.PatchSettings;

@SuppressWarnings("unused")
public final class SpeakingGrade {

    private static final int LIMIT_REACHED = 0;

    private SpeakingGrade() {
    }

    public static int acceptLastTry(int scoreAgainstLimit, int attempt, int maxAttempts, Integer correctOption,
            Integer pickedOption) {
        boolean lastTryFailed = scoreAgainstLimit < LIMIT_REACHED && attempt >= maxAttempts;
        boolean accepted = lastTryFailed && Objects.equals(correctOption, pickedOption)
                && PatchSettings.isLastSpeakingTryAccepted();
        return accepted ? LIMIT_REACHED : scoreAgainstLimit;
    }

}
