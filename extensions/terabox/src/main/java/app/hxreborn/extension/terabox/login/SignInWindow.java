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
package app.hxreborn.extension.terabox.login;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.nightmode.NightMode;

final class SignInWindow {

    static final int DARK_BACKGROUND = Color.BLACK;

    private final Dialog dialog;

    private final WebView page;

    @SuppressLint("SetJavaScriptEnabled")
    @SuppressWarnings("deprecation")
    SignInWindow(Activity activity, String userAgent) {
        this.page = new WebView(activity);
        WebSettings settings = this.page.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUserAgentString(userAgent);
        CookieManager.getInstance().setAcceptThirdPartyCookies(this.page, true);

        boolean night = NightMode.isActive(activity);
        this.dialog = new Dialog(activity, (night) ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        FrameLayout container = new FrameLayout(activity);
        if (night) {
            this.page.setBackgroundColor(DARK_BACKGROUND);
            container.setBackgroundColor(DARK_BACKGROUND);
        } else {
            container.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        container.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        container.addView(this.page);
        this.dialog.setContentView(container);
    }

    WebView page() {
        return this.page;
    }

    void show(Runnable onDismissed) {
        this.dialog.setOnDismissListener((d) -> {
            onDismissed.run();
            this.page.destroy();
        });
        this.dialog.show();
    }

    void dismiss() {
        if (this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
    }

}
