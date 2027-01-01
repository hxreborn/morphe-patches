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
package hx.menu;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
public final class SettingsRowGraftTest {

    private static final int LIST_ID = 0x7f0a0001;

    private static final int TITLE_ID = 0x7f0a0002;

    private static final String PRIVACY_TITLE = "OK";

    private static final int MIDDLE_ROW_BACKGROUND = 1;

    private static final int LAST_ROW_BACKGROUND = 2;

    private static final String CONFIG = "settings_activity=host.SettingsActivity\nlist_id=" + LIST_ID + "\ntitle_id="
            + TITLE_ID + "\nprivacy_title_id=" + android.R.string.ok + "\npage_color_id=" + android.R.color.black
            + "\nmenu_class=" + FakeMenu.class.getName()
            + "\nitem_inserter=n\nheader_count_getter=a0\nitem_background_field=background\n";

    private Activity activity;

    private FakeRecycler recycler;

    private SettingsRowGraft graft;

    @Before
    public void openSettingsScreen() throws IOException {
        FakeMenu.shownOn = null;
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.recycler = new FakeRecycler(this.activity);
        this.recycler.setId(LIST_ID);
        this.recycler.addRow("Update");
        this.recycler.addRow(PRIVACY_TITLE);
        this.recycler.addRow("About us");
        this.activity.setContentView(this.recycler);
        SettingsMenuConfig config = SettingsMenuConfig
            .parse(new ByteArrayInputStream(CONFIG.getBytes(StandardCharsets.UTF_8)));
        this.graft = new SettingsRowGraft(this.activity, config);
    }

    @After
    public void clearMenu() {
        FakeMenu.shownOn = null;
    }

    @Test
    public void insertsTheRowDirectlyAbovePrivacySettings() {
        // when
        placeTwice();

        // then
        Assertions.assertThat(this.recycler.titles())
            .containsExactly("Update", SettingsEntry.ROW_TITLE, PRIVACY_TITLE, "About us");
    }

    @Test
    public void insertsTheRowOnlyOnce() {
        // when
        placeTwice();
        placeTwice();

        // then
        Assertions.assertThat(this.recycler.titles()).hasSize(4);
    }

    @Test
    public void insertsTheRowOnceWhenLayoutPassesRepeatBeforeTheInsertRuns() {
        // when
        this.graft.place();
        this.graft.place();
        this.graft.place();
        ShadowLooper.idleMainLooper();

        // then
        Assertions.assertThat(this.recycler.titles())
            .containsExactly("Update", SettingsEntry.ROW_TITLE, PRIVACY_TITLE, "About us");
    }

    @Test
    public void tappingTheRowOpensTheMenuAndLeavesNeighboursAlone() {
        // given
        placeTwice();

        // when
        this.recycler.rows.get(1).performClick();
        this.recycler.rows.get(2).performClick();

        // then
        Assertions.assertThat(FakeMenu.shownOn).isSameAs(this.activity);
        Assertions.assertThat(FakeMenu.shownColor).isEqualTo(Color.BLACK);
        Assertions.assertThat(this.recycler.clicks).containsExactly(PRIVACY_TITLE);
    }

    @Test
    public void givesTheRowTheBackgroundOfTheRowAbove() {
        // when
        placeTwice();

        // then
        Assertions.assertThat(((FakeItem) this.recycler.items.get(1)).background).isEqualTo(MIDDLE_ROW_BACKGROUND);
        Assertions.assertThat(((FakeItem) this.recycler.items.get(2)).background).isEqualTo(LAST_ROW_BACKGROUND);
    }

    @Test
    public void givesUpWhenTheListHasNoPrivacyRow() {
        // given
        this.recycler.removeRow(1);

        // when
        placeTwice();

        // then
        Assertions.assertThat(this.recycler.titles()).containsExactly("Update", "About us");
    }

    private void placeTwice() {
        this.graft.place();
        ShadowLooper.idleMainLooper();
        this.graft.place();
    }

    public static final class FakeMenu implements MenuLauncher {

        static Activity shownOn;

        static int shownColor;

        @Override
        public void show(Activity activity, int pageColor) {
            shownOn = activity;
            shownColor = pageColor;
        }

    }

    public static final class FakeItem {

        public final String title;

        public final int kind;

        public final int background;

        FakeItem(String title, int kind, int background) {
            this.title = title;
            this.kind = kind;
            this.background = background;
        }

    }

    public static final class FakeHolder {

        public final View itemView;

        FakeHolder(View itemView) {
            this.itemView = itemView;
        }

    }

    public static final class FakeAdapter {

        private final FakeRecycler recycler;

        FakeAdapter(FakeRecycler recycler) {
            this.recycler = recycler;
        }

        public List<Object> getData() {
            return this.recycler.items;
        }

        public void n(int index, Object item) {
            this.recycler.items.add(index, item);
            this.recycler.rows.add(index, this.recycler.row(((FakeItem) item).title));
        }

        public int a0() {
            return 0;
        }

    }

    public static final class FakeRecycler extends FrameLayout {

        final List<Object> items = new ArrayList<>();

        final List<View> rows = new ArrayList<>();

        final List<String> clicks = new ArrayList<>();

        FakeRecycler(Context context) {
            super(context);
        }

        void addRow(String title) {
            this.items.add(new FakeItem(title, 1,
                    PRIVACY_TITLE.equals(title) ? LAST_ROW_BACKGROUND : MIDDLE_ROW_BACKGROUND));
            this.rows.add(row(title));
        }

        void removeRow(int index) {
            this.items.remove(index);
            this.rows.remove(index);
        }

        View row(String title) {
            LinearLayout row = new LinearLayout(getContext());
            TextView text = new TextView(getContext());
            text.setId(TITLE_ID);
            text.setText(title);
            row.addView(text);
            row.setOnClickListener(
                    (view) -> this.clicks.add(((TextView) view.findViewById(TITLE_ID)).getText().toString()));
            return row;
        }

        List<String> titles() {
            List<String> titles = new ArrayList<>();
            for (View row : this.rows) {
                titles.add(((TextView) row.findViewById(TITLE_ID)).getText().toString());
            }
            return titles;
        }

        public Object getAdapter() {
            return new FakeAdapter(this);
        }

        public Object findViewHolderForAdapterPosition(int position) {
            return new FakeHolder(this.rows.get(position));
        }

    }

}
