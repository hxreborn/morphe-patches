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
package app.hxreborn.extension.bereal.location;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.location.Location;
import app.hxreborn.extension.bereal.PatchSettings;
import app.morphe.extension.shared.Utils;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class CustomLocationTest {

    private static final HostLocation ORIGINAL = new HostLocation(2.17, 41.38);

    @Before
    public void chooseParis() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchSettings.CUSTOM_LOCATION.save(true);
        PatchSettings.LOCATION_LATITUDE.save("48.8566");
        PatchSettings.LOCATION_LONGITUDE.save("2.3522");
    }

    @After
    public void restoreDefaults() {
        PatchSettings.CUSTOM_LOCATION.save(false);
        PatchSettings.LOCATION_LATITUDE.save("");
        PatchSettings.LOCATION_LONGITUDE.save("");
    }

    @Test
    public void buildsTheHostLocationWithLongitudeFirst() {
        final HostLocation sent = (HostLocation) CustomLocation.location(ORIGINAL, HostLocation.class);

        assertEquals(2.3522, sent.longitude, 0);
        assertEquals(48.8566, sent.latitude, 0);
    }

    @Test
    public void sendsTheOriginalLocationWhenTheSettingIsOff() {
        // given
        PatchSettings.CUSTOM_LOCATION.save(false);

        // when
        final Object sent = CustomLocation.location(ORIGINAL, HostLocation.class);

        // then
        assertSame(ORIGINAL, sent);
    }

    @Test
    public void sendsTheOriginalLocationForInvalidCoordinates() {
        // given
        PatchSettings.LOCATION_LATITUDE.save("91");

        // when
        final Object sent = CustomLocation.location(ORIGINAL, HostLocation.class);

        // then
        assertSame(ORIGINAL, sent);
    }

    @Test
    public void sendsTheOriginalLocationWhenTheTypeHasNoCoordinateConstructor() {
        final Object sent = CustomLocation.location(ORIGINAL, String.class);

        assertSame(ORIGINAL, sent);
    }

    @Test
    public void reportsTheChosenPlaceAsTheDeviceLocation() {
        final FusedLocationProviderClient client = (FusedLocationProviderClient) CustomLocation
            .locationClient(new DeviceClient());

        final Location location = (Location) client.getCurrentLocation(102, null).getResult();

        assertEquals(48.8566, location.getLatitude(), 0);
        assertEquals(2.3522, location.getLongitude(), 0);
    }

    @Test
    public void reportsTheDeviceLocationWhenTheSettingIsOff() {
        // given
        PatchSettings.CUSTOM_LOCATION.save(false);
        final FusedLocationProviderClient client = (FusedLocationProviderClient) CustomLocation
            .locationClient(new DeviceClient());

        // when
        final Object location = client.getLastLocation().getResult();

        // then
        assertSame(DeviceClient.LOCATION, location);
    }

    private static final class DeviceClient implements FusedLocationProviderClient {

        private static final Location LOCATION = new Location("fused");

        @Override
        public Task getCurrentLocation(int priority, Object cancellationToken) {
            return Tasks.forResult(LOCATION);
        }

        @Override
        public Task getLastLocation() {
            return Tasks.forResult(LOCATION);
        }

        @Override
        public Task getLocationAvailability() {
            return Tasks.forResult(null);
        }

    }

    private static final class HostLocation {

        private final double longitude;

        private final double latitude;

        private HostLocation(double longitude, double latitude) {
            this.longitude = longitude;
            this.latitude = latitude;
        }

    }

}
