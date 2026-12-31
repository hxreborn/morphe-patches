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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

final class TestSectionedDialog extends PatchesSettingsDialogBase {

    final Dialog dialog;

    final List<TestSwitch> chatSwitches = new ArrayList<>();

    boolean singleRowSection;

    boolean lastChatRowUsable = true;

    View hiddenPanel;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final ScrollView scroll;

    TestSectionedDialog(Activity activity, int chatRows) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.dialog = dialog();
        this.style = new SettingsStyle(activity, false, 0, android.R.color.black, android.R.color.black,
                android.R.color.black, android.R.color.black) {
            @Override
            protected int backIconResource() {
                return 0;
            }

            @Override
            public Drawable hostIcon(int identifier, int tint) {
                return new ColorDrawable(tint);
            }
        };
        this.rows = new SettingsRows(activity, this.style) {
            @Override
            protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
                    LinearLayout.LayoutParams params) {
                row.addView(new View(activity), params);
                row.setOnClickListener((view) -> listener.onChanged(!checked));
            }
        };
        this.scroll = new ScrollView(activity);
        for (int index = 0; index < chatRows; index++) {
            this.chatSwitches.add(new TestSwitch("Chat option " + index, true));
        }
    }

    void show() {
        View screen = createLargeTitleScreen("Menu", this.scroll);
        refresh();
        this.dialog.setContentView(screen);
        this.dialog.show();
    }

    void refresh() {
        refreshContent(this.scroll);
    }

    @Override
    protected View createContent() {
        SectionCards<TestSection> cards = new SectionCards<>(this, TestSection.class);
        for (TestSwitch chatSwitch : this.chatSwitches) {
            cards.addSwitch(TestSection.CHATS, chatSwitch);
        }
        if (!this.lastChatRowUsable) {
            this.rows.requires(SettingsRows.lastRow(cards.card(TestSection.CHATS)), "Chat option 0", false);
        }
        if (this.singleRowSection) {
            cards.addSwitch(TestSection.EMPTY, new TestSwitch("Lone option", true));
        }
        cards.addSwitch(TestSection.PRIVACY, new TestSwitch("Hide typing", true));
        cards.addSwitch(TestSection.PRIVACY, new TestSwitch("Hide views", true));
        cards.addSwitch(TestSection.PRIVACY, new TestSwitch("Missing patch", false));
        this.hiddenPanel = new View(activity());
        this.hiddenPanel.setVisibility(View.GONE);
        cards.card(TestSection.PRIVACY).addView(this.hiddenPanel);
        return createSectionedContent(cards.sections(), () -> {
        });
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

}
