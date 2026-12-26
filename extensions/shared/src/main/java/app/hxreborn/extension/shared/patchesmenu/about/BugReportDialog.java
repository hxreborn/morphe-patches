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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.app.AlertDialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class BugReportDialog {

    static final String TITLE = "Report a bug";

    static final String MESSAGE = "Opens the bug form with these fields filled in. For a crash, attach a log. "
            + "The form explains how";

    static final String CANCEL = "Cancel";

    static final String OPEN_FORM = "Open form";

    private static final float HEADLINE_SP = 24f;

    private static final float FIELD_SP = 14f;

    private static final int TITLE_TOP_PADDING_DP = 24;

    private static final int TITLE_SIDE_PADDING_DP = 24;

    private static final int TITLE_GAP_DP = 16;

    private static final int TITLE_BOTTOM_PADDING_DP = 16;

    private static final int FIELDS_SIDE_PADDING_DP = 24;

    private static final int FIELDS_TOP_PADDING_DP = 8;

    private static final int FIELD_GAP_DP = 8;

    private static final int LABEL_GAP_DP = 12;

    private final AboutContent content;

    private final DeviceInfo device;

    private final SettingsStyle style;

    private final Context context;

    private BugReportDialog(AboutContent content, DeviceInfo device) {
        this.content = content;
        this.device = device;
        this.style = content.host.style();
        this.context = content.host.activity();
    }

    static void show(AboutContent content) {
        new BugReportDialog(content, DeviceInfo.current()).show();
    }

    static AlertDialog show(AboutContent content, DeviceInfo device) {
        return new BugReportDialog(content, device).show();
    }

    private AlertDialog show() {
        String url = new BugReport(this.content.appName, this.content.appVersion, this.content.bundleVersion,
                this.device)
            .url();
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context, this.style.dialogTheme());
        if (this.style.usesHostDialogs()) {
            builder.setTitle(this.content.text("hx_menu_report_bug", TITLE));
        } else {
            builder.setCustomTitle(titleView());
        }
        AlertDialog dialog = builder.setMessage(this.content.text("hx_menu_bug_message", MESSAGE))
            .setView(fieldsView())
            .setPositiveButton(this.content.text("hx_menu_open_form", OPEN_FORM),
                    (shown, which) -> AboutLinks.openUrl(this.context, url))
            .setNegativeButton(this.content.text("hx_menu_cancel", CANCEL), null)
            .show();
        this.style.styleDialog(dialog);
        return dialog;
    }

    private View titleView() {
        LinearLayout title = new LinearLayout(this.context);
        title.setOrientation(LinearLayout.VERTICAL);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setPadding(this.style.dp(TITLE_SIDE_PADDING_DP), this.style.dp(TITLE_TOP_PADDING_DP),
                this.style.dp(TITLE_SIDE_PADDING_DP), this.style.dp(TITLE_BOTTOM_PADDING_DP));
        ImageView icon = new ImageView(this.context);
        icon.setImageDrawable(AboutIcons.report(this.style.accent));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        title.addView(icon, new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP)));
        TextView headline = this.style.text(this.content.text("hx_menu_report_bug", TITLE), HEADLINE_SP,
                this.style.primaryText, null);
        headline.setGravity(Gravity.CENTER);
        SettingsStyle.markHeading(headline);
        LinearLayout.LayoutParams headlineParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        headlineParams.topMargin = this.style.dp(TITLE_GAP_DP);
        title.addView(headline, headlineParams);
        return title;
    }

    private View fieldsView() {
        TableLayout fields = new TableLayout(this.context);
        fields.setColumnShrinkable(1, true);
        fields.setColumnStretchable(1, true);
        fields.setPadding(this.style.dp(FIELDS_SIDE_PADDING_DP), this.style.dp(FIELDS_TOP_PADDING_DP),
                this.style.dp(FIELDS_SIDE_PADDING_DP), 0);
        addField(fields, this.content.text("hx_menu_field_app", "App"), this.content.appLabel(), false);
        addField(fields, this.content.text("hx_menu_field_patches", "Patches"), this.content.bundleVersion, true);
        addField(fields, this.content.text("hx_menu_field_device", "Device"), this.device.label(), true);
        addField(fields, this.content.text("hx_menu_field_architecture", "Architecture"), this.device.abi(), true);
        return fields;
    }

    private void addField(TableLayout fields, String label, String value, boolean spaced) {
        TableRow line = new TableRow(this.context);
        TextView name = this.style.text(label, FIELD_SP, this.style.secondaryText, null);
        name.setPaddingRelative(0, 0, this.style.dp(LABEL_GAP_DP), 0);
        line.addView(name);
        line.addView(this.style.text(value, FIELD_SP, this.style.primaryText, null));
        TableLayout.LayoutParams params = new TableLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        if (spaced) {
            params.topMargin = this.style.dp(FIELD_GAP_DP);
        }
        fields.addView(line, params);
    }

}
