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

import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.update.CheckListener;
import app.hxreborn.extension.shared.patchesmenu.update.CheckResult;
import app.hxreborn.extension.shared.patchesmenu.update.CheckTrigger;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateStatus;

public final class AboutMenuRow implements CheckListener<CheckResult>, View.OnAttachStateChangeListener {

    static final String TITLE = "About";

    static final String UPDATE_AVAILABLE = "update available";

    private static final int DOT_DP = 8;

    private static final int DOT_START_MARGIN_DP = 16;

    private final AboutContent content;

    private final LinearLayout row;

    private final View dot;

    private AboutMenuRow(AboutContent content) {
        this.content = content;
        AboutHost host = content.host;
        SettingsStyle style = host.style();
        this.row = IconRow.create(host, AboutIcons.info(style.primaryText), content.text("hx_menu_about", TITLE),
                content.appLabel(), versionLine(content));
        this.dot = new View(host.activity());
        GradientDrawable dotShape = new GradientDrawable();
        dotShape.setShape(GradientDrawable.OVAL);
        dotShape.setColor(style.accent);
        this.dot.setBackground(dotShape);
        this.dot.setVisibility(View.GONE);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(style.dp(DOT_DP), style.dp(DOT_DP));
        dotParams.setMarginStart(style.dp(DOT_START_MARGIN_DP));
        this.row.addView(this.dot, dotParams);
        IconRow.addTrailingIcon(host, this.row, AboutIcons.chevron(style.secondaryText));
        this.row.setContentDescription(description(false));
        this.row.setOnClickListener((view) -> AboutPage.open(content));
        PageRoutes.opener(this.row, AboutPage.ROUTE);
        this.row.addOnAttachStateChangeListener(this);
    }

    public static View row(AboutHost host) {
        return of(AboutContent.of(host)).row;
    }

    static AboutMenuRow of(AboutContent content) {
        return new AboutMenuRow(content);
    }

    View view() {
        return this.row;
    }

    void render(CheckResult result) {
        boolean available = result.status == UpdateStatus.AVAILABLE;
        this.dot.setVisibility(available ? View.VISIBLE : View.GONE);
        this.row.setContentDescription(description(available));
    }

    private String description(boolean available) {
        String lines = this.content.text("hx_menu_about", TITLE) + ", " + this.content.appLabel() + ", "
                + versionLine(this.content);
        return available ? lines + ", " + this.content.text("hx_menu_update_available", UPDATE_AVAILABLE) : lines;
    }

    private static String versionLine(AboutContent content) {
        return "hx v" + content.bundleVersion;
    }

    @Override
    public void onCheckResult(CheckResult result) {
        render(result);
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        this.content.check.setListener(this);
        AboutPage.showDetails(this.content);
        render(this.content.check.cached());
        this.content.check.request(CheckTrigger.AUTOMATIC);
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        this.content.check.clearListener(this);
    }

}
