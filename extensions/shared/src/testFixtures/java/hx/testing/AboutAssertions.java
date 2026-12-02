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
package hx.testing;

import java.util.Collections;
import java.util.List;

import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

public final class AboutAssertions {

    public static final String ABOUT_TITLE = "About";

    public static final String ABOUT_ROW_VERSION = "hx v" + AboutInfoShadow.BUNDLE_VERSION;

    private static final String APP_VERSION_TITLE = "App version";

    private static final String APPLIED_PATCHES_TITLE = "Applied patches";

    private AboutAssertions() {
    }

    public static SwitchState switchState(PatchesMenuScreen menu, String patchName) {
        return SwitchState.of(menu.rows().patchStates().state(patchName));
    }

    public static void assertAboutRowReplacesOldSections(List<String> texts) {
        check(Collections.frequency(texts, ABOUT_ROW_VERSION) == 1, "Expected one About row in " + texts);
        check(Collections.frequency(texts, ABOUT_TITLE) == 1, "Expected no old About section in " + texts);
        check(!texts.contains(APP_VERSION_TITLE), "Expected no old App version row in " + texts);
        check(!texts.contains(APPLIED_PATCHES_TITLE), "Expected no old Applied patches list in " + texts);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

}
