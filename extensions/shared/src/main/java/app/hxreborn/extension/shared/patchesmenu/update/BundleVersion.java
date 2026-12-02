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

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class BundleVersion implements Comparable<BundleVersion> {

    private static final Pattern PATTERN = Pattern.compile(
            "^(\\d{1,9})\\.(\\d{1,9})\\.(\\d{1,9})(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?(?:\\+[0-9A-Za-z.-]+)?$");

    private static final String PRE_RELEASE_SEPARATOR = "\\.";

    private static final String DEV_CHANNEL = "dev";

    private static final String MAIN_CHANNEL = "main";

    private final String text;

    private final int major;

    private final int minor;

    private final int patch;

    private final String[] preRelease;

    private BundleVersion(String text, int major, int minor, int patch, String[] preRelease) {
        this.text = text;
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.preRelease = preRelease;
    }

    static BundleVersion parse(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = PATTERN.matcher(text);
        if (!matcher.matches()) {
            return null;
        }
        String suffix = matcher.group(4);
        String[] preRelease = (suffix != null) ? suffix.split(PRE_RELEASE_SEPARATOR) : null;
        return new BundleVersion(text, Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3)), preRelease);
    }

    boolean isPreRelease() {
        return this.preRelease != null;
    }

    boolean isSameRelease(BundleVersion other) {
        return this.major == other.major && this.minor == other.minor && this.patch == other.patch;
    }

    String channel() {
        return (this.preRelease != null) ? DEV_CHANNEL : MAIN_CHANNEL;
    }

    @Override
    public int compareTo(BundleVersion other) {
        if (this.major != other.major) {
            return Integer.compare(this.major, other.major);
        }
        if (this.minor != other.minor) {
            return Integer.compare(this.minor, other.minor);
        }
        if (this.patch != other.patch) {
            return Integer.compare(this.patch, other.patch);
        }
        if (this.preRelease == null || other.preRelease == null) {
            return Boolean.compare(this.preRelease == null, other.preRelease == null);
        }
        return comparePreRelease(this.preRelease, other.preRelease);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BundleVersion && compareTo((BundleVersion) other) == 0;
    }

    @Override
    public int hashCode() {
        return this.major * 31 * 31 + this.minor * 31 + this.patch;
    }

    @Override
    public String toString() {
        return this.text;
    }

    private static int comparePreRelease(String[] left, String[] right) {
        int shared = Math.min(left.length, right.length);
        for (int index = 0; index < shared; index++) {
            int order = compareIdentifier(left[index], right[index]);
            if (order != 0) {
                return order;
            }
        }
        return Integer.compare(left.length, right.length);
    }

    private static int compareIdentifier(String left, String right) {
        boolean leftNumeric = isNumeric(left);
        boolean rightNumeric = isNumeric(right);
        if (leftNumeric && rightNumeric) {
            String leftDigits = stripLeadingZeros(left);
            String rightDigits = stripLeadingZeros(right);
            if (leftDigits.length() != rightDigits.length()) {
                return Integer.compare(leftDigits.length(), rightDigits.length());
            }
            return Integer.signum(leftDigits.compareTo(rightDigits));
        }
        if (leftNumeric != rightNumeric) {
            return leftNumeric ? -1 : 1;
        }
        return Integer.signum(left.compareTo(right));
    }

    private static boolean isNumeric(String identifier) {
        for (int index = 0; index < identifier.length(); index++) {
            if (!Character.isDigit(identifier.charAt(index))) {
                return false;
            }
        }
        return true;
    }

    private static String stripLeadingZeros(String digits) {
        int start = 0;
        while (start < digits.length() - 1 && digits.charAt(start) == '0') {
            start++;
        }
        return digits.substring(start);
    }

}
