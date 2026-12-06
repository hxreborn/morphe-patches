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
package app.hxreborn.extension.viber.chats;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class EditHistoryDialog {

    private static final int CONTENT_PADDING_DP = 24;

    private static final int LIST_TOP_PADDING_DP = 8;

    private static final int VERSION_SPACING_DP = 16;

    private static final int LABEL_SPACING_DP = 2;

    private static final float LABEL_TEXT_SP = 12f;

    private static final float VERSION_TEXT_SP = 16f;

    private static final String DATE_SEPARATOR = ": ";

    private static final String DATE_SKELETON_24_HOUR = "yMMMdHHmmss";

    private static final String DATE_SKELETON_12_HOUR = "yMMMdhmmssa";

    private final Activity activity;

    private final List<EditVersion> versions;

    private final SimpleDateFormat dateFormat;

    EditHistoryDialog(Activity activity, List<EditVersion> versions) {
        this.activity = activity;
        this.versions = versions;
        Locale locale = Locale.getDefault();
        String skeleton = DateFormat.is24HourFormat(activity) ? DATE_SKELETON_24_HOUR : DATE_SKELETON_12_HOUR;
        this.dateFormat = new SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale);
    }

    void show() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.activity);
        Context context = builder.getContext();
        int padding = Dimensions.dp(context, CONTENT_PADDING_DP);

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(padding, Dimensions.dp(context, LIST_TOP_PADDING_DP), padding, 0);
        for (EditVersion version : this.versions) {
            TextView label = textView(context, label(version), LABEL_TEXT_SP);
            label.setPadding(0, 0, 0, Dimensions.dp(context, LABEL_SPACING_DP));
            list.addView(label);
            TextView versionText = textView(context, version.text, VERSION_TEXT_SP);
            versionText.setTextIsSelectable(true);
            versionText.setPadding(0, 0, 0, Dimensions.dp(context, VERSION_SPACING_DP));
            list.addView(versionText);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(list);
        builder.setTitle(MenuStrings.text(this.activity, "hx_viber_edit_history_title", "Edit history"))
            .setView(scroll)
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_ok", "OK"), null)
            .show();
    }

    private String label(EditVersion version) {
        if (!version.hasDate()) {
            return MenuStrings.text(this.activity, "hx_viber_edit_history_earlier", "Earlier version");
        }
        String name = version.isOriginal()
                ? MenuStrings.text(this.activity, "hx_viber_edit_history_original", "Original")
                : MenuStrings.text(this.activity, "hx_viber_edit_history_edited", "Edited");
        return name + DATE_SEPARATOR + this.dateFormat.format(new Date(version.date));
    }

    private static TextView textView(Context context, String text, float size) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        return view;
    }

}
