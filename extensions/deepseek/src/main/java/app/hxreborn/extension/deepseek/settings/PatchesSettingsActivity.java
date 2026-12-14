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
package app.hxreborn.extension.deepseek.settings;

import java.util.Collection;
import java.util.Collections;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String SECTION_PREFIX = "hx_deepseek_section_";

    private static final String PRIVACY_SECTION = "Privacy";

    private static final String ROOT_CHECKS_ICON = "hx_deepseek_ic_shield";

    private static final String UPDATES_SECTION = "Updates";

    private static final String UPDATES_ICON = "hx_deepseek_ic_update";

    private final ConfirmationTouchGuard touchGuard = new ConfirmationTouchGuard();

    private SettingsStyle style;

    private SettingsRows rows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (HostTheme.isDark(this) != this.style.dark) {
            recreate();
        }
    }

    @Override
    protected View createScreen() {
        int scrollY = shownScrollY();
        LinearLayout screen = (LinearLayout) super.createScreen();
        StatusStrip.attach(screen, this.style.screenBackground);
        restoreScroll(screen, scrollY);
        return screen;
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = super.showDialog(builder);
        this.touchGuard.track(dialog);
        return dialog;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return this.touchGuard.consumes(event) || super.dispatchTouchEvent(event);
    }

    private int shownScrollY() {
        View content = findViewById(android.R.id.content);
        if (content instanceof ViewGroup root && root.getChildCount() > 0
                && root.getChildAt(0) instanceof LinearLayout screen && screen.getChildCount() > 1
                && screen.getChildAt(1) instanceof ScrollView scroll) {
            return scroll.getScrollY();
        }
        return 0;
    }

    private static void restoreScroll(LinearLayout screen, int scrollY) {
        if (scrollY == 0 || !(screen.getChildAt(1) instanceof ScrollView scroll)) {
            return;
        }
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom, int oldLeft, int oldTop,
                    int oldRight, int oldBottom) {
                if (scroll.getChildAt(0).getHeight() > 0) {
                    scroll.removeOnLayoutChangeListener(this);
                    scroll.scrollTo(0, scrollY);
                }
            }
        });
    }

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout privacy = this.rows.card();
        if (AppliedPatches.disableRootChecks()) {
            addSkipSuAndMagiskChecksRow(privacy);
        }
        LinearLayout updates = this.rows.card();
        if (AppliedPatches.disableUpdatePrompts()) {
            addDisableUpdatePromptsRow(updates);
        }
        addSection(column, PRIVACY_SECTION, privacy);
        addSection(column, UPDATES_SECTION, updates);
        if (privacy.getChildCount() + updates.getChildCount() > 0) {
            column.addView(this.rows.resetButton(this::confirmReset));
        }

        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() > 0) {
            String sectionName = MenuStrings.resourceName(SECTION_PREFIX, title);
            column.addView(this.rows.sectionHeader(MenuStrings.text(this, sectionName, title)));
            column.addView(card);
        }
    }

    private void addDisableUpdatePromptsRow(LinearLayout card) {
        String name = AppliedPatches.disableUpdatePromptsName();
        this.rows.patchSwitchRow(card, UPDATES_ICON, name,
                MenuStrings.patchDescription(this, name, AppliedPatches.disableUpdatePromptsDescription()),
                PatchSettings.isEnabled(PatchSettings.DISABLE_UPDATE_PROMPTS),
                setting(PatchSettings.DISABLE_UPDATE_PROMPTS, RestartPolicy.LIVE,
                        () -> PatchSettings.isEnabled(PatchSettings.DISABLE_UPDATE_PROMPTS)),
                (enabled) -> PatchSettings.setEnabled(PatchSettings.DISABLE_UPDATE_PROMPTS, enabled));
    }

    private void addSkipSuAndMagiskChecksRow(LinearLayout card) {
        String name = AppliedPatches.disableRootChecksName();
        this.rows.savedPatchSwitchRow(card, ROOT_CHECKS_ICON, name,
                MenuStrings.patchDescription(this, name, AppliedPatches.disableRootChecksDescription()),
                PatchSettings.isEnabled(PatchSettings.DISABLE_ROOT_CHECKS),
                setting(PatchSettings.DISABLE_ROOT_CHECKS, RestartPolicy.REQUIRED,
                        () -> PatchSettings.isEnabled(PatchSettings.DISABLE_ROOT_CHECKS)),
                (enabled) -> PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, enabled));
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Collections.singletonList(AppliedPatches.gmsCoreSupportName());
    }

    @Override
    protected void initializeSettings() {
        PatchSettings.initialize(this);
    }

    @Override
    protected SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected SettingsRows createRows(app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    protected boolean resetToDefaults() {
        return PatchSettings.resetToDefaults();
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return MenuStrings.text(this, "hx_deepseek_restart_message", "DeepSeek must restart to apply the change");
    }

}
