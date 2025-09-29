package org.example;

import org.example.algorithms.InsertionSort;
import org.example.algorithms.SelectionSort;
import org.example.metrics.PerformanceTracker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the main App class
 */
public class AppTest {

    @Test
    @DisplayName("Test App main method runs without errors")
    void testAppMainMethod() {
        // Test that main method doesn't throw exceptions
        assertDoesNotThrow(() -> App.main(new String[]{}));
    }

    @Test
    @DisplayName("Test sorting algorithms integration")
    void testSortingAlgorithmsIntegration() {
        // Test basic functionality of both algorithms
        int[] testData = {5, 2, 8, 1, 9};
        int[] expected = {1, 2, 5, 8, 9};

        // Test Insertion Sort
        int[] array1 = testData.clone();
        InsertionSort insertionSort = new InsertionSort();
        insertionSort.sort(array1);
        assertArrayEquals(expected, array1, "Insertion sort should work correctly");

        // Test Selection Sort
        int[] array2 = testData.clone();
        SelectionSort selectionSort = new SelectionSort();
        selectionSort.sort(array2);
        assertArrayEquals(expected, array2, "Selection sort should work correctly");
    }

    @Test
    @DisplayName("Test performance tracker integration")
    void testPerformanceTrackerIntegration() {
        PerformanceTracker tracker = PerformanceTracker.getInstance();
        tracker.reset();

        int[] array = {3, 1, 4, 1, 5};
        InsertionSort sorter = new InsertionSort();
        sorter.sort(array);

        // Verify metrics are collected
        assertTrue(tracker.getComparisons() > 0, "Should track comparisons");
        assertTrue(tracker.getArrayAccesses() > 0, "Should track array accesses");
        assertTrue(tracker.getExecutionTimeNanos() >= 0, "Should track execution time");
    }

    @Test
    @DisplayName("Test benchmark runner initialization")
    void testBenchmarkRunnerInitialization() {
        // Test that BenchmarkRunner can be instantiated and help works
        assertDoesNotThrow(() -> {
            // This should not throw an exception when no args provided
            new BenchmarkRunner();
        });
    }
}
