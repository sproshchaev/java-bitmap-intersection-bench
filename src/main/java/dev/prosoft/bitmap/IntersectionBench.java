package dev.prosoft.bitmap;

import java.util.Arrays;
import java.util.BitSet;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.roaringbitmap.RoaringBitmap;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(value = 2, jvmArgsAppend = {"-Xms512m", "-Xmx512m"})
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 4, time = 300, timeUnit = TimeUnit.MILLISECONDS)
public class IntersectionBench {
    public enum Distribution {
        PACKED, SHIFTED, SCATTERED
    }

    @State(Scope.Thread)
    public abstract static class Scenario {
        @Param
        public Distribution distribution;
    }

    public static class Bits extends Scenario {
        private BitSet left;
        private BitSet right;

        @Setup
        public void prepare() {
            Input.Sets sets = Input.generate(distribution);
            left = Input.bitSet(sets.left());
            right = Input.bitSet(sets.right());
        }
    }

    public static class Roaring extends Scenario {
        private RoaringBitmap left;
        private RoaringBitmap right;

        @Setup
        public void prepare() {
            Input.Sets sets = Input.generate(distribution);
            left = Input.roaring(sets.left());
            right = Input.roaring(sets.right());
        }
    }

    public static class Sorted extends Scenario {
        private int[] left;
        private int[] right;

        @Setup
        public void prepare() {
            Input.Sets sets = Input.generate(distribution);
            left = sets.left();
            right = sets.right();
        }
    }

    @Benchmark
    public BitSet bitSet(Bits input) {
        return intersectBits(input.left, input.right);
    }

    @Benchmark
    public RoaringBitmap roaring(Roaring input) {
        return RoaringBitmap.and(input.left, input.right);
    }

    @Benchmark
    public int[] sortedArray(Sorted input) {
        return intersectSorted(input.left, input.right);
    }

    static BitSet intersectBits(BitSet left, BitSet right) {
        BitSet result = (BitSet) left.clone();
        result.and(right);
        return result;
    }

    static int[] intersectSorted(int[] left, int[] right) {
        int[] result = new int[Math.min(left.length, right.length)];
        int a = 0;
        int b = 0;
        int count = 0;
        while (a < left.length && b < right.length) {
            if (left[a] < right[b]) {
                a++;
            } else if (left[a] > right[b]) {
                b++;
            } else {
                result[count++] = left[a++];
                b++;
            }
        }
        return count == result.length ? result : Arrays.copyOf(result, count);
    }
}
