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
package hx.quality;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class PortraitQualityButtonTest {

    private static final int LANDSCAPE_BUTTON_ID = 1;

    private static final int TIME_ID = 2;

    private TextView landscapeButton;

    private LinearLayout controls;

    private PortraitQualityButton button;

    @Before
    public void showPlayer() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.landscapeButton = new TextView(activity);
        this.landscapeButton.setId(LANDSCAPE_BUTTON_ID);
        TextView time = new TextView(activity);
        time.setId(TIME_ID);
        this.controls = new LinearLayout(activity);
        this.controls.addView(time);
        this.controls.addView(new View(activity));
        FrameLayout player = new FrameLayout(activity);
        player.addView(this.landscapeButton);
        player.addView(this.controls);
        activity.setContentView(player);
        this.button = new PortraitQualityButton(activity, LANDSCAPE_BUTTON_ID, TIME_ID);
    }

    @Test
    public void showsThePlayingQualityNextToTheTime() {
        // when
        this.button.place();
        this.landscapeButton.setText("480P");
        this.button.place();
        this.landscapeButton.setText("1080P");
        this.button.place();

        // then
        Assertions.assertThat(this.controls.getChildCount()).isEqualTo(3);
        Assertions.assertThat(added().getText().toString()).isEqualTo("1080P");
        Assertions.assertThat(added().getVisibility()).isEqualTo(View.VISIBLE);
    }

    @Test
    public void staysHiddenUntilTheQualityIsKnown() {
        // when
        this.button.place();

        // then
        Assertions.assertThat(added().getVisibility()).isEqualTo(View.GONE);
    }

    @Test
    public void opensTheQualityListOfTheFullscreenPlayer() {
        // given
        boolean[] opened = new boolean[1];
        this.landscapeButton.setOnClickListener((view) -> opened[0] = true);
        this.button.place();

        // when
        added().performClick();

        // then
        Assertions.assertThat(opened[0]).isTrue();
    }

    private TextView added() {
        return (TextView) this.controls.getChildAt(1);
    }

}
