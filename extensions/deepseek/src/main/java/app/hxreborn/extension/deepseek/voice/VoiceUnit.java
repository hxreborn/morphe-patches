/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.voice;

enum VoiceUnit {

    MILLISECOND(new MenuText("hx_deepseek_voice_milliseconds", "%1$d ms"), 1),
    SECOND(new MenuText("hx_deepseek_voice_seconds", "%1$d s"), 1000),
    KILOBIT(new MenuText("hx_deepseek_voice_kilobits", "%1$d kbps"), 1000);

    final MenuText text;

    private final int divisor;

    VoiceUnit(MenuText text, int divisor) {
        this.text = text;
        this.divisor = divisor;
    }

    int amount(int value) {
        return value / this.divisor;
    }

    static VoiceUnit forDuration(int milliseconds) {
        return (milliseconds >= SECOND.divisor && milliseconds % SECOND.divisor == 0) ? SECOND : MILLISECOND;
    }

}
