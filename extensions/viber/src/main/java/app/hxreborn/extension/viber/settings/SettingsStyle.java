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
package app.hxreborn.extension.viber.settings;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int DIVIDER_ALPHA = 0x1F;

    private final Context context;

    SettingsStyle(Context context) {
        super(context, isDarknightTheme(), color(context, mainBackgroundAttribute()),
                color(context, secondaryBackgroundAttribute()), divider(context),
                color(context, textPrimaryAttribute()), color(context, textSecondaryAttribute()),
                color(context, android.R.attr.colorAccent), divider(context),
                Typeface.create(new TextView(context).getTypeface(), Typeface.BOLD));
        this.context = context;
    }

    private static int divider(Context context) {
        int primary = color(context, textPrimaryAttribute());
        return Color.argb(DIVIDER_ALPHA, Color.red(primary), Color.green(primary), Color.blue(primary));
    }

    static int lightTheme() {
        return 0;
    }

    static int darknightTheme() {
        return 0;
    }

    static int lightDialogTheme() {
        return 0;
    }

    static int darknightDialogTheme() {
        return 0;
    }

    static int dialogTitleAppearance() {
        return 0;
    }

    static int dialogBodyAppearance() {
        return 0;
    }

    static int dialogItemColorAttribute() {
        return 0;
    }

    static int mainBackgroundAttribute() {
        return 0;
    }

    static int secondaryBackgroundAttribute() {
        return 0;
    }

    static int textPrimaryAttribute() {
        return 0;
    }

    static int textSecondaryAttribute() {
        return 0;
    }

    static boolean isDarknightTheme() {
        return false;
    }

    static int theme() {
        return isDarknightTheme() ? darknightTheme() : lightTheme();
    }

    @Override
    public int dialogTheme() {
        return this.dark ? darknightDialogTheme() : lightDialogTheme();
    }

    @Override
    public boolean usesHostDialogs() {
        return true;
    }

    @Override
    public void styleDialog(AlertDialog dialog) {
        TextView headline = dialog.findViewById(systemId("alertTitle"));
        if (headline != null) {
            headline.setSingleLine(false);
            headline.setTextAppearance(dialogTitleAppearance());
        }
        TextView body = dialog.findViewById(android.R.id.message);
        if (body != null) {
            body.setTextAppearance(dialogBodyAppearance());
        }
        ListView list = dialog.getListView();
        if (list != null) {
            int itemColor = color(dialog.getContext(), dialogItemColorAttribute());
            for (int index = 0; index < list.getChildCount(); index++) {
                colorItem(list.getChildAt(index), itemColor);
            }
            list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    colorItem(child, itemColor);
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
        }
        for (int which : new int[] { AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE,
                AlertDialog.BUTTON_NEUTRAL }) {
            Button action = dialog.getButton(which);
            if (action != null) {
                action.setAllCaps(false);
            }
        }
    }

    private static void colorItem(View child, int color) {
        if (child instanceof TextView item) {
            item.setTextColor(color);
        }
    }

    @SuppressLint("DiscouragedApi")
    private static int systemId(String name) {
        return Resources.getSystem().getIdentifier(name, "id", "android");
    }

    private static int color(Context context, int attribute) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attribute, value, true);
        return (value.resourceId != 0) ? context.getColor(value.resourceId) : value.data;
    }

    @Override
    public TextView text(String value, float size, int color, Typeface typeface) {
        TextView text = new TextView(this.context);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        text.setTextColor(color);
        if (typeface != null) {
            text.setTypeface(typeface);
        }
        return text;
    }

    @Override
    protected int backIconResource() {
        return iconResource("hx_viber_ic_back");
    }

}
