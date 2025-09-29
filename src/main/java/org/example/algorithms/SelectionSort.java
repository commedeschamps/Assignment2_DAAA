package org.example.algorithms;

import org.example.metrics.PerformanceTracker;

/**
 * Optimized implementation of selection sort
 * Includes optimizations with early termination and bidirectional search
 */
public class SelectionSort {

    private final PerformanceTracker tracker;
    private final boolean useBidirectional;

    public SelectionSort() {
        this(false);
    }

    public SelectionSort(boolean useBidirectional) {
        this.tracker = PerformanceTracker.getInstance();
        this.useBidirectional = useBidirectional;
    }

    /**
     * Main selection sort method
     * @param array array to sort
     */
    public void sort(int[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }

        if (array.length <= 1) {
            return;
        }

        tracker.startTiming();

        if (useBidirectional) {
            bidirectionalSelectionSort(array);
        } else {
            standardSelectionSort(array);
        }

        tracker.stopTiming();
    }

    /**
     * Standard selection sort with optimizations
     */
    private void standardSelectionSort(int[] array) {
        int n = array.length;

        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            tracker.incrementArrayAccesses(); // Reading array[i]

            // Find minimum element in remaining part
            for (int j = i + 1; j < n; j++) {
                tracker.incrementComparisons();
                tracker.incrementArrayAccesses(); // Reading array[j]
                tracker.incrementArrayAccesses(); // Reading array[minIndex]

                if (array[j] < array[minIndex]) {
                    minIndex = j;
                }
            }

            // Swap elements only if necessary (fixed condition)
            if (minIndex != i) {
                swap(array, i, minIndex);
            }
        }
    }

    /**
     * Bidirectional selection sort
     * Simultaneously searches for minimum and maximum
     */
    private void bidirectionalSelectionSort(int[] array) {
        int n = array.length;
        int left = 0;
        int right = n - 1;

        while (left < right) {
            int minIndex = left;
            int maxIndex = right;

            tracker.incrementArrayAccesses(); // Reading array[left]
            tracker.incrementArrayAccesses(); // Reading array[right]

            // Find minimum and maximum simultaneously
            for (int i = left; i <= right; i++) {
                tracker.incrementArrayAccesses(); // Reading array[i]

                // Check for minimum
                tracker.incrementComparisons();
                tracker.incrementArrayAccesses(); // Reading array[minIndex]
                if (array[i] < array[minIndex]) {
                    minIndex = i;
                }

                // Check for maximum
                tracker.incrementComparisons();
                tracker.incrementArrayAccesses(); // Reading array[maxIndex]
                if (array[i] > array[maxIndex]) {
                    maxIndex = i;
                }
            }

            // Swap minimum element
            if (minIndex != left) {
                swap(array, left, minIndex);
            }

            // Adjust maximum index if it was at left position
            if (maxIndex == left) {
                maxIndex = minIndex;
            }

            // Swap maximum element
            if (maxIndex != right) {
                swap(array, right, maxIndex);
            }

            left++;
            right--;

            // Optimization: check for completion of sorting
            if (left < right && isRangeSorted(array, left, right)) {
                break;
            }
        }
    }

    /**
     * Check if range is sorted
     */
    private boolean isRangeSorted(int[] array, int start, int end) {
        for (int i = start + 1; i <= end; i++) {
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
     * Swap elements with metrics tracking
     */
    private void swap(int[] array, int i, int j) {
        if (i != j) {
            tracker.incrementArrayAccesses(); // Reading array[i]
            tracker.incrementArrayAccesses(); // Reading array[j]
            tracker.incrementArrayAccesses(); // Writing array[i]
            tracker.incrementArrayAccesses(); // Writing array[j]
            tracker.incrementSwaps();

            int temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }

    /**
     * Check complete array sortedness
     */
    private boolean isSorted(int[] array) {
        for (int i = 1; i < array.length; i++) {
            tracker.incrementComparisons();
            tracker.incrementArrayAccesses();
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

        if (useBidirectional) {
            bidirectionalSelectionSort(array);
        } else {
            standardSelectionSort(array);
        }

        tracker.stopTiming();
    }

    /**
     * Main method for demonstration
     */
    public static void main(String[] args) {
        int[] array = {64, 25, 12, 22, 11};

        System.out.println("Original array:");
        InsertionSort.printArray(array); // Используем метод из InsertionSort

        SelectionSort sorter = new SelectionSort();
        sorter.sort(array);

        System.out.println("Sorted array:");
        InsertionSort.printArray(array); // Используем метод из InsertionSort

        System.out.println("Performance metrics:");
        System.out.println(PerformanceTracker.getInstance());
    }
}
