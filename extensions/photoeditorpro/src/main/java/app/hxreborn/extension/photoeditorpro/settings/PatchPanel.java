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
package app.hxreborn.extension.photoeditorpro.settings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.Setting;

import app.hxreborn.extension.photoeditorpro.BuildConfig;
import app.hxreborn.extension.photoeditorpro.PatchSettings;
import app.hxreborn.extension.photoeditorpro.trace.HttpStatus;
import app.hxreborn.extension.photoeditorpro.trace.RequestLog;
import app.hxreborn.extension.shared.ActivityCallbacksAdapter;
import app.hxreborn.extension.shared.Dimensions;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PatchPanel extends PatchesSettingsDialogBase {

    public static final int FG = Color.parseColor("#FFFFFF");
    public static final int DIM = Color.parseColor("#8E8E93");
    public static final int NEUTRAL = Color.parseColor("#2C2C30");
    public static final int SURFACE = Color.parseColor("#1E1E22");
    public static final int MUTED = Color.parseColor("#6E6E73");

    static final int ACCENT = Color.parseColor("#FA2A80");
    static final int HAIRLINE = Color.parseColor("#26262A");
    static final int OK = Color.parseColor("#7EE787");
    static final int PENDING = Color.parseColor("#E3B341");
    static final int FAILED = Color.parseColor("#FF7B72");

    private static final String TITLE = "hxreborn patches";

    private static final String BUNDLE_VERSION = BuildConfig.BUNDLE_VERSION;

    private static final int BG = PatchesSettingsStyle.PAGE;

    private static final int CARD_BG = Color.parseColor("#17171A");

    private static final float TITLE_SP = 17f;

    private static final float SUMMARY_SP = 14f;

    private static final float HEADER_SP = 15f;

    private static final int ROW_HEIGHT_DP = 73;

    private static final int SIDE_PAD_DP = 25;

    private static final float CHEVRON_SP = 20f;

    private static final int CHEVRON_MARGIN_DP = 8;

    private static final int CARD_RADIUS_DP = 14;

    private static final int CHIP_RADIUS_DP = 8;

    private static final int CHIP_PAD_H_DP = 8;

    private static final int CHIP_PAD_V_DP = 3;

    private static final float CHIP_SP = 12f;

    private static final float DISABLED_ALPHA = 0.38f;

    private static final String ICON_PREFIX = "hx_photoeditorpro_ic_";

    private static final String ICON_HIDE_ADS = ICON_PREFIX + "ad_off";

    private static final String ICON_UNLOCK_PREMIUM = ICON_PREFIX + "premium";

    private static final String ICON_HIDE_SHARE = ICON_PREFIX + "share";

    private static final String ICON_SHOW_AI_PROGRESS = ICON_PREFIX + "progress";

    private static final String ICON_INSPECT_AI_REQUESTS = ICON_PREFIX + "bug";

    private static final String ICON_OVERLAY_POSITION = ICON_PREFIX + "overlay";

    private static final String ICON_OVERLAY_LINGER = ICON_PREFIX + "timer";

    private static final String ICON_AI_REQUESTS = ICON_PREFIX + "requests";

    private static final String ICON_SPOOF_SIGNATURE = ICON_PREFIX + "signature";

    private static final String ICON_SPOOF_IOS_PLATFORM = ICON_PREFIX + "ios";

    private static final String ICON_DISABLE_PUSH = ICON_PREFIX + "push_off";

    private static final String ICON_SPEED_UP_AI_TOOLS = ICON_PREFIX + "speed";

    private static final String ICON_APP_VERSION = ICON_PREFIX + "info";

    private static final String ICON_PATCH_BUNDLE = ICON_PREFIX + "bundle";

    private static final int CONTENT_INSET_DP = 16;

    private static final int CONTENT_BOTTOM_PAD_DP = 24;

    private static final String GENERAL = "General";

    private static final String AI_TOOLS = "AI tools";

    private static final String DIAGNOSTICS = "Diagnostics";

    private static final String TRACE_ROW_TITLE = "AI requests";

    private static final Set<String> INSTALLED = new HashSet<>();

    private static final String SPOOF_SIGNATURE_KEY = "pep_spoof_signature";

    private static final String SPOOF_IOS_PLATFORM_KEY = "pep_spoof_ios_platform";

    private static final String DISABLE_PUSH_KEY = "pep_disable_push";

    private static final String SPEED_UP_AI_TOOLS_KEY = "pep_speed_up_ai_tools";

    private static final String[][] APPLIED = {
            { DISABLE_PUSH_KEY, ICON_DISABLE_PUSH, disablePushNotificationsName(),
                    disablePushNotificationsDescription() },
            { PatchSettings.HIDE_ADS.key, ICON_HIDE_ADS, hideAdsName(), hideAdsDescription() },
            { PatchSettings.HIDE_SHARE.key, ICON_HIDE_SHARE, hideShareOptionsName(), hideShareOptionsDescription() },
            { PatchSettings.LOG_ENDPOINTS.key, ICON_INSPECT_AI_REQUESTS, traceAiRequestsName(),
                    traceAiRequestsDescription() },
            { PatchSettings.SHOW_AI_PROGRESS.key, ICON_SHOW_AI_PROGRESS, showAiProgressName(),
                    showAiProgressDescription() },
            { SPEED_UP_AI_TOOLS_KEY, ICON_SPEED_UP_AI_TOOLS, speedUpAiToolsName(), speedUpAiToolsDescription() },
            { SPOOF_IOS_PLATFORM_KEY, ICON_SPOOF_IOS_PLATFORM, "Spoof iOS platform",
                    "Sends the AI requests as the iOS app, which the server accepts without a Play Integrity "
                            + "token." },
            { SPOOF_SIGNATURE_KEY, ICON_SPOOF_SIGNATURE, "Spoof signature",
                    "Spoofs the original app signature and disables the pairip client-side license check." },
            { PatchSettings.UNLOCK_PREMIUM.key, ICON_UNLOCK_PREMIUM, unlockPremiumName(),
                    unlockPremiumDescription() }, };

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    private static final Set<String> HTTP_METHODS = Set.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS",
            "TRACE", "CONNECT");

    private static final float EQUAL_CONTRAST_LUMINANCE = (float) (Math.sqrt(1.05 * 0.05) - 0.05);

    private static final List<Entry> ENTRIES = List.of(
            new Entry(PatchSettings.HIDE_ADS, GENERAL, ICON_HIDE_ADS, hideAdsName(), hideAdsDescription()),
            new Entry(PatchSettings.UNLOCK_PREMIUM, GENERAL, ICON_UNLOCK_PREMIUM, unlockPremiumName(),
                    unlockPremiumDescription()),
            new Entry(PatchSettings.HIDE_SHARE, GENERAL, ICON_HIDE_SHARE, hideShareOptionsName(),
                    hideShareOptionsDescription()),
            new Entry(PatchSettings.SHOW_AI_PROGRESS, AI_TOOLS, ICON_SHOW_AI_PROGRESS, showAiProgressName(),
                    showAiProgressDescription()),
            new Entry(PatchSettings.LOG_ENDPOINTS, DIAGNOSTICS, ICON_INSPECT_AI_REQUESTS, traceAiRequestsName(),
                    traceAiRequestsDescription()),
            new Entry(PatchSettings.OVERLAY_POSITION, DIAGNOSTICS, ICON_OVERLAY_POSITION, "Live overlay position",
                    "Sets where the live network request list sits on the screen.", PatchSettings.LOG_ENDPOINTS),
            new Entry(PatchSettings.OVERLAY_LINGER, DIAGNOSTICS, ICON_OVERLAY_LINGER, "Live overlay hold time",
                    "Sets the delay before the overlay disappears.", PatchSettings.LOG_ENDPOINTS));

    private final Activity activity;

    private final PatchesSettingsStyle style;

    private final PatchesSettingsRows rows;

    private final ScrollView scroll;

    private PatchPanel(Activity activity) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        this.style = new PatchesSettingsStyle(activity);
        this.rows = new PatchesSettingsRows(activity, this.style);
        this.scroll = new ScrollView(activity);
    }

    public static String traceAiRequestsDescription() {
        return null;
    }

    public static String traceAiRequestsName() {
        return null;
    }

    public static String showAiProgressName() {
        return null;
    }

    public static String showAiProgressDescription() {
        return null;
    }

    public static String hideShareOptionsDescription() {
        return null;
    }

    public static String hideShareOptionsName() {
        return null;
    }

    public static String hideAdsDescription() {
        return null;
    }

    public static String hideAdsName() {
        return null;
    }

    public static String unlockPremiumDescription() {
        return null;
    }

    public static String unlockPremiumName() {
        return null;
    }

    public static String speedUpAiToolsName() {
        return null;
    }

    public static String speedUpAiToolsDescription() {
        return null;
    }

    public static String disablePushNotificationsName() {
        return null;
    }

    public static String disablePushNotificationsDescription() {
        return null;
    }

    static boolean installed(Setting<?> setting) {
        return INSTALLED.contains(setting.key);
    }

    static boolean installed(String key) {
        return INSTALLED.contains(key);
    }

    public static void markInstalled(String key) {
        INSTALLED.add(key);
    }

    public static int dp(Context c, float v) {
        return Dimensions.dp(c, v);
    }

    @SuppressWarnings("deprecation")
    static int topInset(WindowInsets insets) {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ? insets.getInsets(WindowInsets.Type.systemBars()).top
                : insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    public static int bottomInset(WindowInsets insets) {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                ? insets.getInsets(WindowInsets.Type.systemBars()).bottom : insets.getSystemWindowInsetBottom();
    }

    private static void fitSystemBars(View root) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, topInset(insets), 0, bottomInset(insets));
            return insets;
        });
    }

    public static void attach(Activity activity) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ListView list = findListView(activity.findViewById(android.R.id.content));
                if (list == null) {
                    Log.w(TITLE, "attach: no ListView found in " + activity.getClass().getName());
                    return;
                }
                ViewGroup parent = (ViewGroup) list.getParent();
                if (parent == null) {
                    Log.w(TITLE, "attach: ListView has no parent in " + activity.getClass().getName());
                    return;
                }
                if (TITLE.equals(parent.getTag())) {
                    return;
                }
                stackAbove(activity, list, buildEntry(activity));
            } catch (Exception ex) {
                Log.e(TITLE, "attach failed", ex);
            }
        });
    }

    public static void install(Application application) {
        application.registerActivityLifecycleCallbacks(new ActivityCallbacksAdapter() {
            @Override
            public void onActivityCreated(Activity activity, Bundle bundle) {
                if (activity.getClass().getName().endsWith(".SettingActivity")) {
                    attach(activity);
                }
            }
        });
    }

    private static ListView findListView(View view) {
        if (view == null) {
            return null;
        }
        if (view instanceof ListView listView) {
            return listView;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                ListView found = findListView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View buildEntry(Activity activity) {
        LinearLayout row = flatRow(activity);
        row.addView(labels(activity, TITLE, "Applied with Morphe"));
        row.addView(versionBadge(activity));
        row.addView(chevron(activity));
        row.setContentDescription(TITLE + ", bundle " + BUNDLE_VERSION);
        row.setOnClickListener((v) -> show(activity));
        return row;
    }

    private static View chevron(Activity activity) {
        TextView chevron = new TextView(activity);
        chevron.setText("›");
        chevron.setTextColor(DIM);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, CHEVRON_SP);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(activity, CHEVRON_MARGIN_DP);
        chevron.setLayoutParams(params);
        return chevron;
    }

    private static View versionBadge(Activity activity) {
        TextView badge = new TextView(activity);
        badge.setText(BUNDLE_VERSION);
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setPadding(dp(activity, 8), dp(activity, 3), dp(activity, 8), dp(activity, 4));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(ACCENT);
        pill.setCornerRadius(dp(activity, 10));
        badge.setBackground(pill);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(activity, 12);
        badge.setLayoutParams(params);
        return badge;
    }

    public static void show(Activity activity) {
        new PatchPanel(activity).display();
    }

    @SuppressWarnings("deprecation")
    private void display() {
        Dialog dialog = dialog();
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll.setFillViewport(true);
        refreshContent(this.scroll);
        View screen = createScreen(this.style.appBar(TITLE, dialog::dismiss), this.scroll);
        screen.setBackgroundColor(BG);
        fitSystemBars(screen);
        dialog.setContentView(screen);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(BG));
            window.setStatusBarColor(BG);
            window.setNavigationBarColor(BG);
        }
        dialog.show();
    }

    @Override
    protected View createContent() {
        LinearLayout content = new LinearLayout(this.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = dp(this.activity, CONTENT_INSET_DP);
        content.setPaddingRelative(inset, 0, inset, dp(this.activity, CONTENT_BOTTOM_PAD_DP));
        addSettings(content);
        addAbout(content);
        addAppliedPatches(content);
        return content;
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        MaterialDialogStyle.apply(confirmation, this.style);
    }

    private void addSettings(LinearLayout content) {
        List<Runnable> dependants = new ArrayList<>();
        Runnable syncDependants = () -> {
            for (Runnable dependant : dependants) {
                dependant.run();
            }
        };

        String previous = null;
        LinearLayout card = null;
        for (Entry entry : ENTRIES) {
            if (!installed(entry.setting)) {
                continue;
            }
            if (!entry.category.equals(previous)) {
                card = this.rows.card();
                content.addView(this.rows.sectionHeader(entry.category));
                content.addView(card);
                previous = entry.category;
            }
            int index = card.getChildCount();
            if (entry.setting instanceof BooleanSetting setting) {
                addBooleanRow(card, entry, setting, syncDependants);
            } else {
                addChoiceRow(card, entry);
            }
            View row = card.getChildAt(index);
            if (entry.parent != null) {
                dependants.add(() -> setRowEnabled(row, entry.parent.get()));
            }
        }
        syncDependants.run();

        if (installed(PatchSettings.SHOW_AI_PROGRESS) || installed(PatchSettings.LOG_ENDPOINTS)) {
            this.rows.pageRow(card, ICON_AI_REQUESTS, TRACE_ROW_TITLE, RequestLog.summary(),
                    () -> RequestLog.show(this.activity));
        }
    }

    private void addAbout(LinearLayout content) {
        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, ICON_APP_VERSION, ICON_PATCH_BUNDLE, BUNDLE_VERSION);
        content.addView(this.rows.sectionHeader("About"));
        content.addView(about);
    }

    private void addAppliedPatches(LinearLayout content) {
        LinearLayout applied = this.rows.card();
        for (String[] patch : APPLIED) {
            if (installed(patch[0])) {
                this.rows.patchRow(applied, patch[1], patch[2], patch[3]);
            }
        }
        if (applied.getChildCount() > 0) {
            content.addView(this.rows.sectionHeader("Applied patches"));
            content.addView(applied);
        }
    }

    private static void stackAbove(Activity activity, ListView list, View row) {
        ViewGroup parent = (ViewGroup) list.getParent();
        if (parent == null) {
            return;
        }
        int index = parent.indexOfChild(list);
        ViewGroup.LayoutParams original = list.getLayoutParams();
        parent.removeViewAt(index);

        LinearLayout holder = new LinearLayout(activity);
        holder.setOrientation(LinearLayout.VERTICAL);
        holder.setTag(TITLE);
        holder.addView(sectionHeader(activity, "Patches"));
        holder.addView(divider(activity));
        holder.addView(row,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, ROW_HEIGHT_DP)));
        holder.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        parent.addView(holder, index, original);
    }

    private static View toolbar(Activity activity, Dialog dialog, String heading) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(BG);
        bar.setPadding(dp(activity, 10), dp(activity, 14), dp(activity, SIDE_PAD_DP), dp(activity, 14));

        TextView back = new TextView(activity);
        back.setText("‹");
        back.setTextColor(FG);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        back.setGravity(Gravity.CENTER);
        back.setBackground(ripple(activity));
        int size = dp(activity, 48);
        back.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        back.setOnClickListener((v) -> dialog.dismiss());
        bar.addView(back);

        TextView title = new TextView(activity);
        title.setText(heading);
        title.setTextColor(FG);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(activity, 12);
        title.setLayoutParams(params);
        bar.addView(title);

        return bar;
    }

    private static TextView title(Activity activity, String text) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextColor(FG);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP);
        return view;
    }

    private static TextView summary(Activity activity, String text) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextColor(DIM);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, SUMMARY_SP);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(activity, 5);
        view.setLayoutParams(params);
        return view;
    }

    private static View sectionHeader(Activity activity, String text) {
        TextView header = new TextView(activity);
        header.setText(text.toUpperCase(Locale.getDefault()));
        header.setTextColor(DIM);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADER_SP);
        header.setPadding(dp(activity, SIDE_PAD_DP), dp(activity, 26), dp(activity, SIDE_PAD_DP), dp(activity, 14));
        return header;
    }

    private static View divider(Activity activity) {
        View line = new View(activity);
        line.setBackgroundColor(HAIRLINE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(activity, 0.5f)));
        params.leftMargin = dp(activity, 14);
        line.setLayoutParams(params);
        return line;
    }

    private static LinearLayout flatRow(Activity activity) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(ripple(activity));
        row.setPadding(dp(activity, SIDE_PAD_DP), 0, dp(activity, SIDE_PAD_DP), 0);
        row.setMinimumHeight(dp(activity, ROW_HEIGHT_DP));
        return row;
    }

    private static LinearLayout labels(Activity activity, String titleText, String summaryText) {
        LinearLayout block = new LinearLayout(activity);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        block.addView(title(activity, titleText));
        if (!summaryText.isEmpty()) {
            block.addView(summary(activity, summaryText));
        }
        return block;
    }

    private void addBooleanRow(LinearLayout card, Entry entry, BooleanSetting setting, Runnable onChange) {
        this.rows.switchRow(card, entry.icon, entry.title, entry.summary, setting.get(),
                setting(setting.key, RestartPolicy.LIVE, setting::get), (checked) -> {
                    setting.save(checked);
                    onChange.run();
                });
    }

    @SuppressWarnings({ "unchecked", "DataFlowIssue" })
    private void addChoiceRow(LinearLayout card, Entry entry) {
        EnumSetting<Enum<?>> setting = (EnumSetting<Enum<?>>) entry.setting;
        Enum<?>[] choices = setting.get().getDeclaringClass().getEnumConstants();
        String[] items = new String[choices.length];
        for (int i = 0; i < choices.length; i++) {
            items[i] = choices[i].toString();
        }
        int index = card.getChildCount();
        this.rows.choiceRow(card, entry.icon, entry.title, entry.summary, setting.get().toString(),
                setting(setting.key, RestartPolicy.LIVE, setting::get),
                (restart) -> showChoices(entry.title, items, (dialog, which) -> {
                    setting.save(choices[which]);
                    LinearLayout row = (LinearLayout) card.getChildAt(index);
                    ((TextView) row.getChildAt(row.getChildCount() - 1)).setText(items[which]);
                    restart.changed();
                }));
    }

    private void showChoices(String title, String[] items, DialogInterface.OnClickListener onPick) {
        AlertDialog dialog = new AlertDialog.Builder(this.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(title)
            .setItems(items, onPick)
            .show();
        styleConfirmation(dialog);
    }

    private static void setRowEnabled(View row, boolean enabled) {
        row.setEnabled(enabled);
        row.setAlpha((enabled) ? 1f : DISABLED_ALPHA);
    }

    public static LinearLayout logBody(Activity activity) {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 24));
        return body;
    }

    public static TextView logLine(Activity activity, String text, int colour) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextColor(colour);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setLineSpacing(dp(activity, 4), 1f);
        return view;
    }

    public static int statusColour(int code) {
        if (code == HttpStatus.NONE) {
            return NEUTRAL;
        }
        if (HttpStatus.isSuccess(code)) {
            return OK;
        }
        return (HttpStatus.isPending(code)) ? PENDING : FAILED;
    }

    public static Drawable card(Context context) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(CARD_BG);
        shape.setCornerRadius(dp(context, CARD_RADIUS_DP));
        return shape;
    }

    public static View chip(Context context, String text, int background) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(chipTextColour(background));
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, CHIP_SP);
        view.setPadding(dp(context, CHIP_PAD_H_DP), dp(context, CHIP_PAD_V_DP), dp(context, CHIP_PAD_H_DP),
                dp(context, CHIP_PAD_V_DP));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(background);
        pill.setCornerRadius(dp(context, CHIP_RADIUS_DP));
        view.setBackground(pill);
        return view;
    }

    public static int chipTextColour(int background) {
        return (luminance(background) > EQUAL_CONTRAST_LUMINANCE) ? BG : FG;
    }

    private static float luminance(int colour) {
        return 0.2126f * linear(Color.red(colour)) + 0.7152f * linear(Color.green(colour))
                + 0.0722f * linear(Color.blue(colour));
    }

    private static float linear(int channel) {
        float value = channel / 255f;
        return (value < 0.03928f) ? value / 12.92f : (float) Math.pow((value + 0.055f) / 1.055f, 2.4);
    }

    public static boolean isHttpMethod(String method) {
        return HTTP_METHODS.contains(method.toUpperCase(Locale.US));
    }

    public static int methodColour(String method) {
        return (SAFE_METHODS.contains(method.toUpperCase(Locale.US))) ? NEUTRAL : ACCENT;
    }

    @SuppressWarnings({ "deprecation", "SameParameterValue" })
    public static void showLog(Activity activity, String heading, View body) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        fitSystemBars(root);
        root.addView(toolbar(activity, dialog, heading));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(BG));
            window.setStatusBarColor(BG);
            window.setNavigationBarColor(BG);
        }
        dialog.show();
    }

    public static Drawable ripple(Context context) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        Drawable drawable = (value.resourceId != 0) ? context.getDrawable(value.resourceId) : null;
        return (drawable != null) ? drawable : new ColorDrawable(Color.TRANSPARENT);
    }

    private static final class Entry {

        final Setting<?> setting;

        final String category;

        final String icon;

        final String title;

        final String summary;

        final BooleanSetting parent;

        Entry(Setting<?> setting, String category, String icon, String title, String summary) {
            this(setting, category, icon, title, summary, null);
        }

        Entry(Setting<?> setting, String category, String icon, String title, String summary, BooleanSetting parent) {
            this.setting = setting;
            this.category = category;
            this.icon = icon;
            this.title = title;
            this.summary = summary;
            this.parent = parent;
        }

    }

}
