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

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.patchesmenu.about.AboutInfo;

@Implements(AboutInfo.class)
@SuppressWarnings("unused")
public final class AboutInfoShadow {

    public static final String APP_NAME = "Test app";

    public static final String BUNDLE_VERSION = "1.0.0";

    public static final String TARGET_VERSION = "1.0";

    private static final String SUPPORTED = "SUPPORTED";

    private static final String SHARED_SCOPE = "Shared";

    private AboutInfoShadow() {
    }

    @Implementation
    public static String appName() {
        return APP_NAME;
    }

    @Implementation
    public static String bundleVersion() {
        return BUNDLE_VERSION;
    }

    @Implementation
    public static String supportState() {
        return SUPPORTED;
    }

    @Implementation
    public static String targetVersion() {
        return TARGET_VERSION;
    }

    @Implementation
    public static String catalog() {
        return "";
    }

    @Implementation
    public static String changelogScopes() {
        return APP_NAME;
    }

    @Implementation
    public static String familyScopes() {
        return SHARED_SCOPE;
    }

    @Implementation
    public static String familyPatchNames() {
        return "";
    }

    @Implementation
    public static boolean updateCheckEnabled() {
        return false;
    }

}
