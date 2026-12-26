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
package hx.downloads;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import hx.debuginfo.DebugInfo;
import hx.debuginfo.DebugReport;

final class DownloadsSheet implements ExportProgress {

    private static final int SHEET_COLOR = 0xFF383A40;

    private static final int DIVIDER_COLOR = 0x1AFFFFFF;

    private static final int PRIMARY_TEXT_COLOR = Color.WHITE;

    private static final int SECONDARY_TEXT_COLOR = 0xFF9BA0A8;

    private static final int ACTION_COLOR = 0xFF07B84E;

    private static final int ACTION_BACKGROUND_COLOR = 0x1AFFFFFF;

    private static final float CORNER_DP = 8f;

    private static final float ACTION_CORNER_DP = 4f;

    private static final int HEADER_HEIGHT_DP = 55;

    private static final int ROW_MIN_HEIGHT_DP = 64;

    private static final int HORIZONTAL_INSET_DP = 16;

    private static final int DETAIL_GAP_DP = 2;

    private static final int ACTION_HEIGHT_DP = 48;

    private static final int ACTION_PILL_HEIGHT_DP = 24;

    private static final int ACTION_PADDING_DP = 8;

    private static final int ACTION_GAP_DP = 12;

    private static final int DIVIDER_DP = 1;

    private static final float TITLE_SP = 16f;

    private static final float ROW_TITLE_SP = 14f;

    private static final float DETAIL_SP = 12f;

    private static final float ACTION_SP = 12f;

    private static final float MAX_LIST_SCREEN_FRACTION = 0.6f;

    private static final String CANCEL = "Cancel";

    private static final String EMPTY = "No finished downloads";

    private static final String SAVE = "Save";

    private static final String SAVED = "Saved";

    private static final String WAITING = "Waiting";

    private static final String RETRY = "Retry";

    private static final String UNSUPPORTED = "Unsupported";

    private final Activity activity;

    private final Dialog dialog;

    private final DefaultDownloadKey defaultKey;

    private final Map<String, TextView> actions = new HashMap<>();

    private final Map<String, DownloadRow> rows = new HashMap<>();

    private Set<String> savedNames;

    DownloadsSheet(Activity activity, DefaultDownloadKey defaultKey) {
        this.activity = activity;
        this.defaultKey = defaultKey;
        this.dialog = new Dialog(activity);
    }

    void show() {
        List<DownloadRow> finished = DownloadTable.readFinished(this.activity);
        this.savedNames = new MovieExport(this.activity.getContentResolver()).savedNames();
        LinearLayout sheet = new LinearLayout(this.activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(sheetBackground());
        sheet.addView(centeredText(SaveDownloads.LABEL),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(HEADER_HEIGHT_DP)));
        sheet.addView(divider());
        sheet.addView(list(finished), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (DebugInfo.isInstalled()) {
            sheet.addView(divider());
            TextView debug = centeredText(DebugReport.LABEL);
            debug.setOnClickListener((view) -> {
                this.dialog.dismiss();
                DebugReport.copyAndShare(this.activity);
            });
            sheet.addView(debug,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(HEADER_HEIGHT_DP)));
        }
        TextView cancel = centeredText(CANCEL);
        cancel.setOnClickListener((view) -> this.dialog.dismiss());
        sheet.addView(cancel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(HEADER_HEIGHT_DP)));
        sheet.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, 0, 0, bottomInset(insets));
            return insets;
        });

        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.dialog.setContentView(sheet);
        this.dialog.setOnDismissListener((dialogInterface) -> ExportQueue.get().listen(null));
        Window window = this.dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
        ExportQueue.get().listen(this);
        this.dialog.show();
    }

    @Override
    public void onProgress(String path, int percent) {
        TextView action = this.actions.get(path);
        DownloadRow row = this.rows.get(path);
        if (action == null || row == null) {
            return;
        }
        if (percent == ExportQueue.IDLE) {
            this.savedNames.add(row.fileName());
        }
        bindAction(action, row);
    }

    private View list(List<DownloadRow> finished) {
        LinearLayout list = new LinearLayout(this.activity);
        list.setOrientation(LinearLayout.VERTICAL);
        if (finished.isEmpty()) {
            TextView empty = centeredText(EMPTY);
            empty.setTypeface(Typeface.DEFAULT);
            empty.setTextColor(SECONDARY_TEXT_COLOR);
            list.addView(empty,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(HEADER_HEIGHT_DP)));
        }
        for (DownloadRow row : finished) {
            list.addView(downloadRow(row));
            list.addView(divider());
        }
        ScrollView scroll = new ScrollView(this.activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int limit = (int) (getResources().getDisplayMetrics().heightPixels * MAX_LIST_SCREEN_FRACTION);
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(list);
        return scroll;
    }

    private View downloadRow(DownloadRow row) {
        LinearLayout rowLayout = new LinearLayout(this.activity);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setGravity(Gravity.CENTER_VERTICAL);
        rowLayout.setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));
        rowLayout.setPaddingRelative(dp(HORIZONTAL_INSET_DP), 0, dp(HORIZONTAL_INSET_DP), 0);

        LinearLayout texts = new LinearLayout(this.activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = singleLine(row.title(), ROW_TITLE_SP, PRIMARY_TEXT_COLOR);
        TextView details = singleLine(row.details(), DETAIL_SP, SECONDARY_TEXT_COLOR);
        details.setPadding(0, dp(DETAIL_GAP_DP), 0, 0);
        texts.addView(title);
        texts.addView(details);
        rowLayout.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView action = new TextView(this.activity);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, ACTION_SP);
        action.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(ACTION_HEIGHT_DP));
        actionParams.setMarginStart(dp(ACTION_GAP_DP));
        rowLayout.addView(action, actionParams);

        this.actions.put(row.path(), action);
        this.rows.put(row.path(), row);
        action.setOnClickListener((view) -> ExportQueue.get().enqueue(this.activity, row, this.defaultKey));
        bindAction(action, row);
        return rowLayout;
    }

    private void bindAction(TextView action, DownloadRow row) {
        int progress = ExportQueue.get().progressOf(row.path());
        boolean saved = this.savedNames.contains(row.fileName());
        String label;
        boolean enabled = false;
        if (!MovieExport.isAvailable() || !row.isSupported()) {
            label = UNSUPPORTED;
        } else if (progress == ExportQueue.WAITING) {
            label = WAITING;
        } else if (progress >= 0) {
            label = progress + "%";
        } else if (progress == ExportQueue.FAILED) {
            label = RETRY;
            enabled = true;
        } else if (saved) {
            label = SAVED;
        } else {
            label = SAVE;
            enabled = true;
        }
        action.setText(label);
        action.setEnabled(enabled);
        action.setTextColor(enabled ? ACTION_COLOR : SECONDARY_TEXT_COLOR);
        action.setBackground(enabled ? actionBackground() : null);
        action.setPaddingRelative(dp(ACTION_PADDING_DP), 0, dp(ACTION_PADDING_DP), 0);
    }

    private TextView centeredText(String text) {
        TextView view = new TextView(this.activity);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(PRIMARY_TEXT_COLOR);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private TextView singleLine(String text, float sizeSp, int color) {
        TextView view = new TextView(this.activity);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private View divider() {
        View divider = new View(this.activity);
        divider.setBackgroundColor(DIVIDER_COLOR);
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(DIVIDER_DP)));
        return divider;
    }

    private GradientDrawable sheetBackground() {
        float radius = dpf(CORNER_DP);
        GradientDrawable background = new GradientDrawable();
        background.setColor(SHEET_COLOR);
        background.setCornerRadii(new float[] { radius, radius, radius, radius, 0, 0, 0, 0 });
        return background;
    }

    private Drawable actionBackground() {
        GradientDrawable background = new GradientDrawable();
        background.setColor(ACTION_BACKGROUND_COLOR);
        background.setCornerRadius(dpf(ACTION_CORNER_DP));
        int inset = dp((ACTION_HEIGHT_DP - ACTION_PILL_HEIGHT_DP) / 2);
        return new InsetDrawable(background, 0, inset, 0, inset);
    }

    @SuppressWarnings("deprecation")
    private static int bottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    private int dp(int value) {
        return Math.round(dpf(value));
    }

    private float dpf(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                this.activity.getResources().getDisplayMetrics());
    }

}
