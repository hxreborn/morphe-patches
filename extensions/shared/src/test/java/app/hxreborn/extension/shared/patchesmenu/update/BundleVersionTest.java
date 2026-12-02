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

package app.hxreborn.extension.shared.patchesmenu.update;

import org.junit.Assert;
import org.junit.Test;

public class BundleVersionTest {

    @Test
    public void devBuildsOrderByNumericIdentifier() {
        Assert.assertTrue(version("1.95.0-dev.9").compareTo(version("1.95.0-dev.18")) < 0);
        Assert.assertTrue(version("1.95.0-dev.18").compareTo(version("1.95.0-dev.9")) > 0);
    }

    @Test
    public void stableOrdersAfterItsPreReleases() {
        Assert.assertTrue(version("1.95.0-dev.18").compareTo(version("1.95.0")) < 0);
        Assert.assertTrue(version("1.95.0").compareTo(version("1.95.0-dev.18")) > 0);
    }

    @Test
    public void nextMinorOrdersAfterPreviousStable() {
        Assert.assertTrue(version("1.94.0").compareTo(version("1.95.0-dev.1")) < 0);
        Assert.assertTrue(version("1.9.0").compareTo(version("1.10.0")) < 0);
        Assert.assertTrue(version("2.0.0").compareTo(version("1.99.99")) > 0);
    }

    @Test
    public void equalVersionsCompareEqual() {
        Assert.assertEquals(0, version("1.95.0-dev.18").compareTo(version("1.95.0-dev.18")));
        Assert.assertEquals(version("1.95.0"), version("1.95.0+build5"));
    }

    @Test
    public void numericIdentifierOrdersBeforeAlphanumeric() {
        Assert.assertTrue(version("1.0.0-1").compareTo(version("1.0.0-alpha")) < 0);
        Assert.assertTrue(version("1.0.0-alpha").compareTo(version("1.0.0-alpha.1")) < 0);
    }

    @Test
    public void preReleaseVersionUsesTheDevChannel() {
        Assert.assertEquals("dev", version("1.95.0-dev.18").channel());
    }

    @Test
    public void stableVersionUsesTheMainChannel() {
        Assert.assertEquals("main", version("1.95.0").channel());
    }

    @Test
    public void textWithoutSemverIsRejected() {
        Assert.assertNull(BundleVersion.parse(null));
        Assert.assertNull(BundleVersion.parse(""));
        Assert.assertNull(BundleVersion.parse("unknown"));
        Assert.assertNull(BundleVersion.parse("1.95"));
        Assert.assertNull(BundleVersion.parse("v1.95.0"));
        Assert.assertNull(BundleVersion.parse("<!DOCTYPE html>"));
        Assert.assertNull(BundleVersion.parse("1.95.0-"));
        Assert.assertNull(BundleVersion.parse("12345678901.0.0"));
    }

    private static BundleVersion version(String text) {
        BundleVersion version = BundleVersion.parse(text);
        Assert.assertNotNull(text, version);
        return version;
    }

}
