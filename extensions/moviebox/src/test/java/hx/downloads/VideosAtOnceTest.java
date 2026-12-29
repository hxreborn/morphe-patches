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
package hx.downloads;

import android.content.Context;
import android.content.SharedPreferences;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class VideosAtOnceTest {

    private SharedPreferences patches;

    private SharedPreferences host;

    private VideosAtOnce videos;

    @Before
    public void openStores() {
        this.patches = store("patches");
        this.host = store("host");
        this.host.edit().putInt(VideosAtOnce.HOST_KEY, 3).commit();
        this.videos = new VideosAtOnce(this.patches, this.host);
    }

    @Test
    public void followsTheAppNumberUntilOneIsChosen() {
        Assertions.assertThat(this.videos.current()).isEqualTo(3);
    }

    @Test
    public void downloadsOneByOneWhenTheAppHasNoNumber() {
        // given
        this.host.edit().clear().commit();

        // then
        Assertions.assertThat(this.videos.current()).isEqualTo(1);
        Assertions.assertThat(this.videos.choices()).containsExactly(1, 2, 3, 4, 5);
    }

    @Test
    public void handsAChosenNumberToTheAppAtOnce() {
        // when
        boolean saved = this.videos.save(5);

        // then
        Assertions.assertThat(saved).isTrue();
        Assertions.assertThat(this.host.getInt(VideosAtOnce.HOST_KEY, 0)).isEqualTo(5);
        Assertions.assertThat(this.videos.current()).isEqualTo(5);
        Assertions.assertThat(this.videos.appNumber()).isEqualTo(3);
    }

    @Test
    public void keepsAChosenNumberWhenTheAppStoresItsOwnAgain() {
        // given
        this.videos.save(5);
        this.host.edit().putInt(VideosAtOnce.HOST_KEY, 4).commit();

        // when
        this.videos.keepChoice();

        // then
        Assertions.assertThat(this.host.getInt(VideosAtOnce.HOST_KEY, 0)).isEqualTo(5);
        Assertions.assertThat(this.videos.appNumber()).isEqualTo(4);
    }

    @Test
    public void followsANewAppNumberWithoutAChoice() {
        // given
        this.videos.save(5);
        this.videos.save(3);
        this.host.edit().putInt(VideosAtOnce.HOST_KEY, 4).commit();

        // when
        this.videos.keepChoice();

        // then
        Assertions.assertThat(this.videos.current()).isEqualTo(4);
        Assertions.assertThat(this.patches.getAll()).isEmpty();
    }

    @Test
    public void givesTheAppItsOwnNumberBack() {
        // given
        this.videos.save(5);

        // when
        this.videos.save(this.videos.appNumber());

        // then
        Assertions.assertThat(this.host.getInt(VideosAtOnce.HOST_KEY, 0)).isEqualTo(3);
        Assertions.assertThat(this.patches.getAll()).isEmpty();
    }

    private static SharedPreferences store(String name) {
        return RuntimeEnvironment.getApplication().getSharedPreferences(name, Context.MODE_PRIVATE);
    }

}
