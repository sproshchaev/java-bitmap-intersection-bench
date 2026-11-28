package dev.prosoft.bitmap;

import java.util.Arrays;
import org.openjdk.jol.info.GraphLayout;
import org.roaringbitmap.RoaringBitmap;

public final class Report {
    private Report() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Use verify or memory");
        }
        switch (args[0]) {
            case "verify" -> verify();
            case "memory" -> memory();
            default -> throw new IllegalArgumentException("Use verify or memory");
        }
    }

    private static void verify() {
        for (var distribution : IntersectionBench.Distribution.values()) {
            var input = Input.generate(distribution);
            verifyIntersection(input.left(), input.right(), input.expected());
            System.out.printf("%s left=%d right=%d intersection=%d max=%d%n",
                    distribution, input.left().length, input.right().length,
                    input.expected().length, input.right()[input.right().length - 1]);
        }
        verifyIntersection(new int[0], new int[]{1}, new int[0]);
        verifyIntersection(new int[]{1, 7}, new int[]{2, 8}, new int[0]);
        verifyIntersection(new int[]{1, 7, 20}, new int[]{7, 20}, new int[]{7, 20});
        verifyIntersection(new int[]{2, 9}, new int[]{2, 9}, new int[]{2, 9});
        System.out.println("Four edge cases passed");
    }

    private static void verifyIntersection(int[] left, int[] right, int[] expected) {
        checkEqual(expected, IntersectionBench.intersectSorted(left, right));
        checkEqual(expected, IntersectionBench.intersectBits(
                Input.bitSet(left), Input.bitSet(right)).stream().toArray());
        checkEqual(expected, RoaringBitmap.and(
                Input.roaring(left), Input.roaring(right)).toArray());
    }

    private static void checkEqual(int[] expected, int[] actual) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("Intersection differs: expected " + expected.length
                    + " values, got " + actual.length);
        }
    }

    private static void memory() {
        System.out.println("distribution,left_bitset_bytes,left_roaring_bytes,left_array_bytes");
        for (var distribution : IntersectionBench.Distribution.values()) {
            int[] ids = Input.generate(distribution).left();
            System.out.printf("%s,%d,%d,%d%n", distribution,
                    bytes(Input.bitSet(ids)), bytes(Input.roaring(ids)), bytes(ids));
        }
    }

    private static long bytes(Object root) {
        return GraphLayout.parseInstance(root).totalSize();
    }
}
