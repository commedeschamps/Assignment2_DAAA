package org.example.algorithms;

import org.example.metrics.PerformanceTracker;


public class InsertionSort {

    private final PerformanceTracker tracker;
    private final boolean useBinarySearch;

    public InsertionSort() {
        this(false);
    }

    public InsertionSort(boolean useBinarySearch) {
        this.tracker = PerformanceTracker.getInstance();
        this.useBinarySearch = useBinarySearch;
    }

    /**
     * Main insertion sort method
     * @param array array to sort
     */
    public void sort(int[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }

        if (array.length <= 1) {
            return; // Already sorted
        }

        tracker.startTiming();

        if (useBinarySearch) {
            binaryInsertionSort(array);
        } else {
            standardInsertionSort(array);
        }

        tracker.stopTiming();
    }

    /**
     * Standard insertion sort with optimizations
     */
    private void standardInsertionSort(int[] array) {
        int n = array.length;

        for (int i = 1; i < n; i++) {
            int key = array[i];
            tracker.incrementArrayAccesses(); // Reading array[i]

            // Optimization: if element is already in place, skip
            tracker.incrementComparisons();
            tracker.incrementArrayAccesses(); // Reading array[i-1]
            if (key >= array[i - 1]) {
                continue;
            }

            int j = i - 1;

            // Shift elements that are greater than key
            while (j >= 0) {
                tracker.incrementComparisons();
                tracker.incrementArrayAccesses(); // Reading array[j]

                if (array[j] <= key) {
                    break;
                }

                array[j + 1] = array[j];
                tracker.incrementArrayAccesses(); // Writing array[j+1]
                tracker.incrementSwaps();
                j--;
            }

            array[j + 1] = key;
            tracker.incrementArrayAccesses(); // Writing key
        }
    }

    /**
     * Insertion sort with binary search for position
     * Reduces comparisons from O(n²) to O(n log n)
     */
    private void binaryInsertionSort(int[] array) {
        int n = array.length;

        for (int i = 1; i < n; i++) {
            int key = array[i];
            tracker.incrementArrayAccesses();

            // Find insertion position using binary search
            int insertPos = binarySearch(array, 0, i, key);

            // Shift elements
            for (int j = i; j > insertPos; j--) {
                array[j] = array[j - 1];
                tracker.incrementArrayAccesses(); // Reading array[j-1]
                tracker.incrementArrayAccesses(); // Writing array[j]
                tracker.incrementSwaps();
            }

            array[insertPos] = key;
            tracker.incrementArrayAccesses();
        }
    }

    /**
     * Binary search for element insertion position
     */
    private int binarySearch(int[] array, int left, int right, int key) {
        while (left < right) {
            int mid = left + (right - left) / 2;
            tracker.incrementComparisons();
            tracker.incrementArrayAccesses(); // Reading array[mid]

            if (array[mid] > key) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }
        return left;
    }

    /**
     * Check if array is sorted for early termination
     */
    private boolean isSorted(int[] array) {
        for (int i = 1; i < array.length; i++) {
            tracker.incrementComparisons();
            tracker.incrementArrayAccesses(); // Reading array[i-1] and array[i]
            tracker.incrementArrayAccesses();

            if (array[i - 1] > array[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Sort with check for already sorted array
     */
    public void sortWithEarlyTermination(int[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }

        if (array.length <= 1) {
            return;
        }

        tracker.startTiming();

        // Check if array is already sorted
        if (isSorted(array)) {
            tracker.stopTiming();
            return;
        }

        if (useBinarySearch) {
            binaryInsertionSort(array);
        } else {
            standardInsertionSort(array);
        }

        tracker.stopTiming();
    }

    /**
     * Utility method for printing array
     */
    public static void printArray(int[] array) {
        for (int value : array) {
            System.out.print(value + " ");
        }
        System.out.println();
    }

    /**
     * Main method for demonstration
     */
    public static void main(String[] args) {
        int[] array = {12, 11, 13, 5, 6};

        System.out.println("Original array:");
        printArray(array);

        InsertionSort sorter = new InsertionSort();
        sorter.sort(array);

        System.out.println("Sorted array:");
        printArray(array);

        System.out.println("Performance metrics:");
        System.out.println(PerformanceTracker.getInstance());
    }
}
