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
package app.hxreborn.extension.shared.patchesmenu.about.translation;

import android.app.Activity;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.about.AboutIcons;

public final class TranslateControl {

    public static final String TRANSLATE = "Translate";

    public static final String SHOW_ORIGINAL = "Show original";

    public static final String TRANSLATING = "Translating";

    public static final String FAILED = "Couldn't translate";

    public final FrameLayout action;

    private final AboutContent content;

    private final SettingsStyle style;

    private final ImageView button;

    private final View indicator;

    private TranslationState shown;

    TranslateControl(AboutContent content, Runnable toggle) {
        this.content = content;
        this.style = content.host.style();
        Activity activity = content.host.activity();
        this.button = this.style.appBarAction(null, null, toggle);
        this.button.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        this.indicator = content.loadingIndicator(null);
        this.action = new FrameLayout(activity);
        this.action.addView(this.button);
        int indicatorSize = this.style.dp(SettingsStyle.ICON_DP);
        this.action.addView(this.indicator, new FrameLayout.LayoutParams(indicatorSize, indicatorSize, Gravity.CENTER));
        show(TranslationState.UNAVAILABLE);
    }

    void show(TranslationState state) {
        if (state == this.shown) {
            return;
        }
        this.shown = state;
        boolean on = state == TranslationState.ON;
        boolean waiting = state == TranslationState.WAITING;
        this.action.setVisibility((state == TranslationState.UNAVAILABLE) ? View.GONE : View.VISIBLE);
        this.style.setActionCircle(this.button, on);
        int iconColor = on ? SettingsStyle.contentColorOn(this.style.accent) : this.style.primaryText;
        this.button.setImageDrawable(waiting ? null : AboutIcons.translate(iconColor));
        String label = label(state);
        this.button.setContentDescription(label);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            this.button.setTooltipText(label);
        } else {
            this.button.setOnLongClickListener((view) -> {
                showMessage(label);
                return true;
            });
        }
        this.indicator.setVisibility(waiting ? View.VISIBLE : View.GONE);
    }

    void showFailure() {
        showMessage(this.content.text("hx_menu_translation_failed", FAILED));
    }

    private String label(TranslationState state) {
        switch (state) {
            case ON:
                return this.content.text("hx_menu_show_original", SHOW_ORIGINAL);
            case WAITING:
                return this.content.text("hx_menu_translating", TRANSLATING);
            default:
                return this.content.text("hx_menu_translate", TRANSLATE);
        }
    }

    private void showMessage(String message) {
        Toast.makeText(this.content.host.activity(), message, Toast.LENGTH_SHORT).show();
    }

}
