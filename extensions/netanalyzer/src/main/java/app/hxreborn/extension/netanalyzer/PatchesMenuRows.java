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
package app.hxreborn.extension.netanalyzer;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

@android.annotation.TargetApi(29)
final class PatchesMenuRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private final Context context;

    private final PatchesMenuStyle style;

    private boolean previousRow;

    PatchesMenuRows(Context context, PatchesMenuStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    @Override
    public TextView sectionHeader(String title) {
        TextView header = this.style.hostText(this.context, title, HostScreenActivity.TITLE_SMALL,
                this.style.palette.sectionText);
        header.setBackgroundColor(this.style.palette.header);
        header.setPaddingRelative(this.style.dp(16), this.style.dp(12) + header.getPaddingTop(), this.style.dp(16),
                this.style.dp(8) + header.getPaddingBottom());
        this.previousRow = false;
        return header;
    }

    @Override
    public void actionRow(LinearLayout column, int iconId, String title, String description, Runnable action) {
        if (this.previousRow) {
            android.graphics.drawable.GradientDrawable line = new android.graphics.drawable.GradientDrawable();
            line.setColor(this.style.palette.divider);
            View divider = new View(this.context);
            divider.setBackground(
                    new android.graphics.drawable.InsetDrawable(line, this.style.dp(16), 0, this.style.dp(16), 0));
            LinearLayout backdrop = new LinearLayout(this.context);
            backdrop.setBackgroundColor(this.style.palette.background);
            backdrop.addView(divider,
                    new LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, 1));
            column.addView(backdrop,
                    new LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, 1));
        }
        LinearLayout row = new LinearLayout(this.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(HostScreenActivity.withAlpha(this.style.palette.keyText, 0.12f)),
                new ColorDrawable(this.style.palette.background), null));
        TextView key = this.style.hostText(this.context, title, HostScreenActivity.BODY_MEDIUM,
                this.style.palette.keyText);
        key.setSingleLine(true);
        key.setPaddingRelative(this.style.dp(16), key.getPaddingTop() + this.style.dp(7), this.style.dp(16),
                key.getPaddingBottom() + this.style.dp(7));
        row.addView(key);
        TextView value = this.style.hostText(this.context, description, HostScreenActivity.BODY_MEDIUM,
                this.style.palette.valueText);
        value.setGravity(Gravity.END);
        value.setTextIsSelectable(false);
        row.addView(value, new LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(this.context);
        chevron.setImageDrawable(new VectorIcon(MaterialIcons.CHEVRON,
                HostScreenActivity.withAlpha(this.style.palette.onSurfaceVariant, 0.6f)));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(24), this.style.dp(24));
        iconParams.setMarginEnd(this.style.dp(8));
        row.addView(chevron, iconParams);
        row.setOnClickListener((view) -> action.run());
        column.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        this.previousRow = true;
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent,
            app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener listener, LinearLayout.LayoutParams params) {
        MaterialSwitch toggle = new MaterialSwitch(this.context, this.style.palette);
        toggle.setChecked(checked);
        toggle.setListener(listener);
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
    }

}
