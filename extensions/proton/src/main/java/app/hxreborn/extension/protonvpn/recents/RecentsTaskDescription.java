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
package app.hxreborn.extension.protonvpn.recents;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;

/**
 * Restores the Recents (Overview) task-switcher label and icon for ProtonVPN.
 *
 * <p>ProtonVPN's custom-app-icon ("stealth icon") feature moved {@code android:label}
 * and {@code android:icon} from the real launcher activity onto a set of
 * {@code activity-alias} entries (one per disguise), while the real activity
 * ({@code .redesign.app.ui.MainActivity}) that Recents actually looks up is left
 * disabled and without its own label or icon. The result is a Recents card with
 * no app name and no icon.
 *
 * <p>This class replicates the app's own "which alias is currently enabled" lookup
 * against {@link PackageManager} and applies a matching {@link ActivityManager.TaskDescription}
 * to the running task, so Recents shows the same label/icon as whichever disguise is
 * currently active &mdash; without touching the app's own icon-switching logic.
 *
 * <p>Two code paths cover the app's full {@code minSdk} 26 range. API 33+ uses
 * {@code TaskDescription.Builder#setIcon(int)}, which Android documents as the version that
 * correctly composites adaptive icons (foreground + background layers) when given a resource id.
 * Every earlier API level (26-32) instead renders the icon's {@link Drawable} onto a canvas itself
 * and passes the resulting flat {@link Bitmap} to the older {@code TaskDescription(label, Bitmap)}
 * constructor. This is deliberate: the API 28 {@code TaskDescription(String, int)} constructor
 * looks like it should work the same way, but it does not inflate adaptive-icon XML
 * ({@code mipmap-anydpi-v26}) before handing the resource id to Recents, which is what produced a
 * blank/garbled icon and a misplaced label on Android 9-12L. Rendering the drawable ourselves
 * sidesteps that entirely, on every pre-33 API level.
 */
@SuppressWarnings("unused")
public final class RecentsTaskDescription {

    private static final String LOG_TAG = "hxProton";

    private static final String ALIAS_PACKAGE_PREFIX = "ch.protonvpn.android.";

    private static final class IconAlias {
        final String component;
        final String iconName;
        final String labelName;

        IconAlias(String component, String iconName, String labelName) {
            this.component = component;
            this.iconName = iconName;
            this.labelName = labelName;
        }
    }

    // Order (and the resource names) mirror ch.protonvpn.android.ui.settings.AppIconManager's
    // CustomAppIconData entries and the activity-alias declarations in AndroidManifest.xml.
    // The first entry also doubles as the fallback when no alias is explicitly enabled yet
    // (a fresh install that never opened the icon picker).
    private static final IconAlias[] ALIASES = {
        new IconAlias("RoutingActivity", "ic_launcher", "app_name"),
        new IconAlias("RoutingDark", "ic_launcher_dark", "app_name"),
        new IconAlias("RoutingRetro", "ic_launcher_retro", "app_name"),
        new IconAlias("RoutingWeather", "ic_launcher_weather", "app_icon_name_weather"),
        new IconAlias("RoutingNotes", "ic_launcher_notes", "app_icon_name_notes"),
        new IconAlias("RoutingCalculator", "ic_launcher_calculator", "app_icon_name_calculator"),
    };

    private RecentsTaskDescription() {

    }

    public static boolean isPatched() {
        return false;
    }

    @SuppressLint("DiscouragedApi")
    public static void apply(Activity activity) {
        if (!isPatched()) {
            return;
        }

        try {
            applyInternal(activity);
        } catch (RuntimeException ex) {
            // Best-effort: a missing resource or PackageManager hiccup should never crash
            // the host activity, it should just leave Recents as-is.
            Log.w(LOG_TAG, "Failed to set the Recents task description", ex);
        }
    }

    private static void applyInternal(Activity activity) {
        final PackageManager packageManager = activity.getPackageManager();
        final String packageName = activity.getPackageName();

        final IconAlias active = currentAlias(packageManager, packageName);

        final Resources resources = activity.getResources();
        final int labelId = resources.getIdentifier(active.labelName, "string", packageName);
        final int iconId = resources.getIdentifier(active.iconName, "mipmap", packageName);
        if (labelId == 0 || iconId == 0) {
            return;
        }

        final String label = activity.getString(labelId);

        // ActivityManager.TaskDescription.Builder was only added in API 33 (Tiramisu);
        // referencing it on API 28-32 throws NoClassDefFoundError (an Error, not a
        // RuntimeException, so it would not be caught by apply()'s catch block).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setTaskDescription(
                new ActivityManager.TaskDescription.Builder()
                    .setLabel(label)
                    .setIcon(iconId)
                    .build()
            );
            return;
        }

        // API 26-32: render the real Drawable (which correctly composites adaptive-icon
        // layers) onto a canvas ourselves, instead of handing Android a raw resource id.
        final Drawable drawable = activity.getDrawable(iconId);
        if (drawable == null) {
            return;
        }

        //noinspection deprecation
        activity.setTaskDescription(
            new ActivityManager.TaskDescription(label, drawableToBitmap(activity, drawable))
        );
    }

    /** Mirrors AppIconManager.getCurrentIconData(): first explicitly-enabled alias wins. */
    private static IconAlias currentAlias(PackageManager packageManager, String packageName) {
        for (IconAlias alias : ALIASES) {
            final ComponentName component = new ComponentName(packageName, ALIAS_PACKAGE_PREFIX + alias.component);
            final int state;
            try {
                state = packageManager.getComponentEnabledSetting(component);
            } catch (IllegalArgumentException ex) {
                continue;
            }
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return alias;
            }
        }
        return ALIASES[0];
    }

    /**
     * Renders {@code drawable} onto a flat, square {@link Bitmap} sized to what Recents
     * actually expects for a task icon ({@link ActivityManager#getLauncherLargeIconSize()}).
     *
     * <p>This is what makes adaptive icons (foreground + background layers, declared as
     * {@code mipmap-anydpi-v26} XML) work here: {@code Activity.getDrawable(int)} inflates
     * that XML into a real {@code AdaptiveIconDrawable}, which draws its layers correctly when
     * asked to, same as the system launcher does. Using the drawable's own intrinsic size
     * instead of the launcher's expected icon size was the other half of the bug report: a
     * mismatched bitmap size is what made the label render in the wrong place on the task card.
     */
    private static Bitmap drawableToBitmap(Activity activity, Drawable drawable) {
        int size = 0;
        final ActivityManager activityManager =
            (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            size = activityManager.getLauncherLargeIconSize();
        }
        if (size <= 0) {
            size = Math.max(Math.max(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight()), 1);
        }

        final Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, size, size);
        drawable.draw(canvas);
        return bitmap;
    }

}
