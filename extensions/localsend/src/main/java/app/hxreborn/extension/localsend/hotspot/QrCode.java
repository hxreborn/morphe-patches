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
package app.hxreborn.extension.localsend.hotspot;

import java.nio.charset.Charset;
import java.util.Arrays;

final class QrCode {

    private static final int MAX_VERSION = 10;

    private static final int[] ERROR_CODEWORDS_PER_BLOCK = { 0, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26 };

    private static final int[] BLOCK_COUNT = { 0, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5 };

    private static final int ERROR_LEVEL_MEDIUM_FORMAT_BITS = 0;

    private static final int BYTE_MODE_INDICATOR = 0x4;

    private static final int[] PAD_BYTES = { 0xEC, 0x11 };

    private static final int GF_POLYNOMIAL = 0x11D;

    private static final int FORMAT_POLYNOMIAL = 0x537;

    private static final int FORMAT_MASK = 0x5412;

    private static final int VERSION_POLYNOMIAL = 0x1F25;

    private final int version;

    private final int size;

    private final boolean[][] modules;

    private final boolean[][] reserved;

    private QrCode(int version, byte[] dataCodewords) {
        this.version = version;
        this.size = version * 4 + 17;
        this.modules = new boolean[this.size][this.size];
        this.reserved = new boolean[this.size][this.size];
        drawFunctionPatterns();
        drawCodewords(withErrorCorrection(dataCodewords));
        applyMask();
    }

    static boolean[][] encode(String text) {
        byte[] bytes = text.getBytes(Charset.forName("UTF-8"));
        for (int version = 1; version <= MAX_VERSION; version++) {
            int lengthBits = (version < 10) ? 8 : 16;
            int capacityBits = dataCodewordCount(version) * 8;
            if (4 + lengthBits + bytes.length * 8 <= capacityBits) {
                return new QrCode(version, dataCodewords(bytes, lengthBits, capacityBits)).modules;
            }
        }
        throw new IllegalArgumentException("Text does not fit in a version " + MAX_VERSION + " QR code");
    }

    private static byte[] dataCodewords(byte[] bytes, int lengthBits, int capacityBits) {
        BitBuffer bits = new BitBuffer();
        bits.append(BYTE_MODE_INDICATOR, 4);
        bits.append(bytes.length, lengthBits);
        for (byte value : bytes) {
            bits.append(value & 0xFF, 8);
        }
        bits.append(0, Math.min(4, capacityBits - bits.length()));
        bits.append(0, (8 - bits.length() % 8) % 8);
        for (int pad = 0; bits.length() < capacityBits; pad ^= 1) {
            bits.append(PAD_BYTES[pad], 8);
        }
        return bits.toBytes();
    }

    private static int rawModuleCount(int version) {
        int result = (16 * version + 128) * version + 64;
        if (version >= 2) {
            int alignments = version / 7 + 2;
            result -= (25 * alignments - 10) * alignments - 55;
            if (version >= 7) {
                result -= 36;
            }
        }
        return result;
    }

    private static int dataCodewordCount(int version) {
        return rawModuleCount(version) / 8 - ERROR_CODEWORDS_PER_BLOCK[version] * BLOCK_COUNT[version];
    }

    private byte[] withErrorCorrection(byte[] data) {
        int blockCount = BLOCK_COUNT[this.version];
        int errorLength = ERROR_CODEWORDS_PER_BLOCK[this.version];
        int rawCodewords = rawModuleCount(this.version) / 8;
        int shortBlockCount = blockCount - rawCodewords % blockCount;
        int shortBlockLength = rawCodewords / blockCount;
        byte[] divisor = reedSolomonDivisor(errorLength);
        byte[][] blocks = new byte[blockCount][];
        int offset = 0;
        for (int index = 0; index < blockCount; index++) {
            int dataLength = shortBlockLength - errorLength + ((index < shortBlockCount) ? 0 : 1);
            byte[] block = Arrays.copyOf(Arrays.copyOfRange(data, offset, offset + dataLength), shortBlockLength + 1);
            byte[] error = reedSolomonRemainder(Arrays.copyOfRange(data, offset, offset + dataLength), divisor);
            System.arraycopy(error, 0, block, block.length - errorLength, errorLength);
            blocks[index] = block;
            offset += dataLength;
        }
        byte[] result = new byte[rawCodewords];
        int written = 0;
        for (int column = 0; column < blocks[0].length; column++) {
            for (int row = 0; row < blocks.length; row++) {
                if (column != shortBlockLength - errorLength || row >= shortBlockCount) {
                    result[written++] = blocks[row][column];
                }
            }
        }
        return result;
    }

    private static byte[] reedSolomonDivisor(int degree) {
        byte[] result = new byte[degree];
        result[degree - 1] = 1;
        int root = 1;
        for (int index = 0; index < degree; index++) {
            for (int term = 0; term < degree; term++) {
                result[term] = (byte) multiply(result[term] & 0xFF, root);
                if (term + 1 < degree) {
                    result[term] ^= result[term + 1];
                }
            }
            root = multiply(root, 0x02);
        }
        return result;
    }

    private static byte[] reedSolomonRemainder(byte[] data, byte[] divisor) {
        byte[] result = new byte[divisor.length];
        for (byte value : data) {
            int factor = (value ^ result[0]) & 0xFF;
            System.arraycopy(result, 1, result, 0, result.length - 1);
            result[result.length - 1] = 0;
            for (int index = 0; index < result.length; index++) {
                result[index] ^= (byte) multiply(divisor[index] & 0xFF, factor);
            }
        }
        return result;
    }

    private static int multiply(int x, int y) {
        int product = 0;
        for (int bit = 7; bit >= 0; bit--) {
            product = (product << 1) ^ ((product >>> 7) * GF_POLYNOMIAL);
            product ^= ((y >>> bit) & 1) * x;
        }
        return product;
    }

    private void drawFunctionPatterns() {
        for (int index = 0; index < this.size; index++) {
            setFunction(6, index, index % 2 == 0);
            setFunction(index, 6, index % 2 == 0);
        }
        drawFinder(3, 3);
        drawFinder(this.size - 4, 3);
        drawFinder(3, this.size - 4);
        int[] positions = alignmentPositions();
        for (int row = 0; row < positions.length; row++) {
            for (int column = 0; column < positions.length; column++) {
                boolean finderCorner = row == 0 && column == 0 || row == 0 && column == positions.length - 1
                        || row == positions.length - 1 && column == 0;
                if (!finderCorner) {
                    drawAlignment(positions[column], positions[row]);
                }
            }
        }
        drawFormatBits();
        drawVersion();
    }

    private int[] alignmentPositions() {
        if (this.version == 1) {
            return new int[0];
        }
        int count = this.version / 7 + 2;
        int step = (this.version * 4 + count * 2 + 1) / (count * 2 - 2) * 2;
        int[] result = new int[count];
        result[0] = 6;
        for (int index = count - 1, position = this.size - 7; index >= 1; index--, position -= step) {
            result[index] = position;
        }
        return result;
    }

    private void drawFinder(int centerX, int centerY) {
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                int distance = Math.max(Math.abs(dx), Math.abs(dy));
                int x = centerX + dx;
                int y = centerY + dy;
                if (x >= 0 && x < this.size && y >= 0 && y < this.size) {
                    setFunction(x, y, distance != 2 && distance != 4);
                }
            }
        }
    }

    private void drawAlignment(int centerX, int centerY) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                setFunction(centerX + dx, centerY + dy, Math.max(Math.abs(dx), Math.abs(dy)) != 1);
            }
        }
    }

    private void drawFormatBits() {
        int data = ERROR_LEVEL_MEDIUM_FORMAT_BITS << 3;
        int remainder = data;
        for (int index = 0; index < 10; index++) {
            remainder = (remainder << 1) ^ ((remainder >>> 9) * FORMAT_POLYNOMIAL);
        }
        int bits = (data << 10 | remainder) ^ FORMAT_MASK;
        for (int index = 0; index <= 5; index++) {
            setFunction(8, index, bit(bits, index));
        }
        setFunction(8, 7, bit(bits, 6));
        setFunction(8, 8, bit(bits, 7));
        setFunction(7, 8, bit(bits, 8));
        for (int index = 9; index < 15; index++) {
            setFunction(14 - index, 8, bit(bits, index));
        }
        for (int index = 0; index < 8; index++) {
            setFunction(this.size - 1 - index, 8, bit(bits, index));
        }
        for (int index = 8; index < 15; index++) {
            setFunction(8, this.size - 15 + index, bit(bits, index));
        }
        setFunction(8, this.size - 8, true);
    }

    private void drawVersion() {
        if (this.version < 7) {
            return;
        }
        int remainder = this.version;
        for (int index = 0; index < 12; index++) {
            remainder = (remainder << 1) ^ ((remainder >>> 11) * VERSION_POLYNOMIAL);
        }
        int bits = this.version << 12 | remainder;
        for (int index = 0; index < 18; index++) {
            int a = this.size - 11 + index % 3;
            int b = index / 3;
            setFunction(a, b, bit(bits, index));
            setFunction(b, a, bit(bits, index));
        }
    }

    private static boolean bit(int value, int index) {
        return ((value >>> index) & 1) != 0;
    }

    private void setFunction(int x, int y, boolean dark) {
        this.modules[y][x] = dark;
        this.reserved[y][x] = true;
    }

    private void drawCodewords(byte[] codewords) {
        int bitIndex = 0;
        for (int right = this.size - 1; right >= 1; right -= 2) {
            if (right == 6) {
                right = 5;
            }
            for (int vertical = 0; vertical < this.size; vertical++) {
                for (int offset = 0; offset < 2; offset++) {
                    int x = right - offset;
                    boolean upward = ((right + 1) & 2) == 0;
                    int y = upward ? this.size - 1 - vertical : vertical;
                    if (!this.reserved[y][x] && bitIndex < codewords.length * 8) {
                        this.modules[y][x] = bit(codewords[bitIndex >>> 3], 7 - (bitIndex & 7));
                        bitIndex++;
                    }
                }
            }
        }
    }

    private void applyMask() {
        for (int y = 0; y < this.size; y++) {
            for (int x = 0; x < this.size; x++) {
                if (!this.reserved[y][x] && (x + y) % 2 == 0) {
                    this.modules[y][x] = !this.modules[y][x];
                }
            }
        }
    }

}
