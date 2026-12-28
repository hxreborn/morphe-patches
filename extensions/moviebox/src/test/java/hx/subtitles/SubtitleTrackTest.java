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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;

public final class SubtitleTrackTest {

    private static final String CONFIG = "panel_id=1\nfirst_delay_id=2\nsecond_delay_id=3\ndelay_input_id=4\n"
            + "first_subtitle_id=5\nsecond_subtitle_id=6\nengine_field=engine\nturned_off_field=turnedOff\n"
            + "player_field=player\nselected_field=selected\ndelay_field=delay\ncache_getter=cache\n"
            + "cached_lines_field=lines\nline_start_field=start\nline_text_field=text\ntime_field=ms\n";

    private static final String SELECTED = "en";

    private SubtitleSyncConfig config;

    private HostSubtitleView view;

    @Before
    public void playsASubtitleWithTwoLines() throws IOException {
        this.config = SubtitleSyncConfig.parse(new ByteArrayInputStream(CONFIG.getBytes(StandardCharsets.ISO_8859_1)));
        this.view = new HostSubtitleView();
        cache(new HostCue(10_000, "First"), new HostCue(20_000, "Second"));
    }

    @Test
    public void readsTheLinesPositionAndDelayOfTheSelectedSubtitle() throws ReflectiveOperationException {
        // when
        SubtitleTrack track = SubtitleTrack.of(this.view, this.config);

        // then
        Assertions.assertThat(track.lines().labels()).containsExactly("0:10  First", "0:20  Second");
        Assertions.assertThat(track.positionMs()).isEqualTo(18_816);
        Assertions.assertThat(track.delayMs()).isEqualTo(-250);
    }

    @Test
    public void aViewWithoutAnEngineHasNoTrack() throws ReflectiveOperationException {
        this.view.engine = null;

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void anEngineWithoutAPlayerHasNoTrack() throws ReflectiveOperationException {
        this.view.engine.player = null;

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void anEngineWithoutACacheHasNoTrack() throws ReflectiveOperationException {
        this.view.engine.cache = null;

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void aCacheWithoutLinesHasNoTrack() throws ReflectiveOperationException {
        this.view.engine.cache.lines = null;

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void anEngineWithoutASelectionHasNoTrack() throws ReflectiveOperationException {
        this.view.engine.selected = null;

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void aSelectionThatIsNotCachedHasNoTrack() throws ReflectiveOperationException {
        this.view.engine.selected = "es";

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void aMissingFirstCueHasNoTrack() throws ReflectiveOperationException {
        cache((Object) null);

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config)).isNull();
    }

    @Test
    public void leavesOutALaterCueWithoutAStart() throws ReflectiveOperationException {
        // given
        HostCue unfinished = new HostCue(15_000, "Unfinished");
        unfinished.start = null;
        cache(new HostCue(10_000, "First"), null, unfinished, new HostCue(20_000, "Second"));

        // when
        SubtitleLines lines = SubtitleTrack.of(this.view, this.config).lines();

        // then
        Assertions.assertThat(lines.labels()).containsExactly("0:10  First", "0:20  Second");
    }

    @Test
    public void aCueWithoutTextIsAnEmptyLine() throws ReflectiveOperationException {
        cache(new HostCue(10_000, null));

        Assertions.assertThat(SubtitleTrack.of(this.view, this.config).lines().labels()).containsExactly("0:10  ");
    }

    @Test
    public void reportsLinesOfAnotherTypeAsUnreadable() {
        this.view.engine.cache.lines = "lines";

        Assertions.assertThatThrownBy(() -> SubtitleTrack.of(this.view, this.config))
            .isInstanceOf(ReflectiveOperationException.class);
    }

    @Test
    public void reportsACueListOfAnotherTypeAsUnreadable() {
        this.view.engine.cache.lines = Collections.singletonMap(SELECTED, "cues");

        Assertions.assertThatThrownBy(() -> SubtitleTrack.of(this.view, this.config))
            .isInstanceOf(ReflectiveOperationException.class);
    }

    @Test
    public void reportsAStartTimeOfAnotherTypeAsUnreadable() {
        HostCue cue = new HostCue(10_000, "First");
        ((HostTime) cue.start).ms = "0:10";
        cache(cue);

        Assertions.assertThatThrownBy(() -> SubtitleTrack.of(this.view, this.config))
            .isInstanceOf(ReflectiveOperationException.class);
    }

    @Test
    public void reportsAMissingDelayAsUnreadable() {
        this.view.engine.delay = null;

        Assertions.assertThatThrownBy(() -> SubtitleTrack.of(this.view, this.config))
            .isInstanceOf(ReflectiveOperationException.class);
    }

    @Test
    public void reportsAViewWithoutTheEngineFieldAsUnreadable() {
        Assertions.assertThatThrownBy(() -> SubtitleTrack.of(new HostCue(0, ""), this.config))
            .isInstanceOf(ReflectiveOperationException.class);
    }

    @Test
    public void readsWhetherTheSubtitleIsTurnedOff() throws ReflectiveOperationException {
        Assertions.assertThat(SubtitleTrack.isTurnedOff(this.view, this.config)).isFalse();

        this.view.turnedOff = true;

        Assertions.assertThat(SubtitleTrack.isTurnedOff(this.view, this.config)).isTrue();
    }

    @Test
    public void aMissingStateCountsAsTurnedOff() throws ReflectiveOperationException {
        this.view.turnedOff = null;

        Assertions.assertThat(SubtitleTrack.isTurnedOff(this.view, this.config)).isTrue();
    }

    @Test
    public void reportsAStateOfAnotherTypeAsUnreadable() {
        this.view.turnedOff = 0;

        Assertions.assertThatThrownBy(() -> SubtitleTrack.isTurnedOff(this.view, this.config))
            .isInstanceOf(ReflectiveOperationException.class);
    }

    private void cache(Object... cues) {
        this.view.engine.cache.lines = Collections.singletonMap(SELECTED, Arrays.asList(cues));
    }

    @SuppressWarnings("unused")
    static final class HostSubtitleView {

        HostEngine engine = new HostEngine();

        Object turnedOff = false;

    }

    @SuppressWarnings("unused")
    static final class HostEngine {

        Object player = new HostPlayer();

        Object selected = SELECTED;

        Object delay = -250L;

        HostCache cache = new HostCache();

        private HostCache cache() {
            return this.cache;
        }

    }

    static final class HostCache {

        Object lines;

    }

    @SuppressWarnings("unused")
    static final class HostPlayer {

        private long getCurrentPosition() {
            return 18_816;
        }

    }

    @SuppressWarnings("unused")
    static final class HostCue {

        Object start;

        Object text;

        HostCue(long startMs, String text) {
            this.start = new HostTime(startMs);
            this.text = text;
        }

    }

    @SuppressWarnings("unused")
    static final class HostTime {

        Object ms;

        HostTime(long ms) {
            this.ms = (int) ms;
        }

    }

}
