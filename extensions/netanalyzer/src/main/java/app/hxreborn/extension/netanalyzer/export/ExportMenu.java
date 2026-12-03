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
package app.hxreborn.extension.netanalyzer.export;

import java.util.HashMap;
import java.util.Map;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.hxreborn.extension.netanalyzer.host.HostActivity;
import app.hxreborn.extension.netanalyzer.host.HostCallbacks;
import app.hxreborn.extension.netanalyzer.lan.LanScan;
import app.hxreborn.extension.netanalyzer.lan.LiveLanScan;
import app.hxreborn.extension.netanalyzer.ui.DropdownMenu;
import app.hxreborn.extension.netanalyzer.ui.MaterialIcons;
import app.hxreborn.extension.shared.dimensions.Dimensions;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings("unused")
public final class ExportMenu {

    private static final String TAG = "hxNetAnalyzer";

    private static final Map<String, Object> EXPORT_MENUS = new HashMap<>();

    private static final String EXPORT_PING = "ping";

    private static final String EXPORT_TRACEROUTE = "traceroute";

    private static final String EXPORT_LAN = "lan";

    private static final String EXPORT_PORT_SCAN = "portscan";

    private static final String EXPORT_DNS = "dns";

    private static final String EXPORT_WIFI = "wifi";

    private static final String EXPORT_INFORMATION = "information";

    private static final String EXPORT_WHOIS = "whois";

    private static final int TOOLBAR_HEIGHT_DP = 64;

    private static final int ICON_BUTTON_DP = 48;

    private static final int ICON_BUTTON_END_DP = 4;

    private static final String ANCHOR_TAG = "hxExportMenuAnchor";

    private ExportMenu() {
    }

    public static synchronized Object onExportMenu(Class<?> onClickType, String screen) {
        Object proxy = EXPORT_MENUS.get(screen);
        if (proxy == null) {
            proxy = HostCallbacks.create(onClickType, () -> {
                final Activity activity = HostActivity.current();
                final ExportSource source = exportSource(screen);
                if (activity != null && source != null) {
                    showFromHostToolbar(activity, source);
                }
            });
            EXPORT_MENUS.put(screen, proxy);
        }
        return proxy;
    }

    private static ExportSource exportSource(String screen) {
        return switch (screen) {
            case EXPORT_PING -> ProbeExport.ping();
            case EXPORT_TRACEROUTE -> ProbeExport.traceroute();
            case EXPORT_LAN -> {
                final LanScan scan = LiveLanScan.currentScan();
                yield (scan != null) ? new LanExport(scan) : null;
            }
            case EXPORT_PORT_SCAN -> new PortScanExport();
            case EXPORT_DNS -> new DnsExport();
            case EXPORT_WIFI -> new WifiExport();
            case EXPORT_INFORMATION -> new InformationExport();
            case EXPORT_WHOIS -> new WhoisExport();
            default -> {
                Log.e(TAG, "Unknown export " + screen);
                yield null;
            }
        };
    }

    public static void show(Activity activity, View anchor, ExportSource source) {
        final Runnable plainText = () -> ExportDelivery.shareText(activity, source.subject(activity),
                source.text(activity));
        if (!(source instanceof TableExport table)) {
            new DropdownMenu(activity).add("Export", MaterialIcons.SHARE, plainText).show(anchor);
            return;
        }
        final DropdownMenu formats = new DropdownMenu(activity).add("Plain Text", MaterialIcons.TEXT_SNIPPET, plainText)
            .add("CSV File", MaterialIcons.TABLE_CHART,
                    () -> ExportDelivery.shareCsv(activity, source.subject(activity), table.csv(activity)))
            .add("Configure…", MaterialIcons.SETTINGS, () -> ExportConfiguration.show(activity));
        new DropdownMenu(activity).addSubmenu("Export", MaterialIcons.SHARE, () -> formats.show(anchor)).show(anchor);
    }

    private static void showFromHostToolbar(Activity activity, ExportSource source) {
        final ViewGroup content = activity.findViewById(android.R.id.content);
        View anchor = content.findViewWithTag(ANCHOR_TAG);
        if (anchor == null) {
            anchor = new View(activity);
            anchor.setTag(ANCHOR_TAG);
            final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dp(activity, ICON_BUTTON_DP),
                    dp(activity, ICON_BUTTON_DP), Gravity.TOP | Gravity.END);
            params.topMargin = statusBarHeight(content)
                    + (dp(activity, TOOLBAR_HEIGHT_DP) - dp(activity, ICON_BUTTON_DP)) / 2;
            params.setMarginEnd(dp(activity, ICON_BUTTON_END_DP));
            content.addView(anchor, params);
        }
        final View placedAnchor = anchor;
        placedAnchor.post(() -> show(activity, placedAnchor, source));
    }

    @SuppressWarnings("deprecation")
    private static int statusBarHeight(View content) {
        final WindowInsets insets = content.getRootWindowInsets();
        if (insets == null) {
            return 0;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return insets.getSystemWindowInsetTop();
        }
        return insets.getInsets(WindowInsets.Type.statusBars()).top;
    }

    private static int dp(Activity activity, int value) {
        return Dimensions.dp(activity, value);
    }

}
