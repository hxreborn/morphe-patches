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
package app.hxreborn.extension.deepseek.settings;

import java.util.List;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class ChoiceListAdapter extends BaseAdapter {

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int ROW_HORIZONTAL_PADDING_DP = 24;

    private static final int PREVIEW_END_MARGIN_DP = 16;

    private static final float LABEL_SP = 16f;

    private static final float CHECK_SP = 18f;

    private static final String CHECK = "✓";

    private final Activity activity;

    private final SettingsStyle style;

    private final List<ChoiceOption> options;

    private final int previewSizeDp;

    public ChoiceListAdapter(Activity activity, SettingsStyle style, List<ChoiceOption> options, int previewSizeDp) {
        this.activity = activity;
        this.style = style;
        this.options = options;
        this.previewSizeDp = previewSizeDp;
    }

    @Override
    public int getCount() {
        return this.options.size();
    }

    @Override
    public ChoiceOption getItem(int position) {
        return this.options.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ChoiceOption option = getItem(position);
        LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        row.setPadding(this.style.dp(ROW_HORIZONTAL_PADDING_DP), 0, this.style.dp(ROW_HORIZONTAL_PADDING_DP), 0);
        row.setSelected(option.selected);
        ImageView preview = ChoicePreview.create(this.activity, this.style, option.preview, this.previewSizeDp);
        if (preview != null) {
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(preview.getLayoutParams());
            previewParams.setMarginEnd(this.style.dp(PREVIEW_END_MARGIN_DP));
            row.addView(preview, previewParams);
        }
        TextView label = this.style.text(option.label, LABEL_SP, this.style.primaryText, null);
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (option.selected) {
            row.addView(this.style.text(CHECK, CHECK_SP, this.style.accentText, this.style.medium));
        }
        return row;
    }

}
