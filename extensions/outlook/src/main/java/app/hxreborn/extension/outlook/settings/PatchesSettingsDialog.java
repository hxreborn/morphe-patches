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
package app.hxreborn.extension.outlook.settings;

import java.util.Collection;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressWarnings({ "deprecation", "NullableProblems" })
final class PatchesSettingsDialog extends PatchesSettingsDialogBase implements View.OnAttachStateChangeListener {

    private static final String HIDE_CALENDAR_TAB_TITLE = "Hide Calendar";

    private static final String HIDE_CALENDAR_TAB_SUMMARY = "Moves Calendar into the Apps drawer";

    private static final String HIDE_APPS_TAB_TITLE = "Hide Apps";

    private static final String HIDE_APPS_TAB_SUMMARY = "Removes the Apps button";

    private static final String HIDE_NAVIGATION_BAR_TITLE = "Hide bottom bar";

    private static final String HIDE_NAVIGATION_BAR_SUMMARY = "Removes the whole bar, leaving only Mail";

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        this(activity, new SettingsStyle(activity));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        configureRestart("Outlook must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = new SettingsRows(activity, style);
        this.dialog = dialog();
        this.scroll = new ScrollView(activity);
        this.dialog.setOwnerActivity(activity);
        this.dialog.setOnDismissListener(
                (dismissed) -> this.activity.getWindow().getDecorView().removeOnAttachStateChangeListener(this));
    }

    @SuppressWarnings("DataFlowIssue")
    void show() {
        View screen = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
        refreshContent(this.scroll);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        this.dialog.setContentView(screen);
        styleWindow(this.dialog.getWindow());
        this.activity.getWindow().getDecorView().addOnAttachStateChangeListener(this);
        this.dialog.show();
        this.dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    @Override
    protected View createContent() {
        SectionCards<OutlookSection> cards = new SectionCards<>(this, OutlookSection.class);
        for (OutlookSwitch patchSwitch : OutlookSwitch.values()) {
            cards.addSwitch(patchSwitch.section, patchSwitch);
        }
        if (AppliedPatches.isApplied(AppliedPatches.SUMMARIZE_MESSAGES_WITH_AI)) {
            addProviderRows(this, cards.card(OutlookSection.MAIL));
        }
        LinearLayout navigation = cards.card(OutlookSection.BOTTOM_BAR);
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_NAVIGATION_BUTTONS)) {
            addNavigationButtonRows(navigation);
        }
        addFloatingBarRows(this, navigation);
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addNavigationButtonRows(LinearLayout card) {
        LinearLayout calendarRow = this.rows.switchRow(card, PatchIcons.CALENDAR, HIDE_CALENDAR_TAB_TITLE,
                HIDE_CALENDAR_TAB_SUMMARY, PatchSettings.hideCalendarTab(),
                setting(PatchSettings.HIDE_CALENDAR_TAB, RestartPolicy.REQUIRED,
                        () -> PatchSettings.isEnabled(PatchSettings.HIDE_CALENDAR_TAB)),
                (enabled) -> saveOrRestore(PatchSettings.HIDE_CALENDAR_TAB, enabled));
        LinearLayout appsRow = this.rows.switchRow(card, PatchIcons.APPS, HIDE_APPS_TAB_TITLE, HIDE_APPS_TAB_SUMMARY,
                PatchSettings.hideAppsTab(),
                setting(PatchSettings.HIDE_APPS_TAB, RestartPolicy.REQUIRED,
                        () -> PatchSettings.isEnabled(PatchSettings.HIDE_APPS_TAB)),
                (enabled) -> saveOrRestore(PatchSettings.HIDE_APPS_TAB, enabled));
        this.rows.switchRow(card, PatchIcons.NAVIGATION, HIDE_NAVIGATION_BAR_TITLE, HIDE_NAVIGATION_BAR_SUMMARY,
                PatchSettings.hideNavigationBar(),
                setting(PatchSettings.HIDE_NAVIGATION_BAR, RestartPolicy.REQUIRED, PatchSettings::hideNavigationBar),
                (enabled) -> {
                    this.rows.setRowEnabled(calendarRow, !enabled);
                    this.rows.setRowEnabled(appsRow, !enabled);
                    saveOrRestore(PatchSettings.HIDE_NAVIGATION_BAR, enabled);
                });
        this.rows.setRowEnabled(calendarRow, !PatchSettings.hideNavigationBar());
        this.rows.setRowEnabled(appsRow, !PatchSettings.hideNavigationBar());
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    static void addProviderRows(PatchesMenuScreen screen, LinearLayout card) {
    }

    static void resetProviderSettings(Context context) {
    }

    static void addFloatingBarRows(PatchesMenuScreen screen, LinearLayout card) {
    }

    private void confirmReset() {
        boolean[] saved = new boolean[1];
        confirmReset(() -> {
            saved[0] = PatchSettings.resetToDefaults();
            resetProviderSettings(this.activity);
            PatchSettings.updateUnreadShortcut(this.activity);
        }, () -> refreshContent(this.scroll), () -> {
            if (saved[0]) {
                requestRestartIfPending();
            }
        });
    }

    private void saveOrRestore(String key, boolean enabled) {
        if (PatchSettings.setEnabled(key, enabled)) {
            return;
        }
        PatchSettings.setEnabled(key, !enabled);
        this.scroll.post(() -> refreshContent(this.scroll));
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        MaterialDialogStyle.apply(confirmation, this.style);
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    private void styleWindow(Window window) {
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        if (!this.style.dark) {
            int lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                lightBars |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(lightBars);
        }
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        this.dialog.dismiss();
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
