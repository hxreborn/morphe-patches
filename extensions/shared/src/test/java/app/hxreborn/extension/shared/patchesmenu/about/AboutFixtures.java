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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.robolectric.Robolectric;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AboutFixtures {

    static final String BUNDLE = "1.94.0-dev.9";

    static final String STABLE_BUNDLE = "1.94.0";

    static final String APP = "Pepper";

    static final String APP_VERSION = "8.22.05";

    static final String CATALOG = "Show event icons\tShows an icon on every event.\nAMOLED dark theme\tReplaces the dark "
            + "background with pure black.\nDisable analytics\t\nMaterial You accent\tUses the system palette.";

    static final String FAMILY_PATCH_NAMES = "AMOLED dark theme\nDisable analytics\nMaterial You accent\nPatches menu\n"
            + "Show event icons";

    private AboutFixtures() {
    }

    static Activity activity() {
        return Robolectric.buildActivity(Activity.class).setup().get();
    }

    static SettingsStyle style(Activity activity) {
        return new SettingsStyle(activity, false, android.R.color.black, android.R.color.black, android.R.color.black,
                android.R.color.black, android.R.color.black) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

    static SettingsStyle style(Activity activity, boolean dark, int accent) {
        return new SettingsStyle(activity, dark, dark ? Color.BLACK : Color.WHITE, dark ? Color.DKGRAY : Color.LTGRAY,
                Color.GRAY, dark ? Color.WHITE : Color.BLACK, Color.GRAY, accent, Color.GRAY, Typeface.DEFAULT) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

    static FakeAboutHost host(Activity activity, String bundleVersion, String... applied) {
        return new FakeAboutHost(activity, style(activity), new HashSet<>(Arrays.asList(applied)), bundleVersion);
    }

    static AboutInfoValues facts(String support, String target, boolean updateCheckEnabled) {
        return new AboutInfoValues(APP, support, target, CATALOG, "Pepper", "Shared", FAMILY_PATCH_NAMES,
                updateCheckEnabled);
    }

    static AboutContent content(FakeAboutHost host, String support, String target, boolean updateCheckEnabled) {
        return AboutContent.of(host, facts(support, target, updateCheckEnabled), APP_VERSION);
    }

    static List<String> visibleTexts(View root) {
        List<String> texts = new ArrayList<>();
        collect(root, texts, true);
        return texts;
    }

    static View clickableWithText(View root, String text) {
        TextView label = findText(root, text);
        View view = label;
        while (view != null && !view.isClickable()) {
            view = (view.getParent() instanceof View) ? (View) view.getParent() : null;
        }
        return view;
    }

    static TextView findText(View root, String text) {
        if (root instanceof TextView && text.contentEquals(((TextView) root).getText())) {
            return (TextView) root;
        }
        if (root instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    static View withDescription(View root, String description) {
        if (description.contentEquals((root.getContentDescription() != null) ? root.getContentDescription() : "")) {
            return root;
        }
        if (root instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = withDescription(group.getChildAt(index), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void collect(View view, List<String> texts, boolean visible) {
        boolean shown = visible && view.getVisibility() == View.VISIBLE;
        if (shown && view instanceof TextView text) {
            texts.add(text.getText().toString());
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collect(group.getChildAt(index), texts, shown);
            }
        }
    }

}
