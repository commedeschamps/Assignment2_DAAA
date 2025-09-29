package org.example.algorithms;

import org.example.metrics.PerformanceTracker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for SelectionSort
 */
class SelectionSortTest {

    private SelectionSort standardSort;
    private SelectionSort bidirectionalSort;
    private PerformanceTracker tracker;

    @BeforeEach
    void setUp() {
        standardSort = new SelectionSort(false);
        bidirectionalSort = new SelectionSort(true);
        tracker = PerformanceTracker.getInstance();
        tracker.reset();
    }

    @Test
    @DisplayName("Test with empty array")
    void testEmptyArray() {
        int[] array = {};
        standardSort.sort(array);
        assertEquals(0, array.length);
    }

    @Test
    @DisplayName("Test with null array")
    void testNullArray() {
        assertThrows(IllegalArgumentException.class, () -> standardSort.sort(null));
    }

    @Test
    @DisplayName("Test with single element")
    void testSingleElement() {
        int[] array = {42};
        int[] expected = {42};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with two elements")
    void testTwoElements() {
        int[] array = {8, 3};
        int[] expected = {3, 8};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with already sorted array")
    void testAlreadySorted() {
        int[] array = {1, 2, 3, 4, 5};
        int[] expected = {1, 2, 3, 4, 5};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with reverse sorted array")
    void testReverseSorted() {
        int[] array = {5, 4, 3, 2, 1};
        int[] expected = {1, 2, 3, 4, 5};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with duplicate elements")
    void testDuplicates() {
        int[] array = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3};
        int[] expected = {1, 1, 2, 3, 3, 4, 5, 5, 6, 9};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with all same elements")
    void testAllSameElements() {
        int[] array = {7, 7, 7, 7, 7};
        int[] expected = {7, 7, 7, 7, 7};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with negative numbers")
    void testNegativeNumbers() {
        int[] array = {-3, -1, -4, -1, -5};
        int[] expected = {-5, -4, -3, -1, -1};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test with mixed positive and negative numbers")
    void testMixedNumbers() {
        int[] array = {-2, 5, -8, 3, 0, -1, 4};
        int[] expected = {-8, -2, -1, 0, 3, 4, 5};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 50, 100, 500})
    @DisplayName("Test with random arrays of different sizes")
    void testRandomArrays(int size) {
        Random random = new Random(42);
        int[] array = new int[size];

        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(1000) - 500;
        }

        int[] expected = Arrays.copyOf(array, array.length);
        Arrays.sort(expected);

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Compare standard vs bidirectional selection sort")
    void testStandardVsBidirectional() {
        int[] array1 = {64, 25, 12, 22, 11};
        int[] array2 = Arrays.copyOf(array1, array1.length);
        int[] expected = {11, 12, 22, 25, 64};

        standardSort.sort(array1);
        bidirectionalSort.sort(array2);

        assertArrayEquals(expected, array1);
        assertArrayEquals(expected, array2);
        assertArrayEquals(array1, array2);
    }

    @Test
    @DisplayName("Test early termination on sorted array")
    void testEarlyTermination() {
        int[] array = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};

        tracker.reset();
        standardSort.sortWithEarlyTermination(array);

        assertArrayEquals(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, array);

        // Selection sort always performs minimal swaps
        assertEquals(0, tracker.getSwaps(), "No swaps should occur for sorted array");
    }

    @Test
    @DisplayName("Test bidirectional selection sort performance")
    void testBidirectionalPerformance() {
        int[] array = {10, 9, 8, 7, 6, 5, 4, 3, 2, 1};

        tracker.reset();
        bidirectionalSort.sort(array);

        assertArrayEquals(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, array);

        // Bidirectional sort should be more efficient
        long bidirectionalSwaps = tracker.getSwaps();

        // Compare with standard approach
        int[] array2 = {10, 9, 8, 7, 6, 5, 4, 3, 2, 1};
        tracker.reset();
        standardSort.sort(array2);
        long standardSwaps = tracker.getSwaps();

        // Bidirectional can be more efficient for some cases
        assertTrue(bidirectionalSwaps <= standardSwaps * 1.5,
            "Bidirectional sort should not be significantly worse than standard");
    }

    @Test
    @DisplayName("Test selection sort instability")
    void testInstability() {
        // Selection sort is not a stable sort
        // Check correctness with duplicate elements
        int[] array = {3, 2, 3, 1, 3, 2};
        int[] expected = {1, 2, 2, 3, 3, 3};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test boundary values")
    void testBoundaryValues() {
        int[] array = {Integer.MAX_VALUE, Integer.MIN_VALUE, 0, -1, 1};
        int[] expected = {Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE};

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }

    @Test
    @DisplayName("Test performance metrics collection")
    void testPerformanceMetrics() {
        int[] array = {5, 2, 8, 1, 9};

        tracker.reset();
        standardSort.sort(array);

        assertTrue(tracker.getComparisons() > 0, "Comparisons should be recorded");
        assertTrue(tracker.getArrayAccesses() > 0, "Array accesses should be recorded");
        assertTrue(tracker.getExecutionTimeNanos() > 0, "Execution time should be recorded");

        // Selection sort performs O(n²) comparisons even in best case
        assertTrue(tracker.getComparisons() >= (array.length * (array.length - 1)) / 2,
            "Selection sort should perform at least n(n-1)/2 comparisons");
    }

    @Test
    @DisplayName("Test minimal number of swaps")
    void testMinimalSwaps() {
        int[] array = {3, 1, 2};

        tracker.reset();
        standardSort.sort(array);

        // Selection sort performs at most n-1 swaps
        assertTrue(tracker.getSwaps() <= array.length - 1,
            "Selection sort should perform at most n-1 swaps");
    }

    @Test
    @DisplayName("Test with large arrays")
    void testLargeArray() {
        int size = 1000;
        int[] array = new int[size];
        Random random = new Random(123);

        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(size);
        }

        int[] expected = Arrays.copyOf(array, array.length);
        Arrays.sort(expected);

        standardSort.sort(array);
        assertArrayEquals(expected, array);
    }
}
