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
package app.hxreborn.extension.protonvpn.country.map.world;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

public final class WorldShapes {

    private static final String TRANSLATE = "translate(";

    private WorldShapes() {

    }

    public static List<CountryShape> read(InputStream svg) throws IOException, XmlPullParserException {
        final XmlPullParser parser = Xml.newPullParser();
        parser.setInput(svg, null);
        final List<CountryShape> shapes = new ArrayList<>();
        final Deque<float[]> origins = new ArrayDeque<>();
        origins.push(new float[2]);
        for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT; event = parser.next()) {
            if (event == XmlPullParser.START_TAG) {
                if (parser.getDepth() == 1) {
                    requireKnownSize(parser);
                }
                origins.push(translate(origins.element(), parser.getAttributeValue(null, "transform")));
                final String path = parser.getAttributeValue(null, "d");
                if (path != null) {
                    shapes.add(new CountryShape(unproject(new OutlineReader(path).read(), origins.element())));
                }
            } else if (event == XmlPullParser.END_TAG) {
                origins.pop();
            }
        }
        return shapes;
    }

    private static void requireKnownSize(XmlPullParser parser) {
        if (!Float.toString(RobinsonProjection.WIDTH).equals(parser.getAttributeValue(null, "width"))
                || !Integer.toString((int) RobinsonProjection.HEIGHT)
                    .equals(parser.getAttributeValue(null, "height"))) {
            throw new IllegalArgumentException("Unsupported map size");
        }
    }

    private static float[] translate(float[] origin, String transform) {
        if (transform == null) {
            return origin;
        }
        if (!transform.startsWith(TRANSLATE)) {
            throw new IllegalArgumentException("Unsupported map transform");
        }
        final String[] offsets = transform.substring(TRANSLATE.length(), transform.length() - 1).trim().split("[ ,]+");
        final float y = (offsets.length > 1) ? Float.parseFloat(offsets[1]) : 0f;
        return new float[] { origin[0] + Float.parseFloat(offsets[0]), origin[1] + y };
    }

    private static List<float[]> unproject(List<float[]> outlines, float[] origin) {
        for (float[] outline : outlines) {
            for (int index = 0; index < outline.length; index += 2) {
                final float latitude = RobinsonProjection.latitude(outline[index + 1] + origin[1]);
                outline[index] = RobinsonProjection.longitude(outline[index] + origin[0], latitude);
                outline[index + 1] = latitude;
            }
        }
        return outlines;
    }

}
