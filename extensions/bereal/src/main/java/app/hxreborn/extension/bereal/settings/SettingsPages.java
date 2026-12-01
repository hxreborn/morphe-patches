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
package app.hxreborn.extension.bereal.settings;

import android.animation.LayoutTransition;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.bereal.BuildConfig;
import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

final class SettingsPages {

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final PatchCatalog catalog;

    private final PageHost host;

    private final String hostVersion;

    private TextView status;

    SettingsPages(Activity activity, SettingsStyle style, SettingsRows rows, PatchCatalog catalog, PageHost host,
            String hostVersion) {
        this.activity = activity;
        this.style = style;
        this.rows = rows;
        this.catalog = catalog;
        this.host = host;
        this.hostVersion = hostVersion;
    }

    void page(LinearLayout content) {
        this.status = statusLine();
        refreshStatus();
        content.addView(this.status, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        for (PatchGroup group : this.catalog.groups) {
            content.addView(this.rows.sectionHeader(group.title));
            final LinearLayout card = this.rows.card();
            addCard(content, card);
            for (PatchGroup.Row spec : group.rows) {
                addRow(card, spec);
            }
        }
        content.addView(this.rows.sectionHeader("About"));
        final LinearLayout card = this.rows.card();
        this.rows.action(card, "ic_arrow_counterclockwise", "Reset to defaults", PatchesMenuText.RESET_DESCRIPTION,
                this.host::requestReset);
        this.rows.value(card, "ic_info_circle", "App version", this.hostVersion);
        this.rows.value(card, "ic_hammer_circle", "Patch bundle", BuildConfig.BUNDLE_VERSION);
        addCard(content, card);
    }

    private TextView statusLine() {
        final TextView view = this.style.text("", SettingsStyle.SECTION_SP, SettingsStyle.SECONDARY_TEXT,
                this.style.fonts.regular);
        view.setGravity(Gravity.CENTER);
        view.setPadding(0, this.style.dp(4), 0, this.style.dp(4));
        return view;
    }

    private void refreshStatus() {
        final String status = PatchSummary.status(this.catalog.on(), this.catalog.off(), this.catalog.applied());
        final SpannableString spanned = new SpannableString(status);
        int index = 0;
        while (index < status.length()) {
            if (Character.isDigit(status.charAt(index))) {
                int end = index;
                while (end < status.length() && Character.isDigit(status.charAt(end))) {
                    end++;
                }
                spanned.setSpan(new ForegroundColorSpan(SettingsStyle.PRIMARY_TEXT), index, end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                index = end;
            } else {
                index++;
            }
        }
        this.status.setText(spanned);
    }

    @TargetApi(Build.VERSION_CODES.S_V2)
    @SuppressLint("UseRequiresApi")
    private void addRow(LinearLayout card, PatchGroup.Row spec) {
        switch (spec.kind) {
            case LOCATION:
                locationRow(card, spec);
                break;
            case FOLDER:
                folderRow(card, spec);
                break;
            case ACTION:
                this.rows.action(card, spec.iconName, spec.title, spec.description,
                        () -> spec.action.accept(this.activity));
                break;
            case ALWAYS_ON:
                this.rows.alwaysOnRow(card, spec.iconName, spec.title, spec.description);
                break;
            default:
                this.rows.switchRow(card, spec.iconResource(this.style), spec.title, spec.description, spec.setting,
                        this.host.setting(spec.setting.key, spec.restartPolicy, spec.setting::get),
                        this::refreshStatus);
                break;
        }
    }

    private void locationRow(LinearLayout card, PatchGroup.Row spec) {
        final LocationRows location = new LocationRows(this.activity, this.style, this.rows,
                this.host.setting(PatchSettings.LOCATION_LATITUDE.key, RestartPolicy.LIVE,
                        () -> new java.util.ArrayList<>(java.util.Arrays.asList(PatchSettings.LOCATION_LATITUDE.get(),
                                PatchSettings.LOCATION_LONGITUDE.get(), PatchSettings.LOCATION_LABEL.get()))));
        final SettingsRows.Row row = this.rows.switchRow(card, spec.iconResource(this.style), spec.title,
                spec.description, spec.setting,
                this.host.setting(spec.setting.key, spec.restartPolicy, spec.setting::get), () -> {
                    refreshStatus();
                    location.refresh();
                });
        card.addView(location.build(row));
        card.post(() -> card.setLayoutTransition(new LayoutTransition()));
    }

    private void folderRow(LinearLayout card, PatchGroup.Row spec) {
        this.rows.textRow(card, spec.iconName, spec.title, spec.description);
        card.addView(new FolderMenu(this.activity, this.style, this.host).build(this.host
            .setting(PatchSettings.DOWNLOAD_FOLDER.key, spec.restartPolicy, PatchSettings.DOWNLOAD_FOLDER::get)));
    }

    private void addCard(LinearLayout content, LinearLayout card) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(12);
        content.addView(card, params);
    }

}
