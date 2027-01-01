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

import android.content.Context;
import com.transsion.subtitle.VideoSubtitleControl;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class SubtitlesOffTest {

    private static final String CONFIG = "panel_id=1\nmanager_holder_class=holder\nlistener_class=listener\n"
            + "shown_method=f\nswitch_method=turn\n";

    private final VideoSubtitleControl control = new VideoSubtitleControl();

    private Context context;

    private SubtitlesOff off;

    @Before
    public void playsAVideoWithSubtitles() throws IOException {
        this.context = RuntimeEnvironment.getApplication();
        this.off = new SubtitlesOff(this.context,
                SubtitlesOffConfig.parse(new ByteArrayInputStream(CONFIG.getBytes(StandardCharsets.ISO_8859_1))),
                Arrays.asList(new Object(), this.control.listener()));
        this.control.play("first");
    }

    @Test
    public void turnsOffTheSubtitlesOfANewVideo() {
        // given
        DefaultSubtitleLanguage.save(this.context, DefaultSubtitleLanguage.OFF);

        // when
        this.off.onSubtitleShown();

        // then
        Assertions.assertThat(this.control.isTurnedOn()).isFalse();
    }

    @Test
    public void keepsSubtitlesTurnedOnInThePanelUntilTheNextVideo() {
        // given
        DefaultSubtitleLanguage.save(this.context, DefaultSubtitleLanguage.OFF);
        this.off.onSubtitleShown();
        this.off.recordOpenedPanels();

        // when
        this.control.turnOn();
        this.off.onSubtitleShown();

        // then
        Assertions.assertThat(this.control.isTurnedOn()).isTrue();

        // when
        this.control.play("second");
        this.off.onSubtitleShown();

        // then
        Assertions.assertThat(this.control.isTurnedOn()).isFalse();
    }

    @Test
    public void keepsSubtitlesWithALanguageChosen() {
        // given
        DefaultSubtitleLanguage.save(this.context, "fa");

        // when
        this.off.onSubtitleShown();

        // then
        Assertions.assertThat(this.control.isTurnedOn()).isTrue();
    }

}
