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
package app.hxreborn.extension.shared.patchesmenu;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class MenuPagesTest {

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private final FrameLayout container = new FrameLayout(this.activity);

    private final View screen = new View(this.activity);

    private final MenuPages pages = new MenuPages();

    public MenuPagesTest() {
        this.container.addView(this.screen);
    }

    @Test
    public void openShowsThePageInPlaceOfTheScreen() {
        View page = new View(this.activity);

        this.pages.open(this.container, page);

        Assertions.assertThat(this.container.getChildCount()).isEqualTo(1);
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(page);
    }

    @Test
    public void closeReturnsToTheScreenOnceForOneLevel() {
        this.pages.open(this.container, new View(this.activity));

        boolean closed = this.pages.close();

        Assertions.assertThat(closed).isTrue();
        Assertions.assertThat(this.container.getChildCount()).isEqualTo(1);
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
        Assertions.assertThat(this.pages.close()).isFalse();
    }

    @Test
    public void closePopsTwoLevelsInReverseOrder() {
        View first = new View(this.activity);
        View second = new View(this.activity);
        this.pages.open(this.container, first);
        this.pages.open(this.container, second);

        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(second);
        Assertions.assertThat(this.pages.close()).isTrue();
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(first);
        Assertions.assertThat(this.pages.close()).isTrue();
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
        Assertions.assertThat(this.pages.close()).isFalse();
    }

    @Test
    public void closeWithNothingOpenReturnsFalseAndKeepsTheScreen() {
        boolean closed = this.pages.close();

        Assertions.assertThat(closed).isFalse();
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
    }

    @Test
    public void openWithoutAScreenThrows() {
        FrameLayout empty = new FrameLayout(this.activity);

        Assertions.assertThatThrownBy(() -> this.pages.open(empty, new View(this.activity)))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    public void pagesCanBeOpenedAgainAfterClosing() {
        this.pages.open(this.container, new View(this.activity));
        this.pages.close();
        View again = new View(this.activity);

        this.pages.open(this.container, again);

        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(again);
        this.pages.close();
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
    }

}
