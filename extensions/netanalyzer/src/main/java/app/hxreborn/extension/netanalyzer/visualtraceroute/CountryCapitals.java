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
package app.hxreborn.extension.netanalyzer.visualtraceroute;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class CountryCapitals {

    private static final String ENTRY_SEPARATOR = ";";

    private static final String CODE_SEPARATOR = ":";

    private static final String COORDINATE_SEPARATOR = ",";

    private static final String TABLE = """
            AD:42.50,1.52;AE:24.47,54.37;AF:34.52,69.18;AG:17.12,-61.85;AI:18.22,-63.05;\
            AL:41.32,19.82;AM:40.17,44.50;AO:-8.83,13.23;AQ:0.00,0.00;AR:-34.60,-58.67;\
            AS:-14.27,-170.70;AT:48.20,16.37;AU:-35.28,149.22;AW:12.52,-70.03;AX:60.10,19.95;\
            AZ:40.38,49.87;BA:43.87,18.42;BB:13.10,-59.62;BD:23.72,90.40;BE:50.83,4.33;BF:12.37,-1.52;\
            BG:42.68,23.32;BH:26.23,50.57;BI:-3.37,29.35;BJ:6.48,2.62;BL:17.88,-62.85;BM:32.28,-64.78;\
            BN:4.88,114.93;BO:-16.50,-68.15;BQ:0.00,0.00;BR:-15.78,-47.92;BS:25.08,-77.35;\
            BT:27.48,89.60;BV:0.00,0.00;BW:-24.75,25.92;BY:53.90,27.57;BZ:17.25,-88.77;\
            CA:45.42,-75.70;CC:-12.17,96.83;CD:-4.32,15.30;CF:4.37,18.58;CG:-4.25,15.28;CH:46.95,7.43;\
            CI:6.82,-5.28;CK:-21.20,-159.77;CL:-33.45,-70.67;CM:3.87,11.52;CN:39.92,116.38;\
            CO:4.60,-74.08;CR:9.93,-84.08;CU:23.12,-82.35;CV:14.92,-23.52;CW:12.10,-68.92;\
            CX:-10.42,105.68;CY:35.17,33.37;CZ:50.08,14.47;DE:52.52,13.40;DJ:11.58,43.15;\
            DK:55.67,12.58;DM:15.30,-61.40;DO:18.47,-69.90;DZ:36.75,3.05;EC:-0.22,-78.50;\
            EE:59.43,24.72;EG:30.05,31.25;EH:27.15,-13.20;ER:15.33,38.93;ES:40.40,-3.68;ET:9.03,38.70;\
            EU:50.00,10.00;FI:60.17,24.93;FJ:-18.13,178.42;FK:-51.70,-57.85;FM:6.92,158.15;\
            FO:62.02,-6.77;FR:48.87,2.33;GA:0.38,9.45;GB:51.50,-0.17;GD:12.05,-61.75;GE:41.72,44.78;\
            GF:4.93,-52.33;GG:49.45,-2.53;GH:5.55,-0.22;GI:36.13,-5.35;GL:64.18,-51.75;\
            GM:13.45,-16.57;GN:9.55,-13.70;GP:16.00,-61.73;GQ:3.75,8.78;GR:37.98,23.73;\
            GS:-54.28,-36.50;GT:14.62,-90.52;GU:13.47,144.73;GW:11.85,-15.58;GY:6.80,-58.17;\
            HK:0.00,0.00;HM:0.00,0.00;HN:14.10,-87.22;HR:45.80,16.00;HT:18.53,-72.33;HU:47.50,19.08;\
            ID:-6.17,106.82;IE:53.32,-6.23;IL:31.77,35.23;IM:54.15,-4.48;IN:28.60,77.20;IO:0.00,0.00;\
            IQ:33.33,44.38;IR:35.67,51.42;IS:64.15,-21.95;IT:41.90,12.48;JE:49.18,-2.10;\
            JM:18.00,-76.80;JO:31.95,35.93;JP:35.68,139.75;KE:-1.28,36.82;KG:42.87,74.60;\
            KH:11.55,104.92;KI:1.32,172.97;KM:-11.70,43.23;KN:17.30,-62.72;KP:39.02,125.75;\
            KR:37.55,126.98;KW:29.37,47.97;KY:19.30,-81.38;KZ:51.17,71.42;LA:17.97,102.60;\
            LB:33.87,35.50;LC:14.02,-61.00;LI:47.13,9.52;LK:6.93,79.85;LR:6.30,-10.80;LS:-29.32,27.48;\
            LT:54.68,25.32;LU:49.60,6.12;LV:56.95,24.10;LY:32.88,13.17;MA:34.02,-6.82;MC:43.73,7.42;\
            MD:47.00,28.85;ME:42.43,19.27;MF:18.07,-63.08;MG:-18.92,47.52;MH:7.10,171.38;\
            MK:42.00,21.43;ML:12.65,-8.00;MM:16.80,96.15;MN:47.92,106.92;MO:0.00,0.00;MP:15.20,145.75;\
            MQ:14.60,-61.08;MR:18.12,-16.03;MS:16.70,-62.22;MT:35.88,14.50;MU:-20.15,57.48;\
            MV:4.17,73.50;MW:-13.98,33.78;MX:19.43,-99.13;MY:3.17,101.70;MZ:-25.95,32.58;\
            NA:-22.57,17.08;NC:-22.27,166.45;NE:13.52,2.12;NF:-29.05,167.97;NG:9.08,7.53;\
            NI:12.15,-86.28;NL:52.38,4.90;NO:59.92,10.75;NP:27.72,85.32;NR:-0.54,166.94;\
            NU:-19.02,-169.92;NZ:-41.47,174.85;OM:23.62,58.58;PA:8.97,-79.53;PE:-12.05,-77.05;\
            PF:-17.53,-149.57;PG:-9.50,147.17;PH:14.58,121.00;PK:33.70,73.17;PL:52.25,21.00;\
            PM:46.77,-56.18;PN:-25.07,-130.10;PR:18.47,-66.12;PS:0.00,0.00;PT:38.72,-9.13;\
            PW:7.48,134.63;PY:-25.27,-57.67;QA:25.28,51.53;RE:-20.87,55.47;RO:44.43,26.10;\
            RS:44.83,20.50;RU:55.75,37.58;RW:-1.95,30.07;SA:24.63,46.72;SB:-9.43,159.95;\
            SC:-4.63,55.45;SD:15.60,32.53;SE:59.33,18.05;SG:1.28,103.85;SH:-15.93,-5.73;\
            SI:46.05,14.52;SJ:78.22,15.55;SK:48.15,17.12;SL:8.50,-13.25;SM:43.93,12.42;SN:24.63,46.72;\
            SO:2.07,45.37;SR:5.83,-55.17;SS:4.85,31.62;ST:0.20,6.65;SV:13.70,-89.20;SX:18.02,-63.03;\
            SY:33.50,36.30;SZ:-26.30,31.10;TC:21.47,-71.13;TD:12.10,15.03;TF:0.00,0.00;TG:6.13,1.22;\
            TH:13.75,100.52;TJ:38.58,68.80;TK:0.00,0.00;TL:-8.58,125.60;TM:37.95,58.38;TN:36.80,10.18;\
            TO:-21.13,-175.20;TR:39.93,32.87;TT:10.65,-61.52;TV:-8.50,179.20;TW:25.05,121.50;\
            TZ:-6.80,39.28;UA:50.43,30.52;UG:0.32,32.42;UM:0.00,0.00;US:38.88,-77.03;UY:-34.88,-56.18;\
            UZ:41.33,69.30;VA:41.90,12.45;VC:13.15,-61.23;VE:10.50,-66.93;VG:18.45,-64.62;\
            VI:18.35,-64.93;VN:21.03,105.85;VU:-17.73,168.32;WF:-13.28,-176.18;WS:-13.83,-171.73;\
            YE:15.35,44.20;YT:-12.77,45.22;ZA:-25.70,28.22;ZM:-15.42,28.28;ZW:-17.83,31.05;\
            """;

    private static volatile Map<String, double[]> parsed;

    private CountryCapitals() {
    }

    static double[] of(String countryCode) {
        if (countryCode == null) {
            return null;
        }
        final double[] capital = table().get(countryCode.toUpperCase(Locale.ROOT));
        return (capital != null) ? capital.clone() : null;
    }

    private static Map<String, double[]> table() {
        Map<String, double[]> result = parsed;
        if (result == null) {
            result = new HashMap<>();
            for (String entry : TABLE.split(ENTRY_SEPARATOR)) {
                final String[] codeAndCoordinates = entry.split(CODE_SEPARATOR);
                final String[] coordinates = codeAndCoordinates[1].split(COORDINATE_SEPARATOR);
                result.put(codeAndCoordinates[0],
                        new double[] { Double.parseDouble(coordinates[0]), Double.parseDouble(coordinates[1]) });
            }
            parsed = result;
        }
        return result;
    }

}
