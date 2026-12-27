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
package hx.subtitles;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import hx.util.Reflect;

final class SubtitleTrack {

    private static final String POSITION_GETTER = "getCurrentPosition";

    private final SubtitleSyncConfig config;

    private final Object engine;

    private final Object player;

    private final List<?> cues;

    private SubtitleTrack(SubtitleSyncConfig config, Object engine, Object player, List<?> cues) {
        this.config = config;
        this.engine = engine;
        this.player = player;
        this.cues = cues;
    }

    static boolean isTurnedOff(Object subtitleView, SubtitleSyncConfig config) throws ReflectiveOperationException {
        Boolean turnedOff = Reflect.field(subtitleView, config.turnedOffField, Boolean.class);
        return turnedOff == null || turnedOff;
    }

    static SubtitleTrack of(Object subtitleView, SubtitleSyncConfig config) throws ReflectiveOperationException {
        Object engine = Reflect.field(subtitleView, config.engineField);
        if (engine == null) {
            return null;
        }
        Object player = Reflect.field(engine, config.playerField);
        Object selected = Reflect.field(engine, config.selectedField);
        Object cache = Reflect.callDeclared(engine, config.cacheGetter);
        if (player == null || selected == null || cache == null) {
            return null;
        }
        Map<?, ?> cached = Reflect.field(cache, config.cachedLinesField, Map.class);
        List<?> cues = (cached != null) ? Reflect.as(cached.get(selected), List.class) : null;
        if (cues == null || cues.isEmpty()) {
            return null;
        }
        SubtitleTrack track = new SubtitleTrack(config, engine, player, cues);
        return track.isReadable() ? track : null;
    }

    SubtitleLines lines() throws ReflectiveOperationException {
        List<SubtitleLine> lines = new ArrayList<>(this.cues.size());
        for (Object cue : this.cues) {
            SubtitleLine line = line(cue);
            if (line != null) {
                lines.add(line);
            }
        }
        return new SubtitleLines(lines);
    }

    long positionMs() throws ReflectiveOperationException {
        return present(Reflect.callDeclared(this.player, POSITION_GETTER, Number.class));
    }

    long delayMs() throws ReflectiveOperationException {
        return present(Reflect.field(this.engine, this.config.delayField, Number.class));
    }

    private boolean isReadable() throws ReflectiveOperationException {
        positionMs();
        delayMs();
        return line(this.cues.get(0)) != null;
    }

    private SubtitleLine line(Object cue) throws ReflectiveOperationException {
        Object start = (cue != null) ? Reflect.field(cue, this.config.lineStartField) : null;
        Number startMs = (start != null) ? Reflect.field(start, this.config.timeField, Number.class) : null;
        if (startMs == null) {
            return null;
        }
        String text = Reflect.field(cue, this.config.lineTextField, String.class);
        return new SubtitleLine(startMs.longValue(), (text != null) ? text : "");
    }

    private static long present(Number value) throws ReflectiveOperationException {
        if (value == null) {
            throw new ReflectiveOperationException("the player holds no value");
        }
        return value.longValue();
    }

}
