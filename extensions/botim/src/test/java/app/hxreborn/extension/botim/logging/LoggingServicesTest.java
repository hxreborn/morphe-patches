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
package app.hxreborn.extension.botim.logging;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = ServiceNames.class)
public final class LoggingServicesTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void servicesAreDisabledByDefault() {
        assertTrue(LoggingServices.areDisabled(this.context));
    }

    @Test
    public void switchingOffEnablesEveryService() {
        assertTrue(LoggingServices.setDisabled(this.context, false));

        assertFalse(LoggingServices.areDisabled(this.context));
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(ServiceNames.FIRST));
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(ServiceNames.SECOND));
    }

    @Test
    public void switchingBackOnReturnsToTheManifestState() {
        LoggingServices.setDisabled(this.context, false);

        assertTrue(LoggingServices.setDisabled(this.context, true));

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, state(ServiceNames.FIRST));
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, state(ServiceNames.SECOND));
    }

    private int state(String className) {
        return this.context.getPackageManager().getComponentEnabledSetting(new ComponentName(this.context, className));
    }

}
