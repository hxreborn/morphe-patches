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
package app.hxreborn.extension.protonvpn.serversorting;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.DisplayMetrics;
import android.util.TypedValue;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class SortTitles {

    private static final long DIMMED_ALPHA = 0x61FFFFFF_FFFFFFFFL;

    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private static final int WIDEST_LATENCY_MS = 999;

    private static final float TEXT_SIZE_SP = 14f;

    private static final float TOUCH_PADDING_DP = 14f;

    private static final float TOUCH_SIDE_DP = 8f;

    private static final float INFO_SIZE_DP = 16f;

    private static final float INFO_PADDING_DP = 12f;

    private static final float INFO_WIDTH_DP = INFO_SIZE_DP + 2 * INFO_PADDING_DP;

    private final Context context;

    private final String orderKey;

    private final SortOrder shown;

    private final boolean latencyAvailable;

    private final Object composer;

    SortTitles(Context context, String orderKey, SortOrder shown, boolean latencyAvailable, Object composer) {
        this.context = context;
        this.orderKey = orderKey;
        this.shown = shown;
        this.latencyAvailable = latencyAvailable;
        this.composer = composer;
    }

    void show(Object header, Object onOpenInfo) {
        final float latencyWidth = RowMetrics.LATENCY_BAR_DP + textWidth(
                this.context.getString(RowMetrics.latencyText(WIDEST_LATENCY_MS), WIDEST_LATENCY_MS), Typeface.DEFAULT);
        final float loadWidth = RowMetrics.loadBarDp(this.context) + textWidth("100%", Typeface.DEFAULT);
        final String latency = MenuStrings.text(this.context, "hx_protonvpn_title_latency", "Latency");
        final String load = MenuStrings.text(this.context, "hx_protonvpn_title_load", "Load");
        final float latencyRoomDp = latencyWidth + RowMetrics.COLUMN_GAP_DP
                - textWidth(latency + this.shown.latency.arrow, MEDIUM);
        final float loadStartDp = touchSide(latencyRoomDp);
        title(latency, RowMetrics.NAME_GAP_DP, ServerSortingSettings.latencyKey(this.orderKey), this.shown.latency,
                this.latencyAvailable, latencyRoomDp - loadStartDp);
        final float loadRoomDp = loadWidth + RowMetrics.SERVER_END_DP - INFO_WIDTH_DP
                - textWidth(load + this.shown.load.arrow, MEDIUM);
        title(load, loadStartDp, ServerSortingSettings.loadKey(this.orderKey), this.shown.load, true, loadRoomDp);
        final Object button = HostUi.button(HostUi.modifier(), null, new InfoClick(header, onOpenInfo));
        final Object padded = HostUi.padding(button, Math.max(0f, INFO_PADDING_DP + Math.min(0f, loadRoomDp)),
                INFO_PADDING_DP, INFO_PADDING_DP, INFO_PADDING_DP);
        HostUi.icon(HostUi.infoIcon(), this.context.getString(HostUi.infoLabel()), HostUi.size(padded, INFO_SIZE_DP),
                HostUi.weakColor(this.composer), this.composer);
    }

    private void title(String name, float startDp, String key, SortDirection direction, boolean available,
            float roomDp) {
        final float endDp = touchSide(roomDp);
        final Object placed = HostUi.padding(HostUi.modifier(), 0f, 0f, Math.max(0f, roomDp - endDp), 0f);
        final Object button = HostUi.button(placed, MenuStrings.text(this.context, "hx_protonvpn_sort", "Sort"),
                new OrderClick(key, direction.next(), available));
        HostUi.text(name + direction.arrow, HostUi.padding(button, startDp, TOUCH_PADDING_DP, endDp, TOUCH_PADDING_DP),
                color(direction != SortDirection.OFF, available), false, this.composer);
    }

    private static float touchSide(float roomDp) {
        return Math.max(0f, Math.min(TOUCH_SIDE_DP, roomDp));
    }

    private long color(boolean selected, boolean available) {
        if (selected) {
            return ServerTags.accentColor(this.composer);
        }
        final long color = HostUi.weakColor(this.composer);
        return available ? color : color & DIMMED_ALPHA;
    }

    private float textWidth(String text, Typeface typeface) {
        final DisplayMetrics metrics = this.context.getResources().getDisplayMetrics();
        final TextPaint paint = new TextPaint();
        paint.setTypeface(typeface);
        paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, TEXT_SIZE_SP, metrics));
        return paint.measureText(text) / metrics.density;
    }

}
