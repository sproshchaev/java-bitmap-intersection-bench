package dev.prosoft.bitmap;

import java.util.BitSet;
import org.roaringbitmap.RoaringBitmap;

final class Input {
    static final int SIZE = 65_536;
    static final int OVERLAP = SIZE / 2;
    static final int UNION = 2 * SIZE - OVERLAP;
    private static final int SHIFT = (1 << 26) - (2 << 16);
    private static final int BLOCK = 64;

    private Input() {
    }

    static Sets generate(IntersectionBench.Distribution distribution) {
        int[] left = new int[SIZE];
        int[] right = new int[SIZE];
        int[] expected = new int[OVERLAP];
        int leftIndex = 0;
        int rightIndex = 0;
        int sharedIndex = 0;

        for (int position = 0; position < UNION; position++) {
            int id = switch (distribution) {
                case PACKED -> position;
                case SHIFTED -> SHIFT + position;
                case SCATTERED -> (int) ((long) position * (SHIFT + UNION - 1)
                        / (UNION - 1));
            };
            switch (position / BLOCK % 3) {
                case 0 -> {
                    left[leftIndex++] = id;
                    right[rightIndex++] = id;
                    expected[sharedIndex++] = id;
                }
                case 1 -> left[leftIndex++] = id;
                case 2 -> right[rightIndex++] = id;
            }
        }
        return new Sets(left, right, expected);
    }

    static BitSet bitSet(int[] ids) {
        BitSet bits = new BitSet(ids.length == 0 ? 0 : ids[ids.length - 1] + 1);
        for (int id : ids) {
            bits.set(id);
        }
        return bits;
    }

    static RoaringBitmap roaring(int[] ids) {
        RoaringBitmap bitmap = RoaringBitmap.bitmapOf(ids);
        bitmap.runOptimize();
        bitmap.trim();
        return bitmap;
    }

    record Sets(int[] left, int[] right, int[] expected) {
    }
}
