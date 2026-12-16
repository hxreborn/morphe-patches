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
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.host.ForegroundActivity;
import app.hxreborn.extension.deepseek.settings.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class DetailsDialog {

    private static final String CLIP_LABEL = "Message details";

    private static final int CONTENT_INSET_DP = 24;

    private static final int LINE_GAP_DP = 12;

    private static final float LABEL_SP = 12f;

    private static final float VALUE_SP = 16f;

    private final Activity activity;

    private final SettingsStyle style;

    private final List<DetailLine> lines;

    private DetailsDialog(Activity activity, MessageFacts facts) {
        this.activity = activity;
        this.style = new SettingsStyle(activity);
        this.lines = facts.lines((name, english) -> MenuStrings.text(activity, name, english), Locale.getDefault(),
                TimeZone.getDefault());
    }

    static void show(MessageFacts facts) {
        Activity activity = ForegroundActivity.current();
        if (activity != null) {
            new DetailsDialog(activity, facts).show();
        }
    }

    private void show() {
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme())
            .setTitle(MenuStrings.text(this.activity, "hx_deepseek_message_details", "Details"))
            .setView(content())
            .setPositiveButton(MenuStrings.text(this.activity, "hx_deepseek_details_copy", "Copy"),
                    (shown, which) -> copy())
            .setNegativeButton(MenuStrings.text(this.activity, "hx_deepseek_details_close", "Close"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private ScrollView content() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPaddingRelative(this.style.dp(CONTENT_INSET_DP), this.style.dp(LINE_GAP_DP),
                this.style.dp(CONTENT_INSET_DP), 0);
        for (DetailLine line : this.lines) {
            column.addView(this.style.text(line.label, LABEL_SP, this.style.secondaryText, null));
            TextView value = this.style.text(line.value, VALUE_SP, this.style.primaryText, null);
            value.setTextIsSelectable(true);
            value.setPaddingRelative(0, 0, 0, this.style.dp(LINE_GAP_DP));
            column.addView(value);
        }
        ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(column,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void copy() {
        ClipboardCopy.copy(CLIP_LABEL, DetailLine.join(this.lines), "hx_deepseek_details_copied", "Copied details");
    }

}
