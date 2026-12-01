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
package app.hxreborn.extension.netanalyzer.speedtest;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.netanalyzer.export.ExportMenu;
import app.hxreborn.extension.netanalyzer.ui.HostScreenActivity;
import app.hxreborn.extension.netanalyzer.ui.MaterialIcons;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings("unused")
public final class SpeedHistoryActivity extends HostScreenActivity {

    private static final String DOWNLOAD_LABEL = "Download:";

    private static final String UPLOAD_LABEL = "Upload:";

    private static final int ROW_HORIZONTAL_DP = 16;

    private static final int ROW_VERTICAL_DP = 6;

    private static final int NAME_GAP_DP = 8;

    private static final int LOCATION_END_DP = 4;

    private static final int SWATCH_DP = 10;

    private static final int SWATCH_RADIUS_DP = 3;

    private static final int LABEL_MIN_DP = 75;

    private static final int VALUE_MIN_DP = 95;

    private static final int BITS_END_DP = 4;

    @Override
    protected String screenTitle() {
        return "Speed History";
    }

    @Override
    protected void buildContent() {
        addClearHistoryIcon(false, () -> {
            SpeedHistory.clear(this);
            populate();
        });
        addToolbarIcon(MaterialIcons.MORE, "More Options",
                (view) -> ExportMenu.show(this, view, new SpeedHistoryExport()));
        populate();
    }

    private void populate() {
        this.list.removeAllViews();
        final List<SpeedHistory.Entry> entries = SpeedHistory.load(this);
        if (entries.isEmpty()) {
            introRow("Run a speed test to see results here.");
            return;
        }
        section("History");
        final DateFormat format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM);
        for (int i = entries.size() - 1; i >= 0; i--) {
            addRow(historyRow(entries.get(i), format));
        }
    }

    private LinearLayout historyRow(SpeedHistory.Entry entry, DateFormat format) {
        final LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackground(rowBackground());
        column.setPaddingRelative(dp(ROW_HORIZONTAL_DP), dp(ROW_VERTICAL_DP), dp(ROW_HORIZONTAL_DP),
                dp(ROW_VERTICAL_DP));

        final LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(singleLine(text(entry.connectionType, BODY_MEDIUM, this.palette.rowSubtitle)));
        final TextView location = singleLine(text(entry.name, BODY_MEDIUM, this.palette.valueText));
        location.setPaddingRelative(dp(NAME_GAP_DP), location.getPaddingTop(), dp(LOCATION_END_DP),
                location.getPaddingBottom());
        header.addView(location, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView date = singleLine(
                text(format.format(new Date(entry.date)), BODY_MEDIUM, this.palette.rowSubsubtitle));
        date.setGravity(Gravity.END);
        header.addView(date);
        column.addView(header, matchWidth());

        column.addView(speedLine(DOWNLOAD_LABEL, this.palette.green, entry.downloadBytesPerSecond), lineParams());
        column.addView(speedLine(UPLOAD_LABEL, this.palette.red, entry.uploadBytesPerSecond), lineParams());
        return column;
    }

    private LinearLayout speedLine(String label, int color, long bytesPerSecond) {
        final LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        final View swatch = new View(this);
        final GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(SWATCH_RADIUS_DP));
        swatch.setBackground(shape);
        line.addView(swatch, new LinearLayout.LayoutParams(dp(SWATCH_DP), dp(SWATCH_DP)));
        final TextView labelView = singleLine(text(label, BODY_MEDIUM, this.palette.rowTitle));
        labelView.setMinWidth(dp(LABEL_MIN_DP));
        final LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMarginStart(dp(NAME_GAP_DP));
        line.addView(labelView, labelParams);
        final TextView bits = singleLine(text(SpeedFormat.bits(bytesPerSecond), BODY_MEDIUM, this.palette.valueText));
        bits.setMinWidth(dp(VALUE_MIN_DP));
        bits.setPaddingRelative(0, bits.getPaddingTop(), dp(BITS_END_DP), bits.getPaddingBottom());
        line.addView(bits);
        final TextView bytes = singleLine(text(SpeedFormat.bytes(bytesPerSecond), BODY_MEDIUM, this.palette.valueText));
        bytes.setMinWidth(dp(VALUE_MIN_DP));
        line.addView(bytes);
        return line;
    }

}
