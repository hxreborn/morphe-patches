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
package app.hxreborn.extension.protonpass.autofill;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;

final class SaveExclusionPicker {

    private static final String TITLE = "Never save in";

    private static final String EXPLANATION = "Pass won't ask to save logins in the apps you choose. "
            + "Browsers aren't listed, because one choice would cover every website";

    private static final int BODY_TEXT_SP = 14;

    private static final int LIST_TOP_MARGIN_DP = 12;

    private final Activity activity;

    private final Runnable onSaved;

    private final int accentColor;

    private final Set<String> saved = SaveExclusions.packages();

    private final Set<String> chosen = new HashSet<>(this.saved);

    private final ListView list;

    private final Dialog dialog;

    SaveExclusionPicker(Activity activity, Runnable onSaved) {
        this.activity = activity;
        this.onSaved = onSaved;
        this.accentColor = AccentColor.getAccentColor(PatchesTheme.isDark(PatchesTheme.backgroundSecondary(activity)));
        this.list = new ListView(activity);
        this.dialog = PatchesDialog.createDialog(activity, createSurface());
    }

    void show() {
        this.dialog.show();
        new Thread(() -> {
            final List<InstalledApp> apps = new InstalledApps(this.activity).selectable(this.saved);
            this.activity.runOnUiThread(() -> showApps(apps));
        }).start();
    }

    private void showApps(List<InstalledApp> apps) {
        final InstalledAppAdapter adapter = new InstalledAppAdapter(this.activity, this.accentColor, apps, this.chosen);
        this.list.setAdapter(adapter);
        this.list.setOnItemClickListener((parent, row, position, id) -> adapter.toggle(position));
    }

    private View createSurface() {
        final LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity, TITLE));
        surface.addView(bodyText(EXPLANATION));
        final LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1f);
        listParams.topMargin = PatchesTheme.dpToPx(this.activity, LIST_TOP_MARGIN_DP);
        surface.addView(createListFrame(), listParams);
        surface.addView(createActions(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return surface;
    }

    private View createListFrame() {
        final TextView loading = bodyText("Loading apps\u2026");
        loading.setGravity(Gravity.CENTER);
        this.list.setDivider(null);
        this.list.setFastScrollEnabled(true);
        this.list.setEmptyView(loading);
        final FrameLayout frame = new FrameLayout(this.activity);
        frame.addView(this.list, fillParent());
        frame.addView(loading, fillParent());
        return frame;
    }

    private View createActions() {
        final LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(action("Cancel", () -> this.dialog.dismiss()));
        actions.addView(action("Save", this::save));
        return actions;
    }

    private View action(String label, Runnable onClick) {
        return PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, label, BODY_TEXT_SP, this.accentColor), onClick);
    }

    private TextView bodyText(String text) {
        return PatchesDialog.createTextView(this.activity, text, BODY_TEXT_SP, PatchesTheme.textWeak(this.activity));
    }

    private void save() {
        SaveExclusions.setPackages(this.chosen);
        this.dialog.dismiss();
        this.onSaved.run();
    }

    private static FrameLayout.LayoutParams fillParent() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

}
