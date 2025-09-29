package org.example;

import org.example.algorithms.InsertionSort;
import org.example.algorithms.SelectionSort;
import org.example.cli.BenchmarkRunner;
import org.example.plotting.PerformancePlotter;
import org.example.metrics.PerformanceTracker;

import java.util.Arrays;

/**
 * Main class for demonstrating sorting algorithms
 * Assignment 2: Algorithmic Analysis and Peer Code Review
 */
public class App {

    public static void main(String[] args) {
        System.out.println("=== Assignment 2: Sorting Algorithms Analysis ===\n");

        if (args.length > 0) {
            switch (args[0]) {
                case "benchmark":
                    // Launch benchmarks
                    String[] benchmarkArgs = Arrays.copyOfRange(args, 1, args.length);
                    BenchmarkRunner.main(benchmarkArgs);
                    break;
                case "plots":
                    // Generate performance plots
                    System.out.println("Generating performance plots...");
                    PerformancePlotter.generateAllPlots();
                    break;
                case "help":
                    printHelp();
                    break;
                default:
                    System.out.println("Unknown command: " + args[0]);
                    printHelp();
            }
        } else {
            // Algorithm demonstration
            runDemonstration();
        }
    }

    private static void printHelp() {
        System.out.println("Usage: java -cp target/classes org.example.App [command]");
        System.out.println("\nCommands:");
        System.out.println("  (no args)    Run algorithm demonstration");
        System.out.println("  benchmark    Run performance benchmarks");
        System.out.println("  plots        Generate performance plots and charts");
        System.out.println("  help         Show this help message");
        System.out.println("\nExamples:");
        System.out.println("  java -cp target/classes org.example.App");
        System.out.println("  java -cp target/classes org.example.App benchmark");
        System.out.println("  java -cp target/classes org.example.App plots");
    }

    private static void runDemonstration() {
        // Test data
        int[] originalData = {64, 34, 25, 12, 22, 11, 90, 5, 77, 30};

        System.out.println("Original array:");
        printArray(originalData);
        System.out.println();

        // Insertion Sort demonstration
        demonstrateInsertionSort(originalData.clone());

        System.out.println("\n" + "=".repeat(60) + "\n");

        // Selection Sort demonstration
        demonstrateSelectionSort(originalData.clone());

        System.out.println("\n" + "=".repeat(60) + "\n");

        // Performance comparison
        compareAlgorithms(originalData.clone());

        System.out.println("\nTo run full benchmarks use:");
        System.out.println("java -cp target/classes org.example.App benchmark");
        System.out.println("or");
        System.out.println("java -cp target/classes org.example.cli.BenchmarkRunner --help");
    }

    private static void demonstrateInsertionSort(int[] data) {
        System.out.println("=== INSERTION SORT ===");

        // Standard insertion sort
        System.out.println("\n1. Standard insertion sort:");
        int[] array1 = data.clone();
        PerformanceTracker tracker = PerformanceTracker.getInstance();
        tracker.reset();

        InsertionSort standardInsertion = new InsertionSort(false);
        standardInsertion.sort(array1);

        System.out.println("Result: ");
        printArray(array1);
        System.out.println("Metrics: " + tracker);

        // Binary insertion sort
        System.out.println("\n2. Binary insertion sort:");
        int[] array2 = data.clone();
        tracker.reset();

        InsertionSort binaryInsertion = new InsertionSort(true);
        binaryInsertion.sort(array2);

        System.out.println("Result: ");
        printArray(array2);
        System.out.println("Metrics: " + tracker);

        // Test with already sorted array
        System.out.println("\n3. Test with sorted array (optimization):");
        int[] sortedArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        tracker.reset();

        standardInsertion.sortWithEarlyTermination(sortedArray);

        System.out.println("Result: ");
        printArray(sortedArray);
        System.out.println("Metrics: " + tracker);
    }

    private static void demonstrateSelectionSort(int[] data) {
        System.out.println("=== SELECTION SORT ===");

        // Standard selection sort
        System.out.println("\n1. Standard selection sort:");
        int[] array1 = data.clone();
        PerformanceTracker tracker = PerformanceTracker.getInstance();
        tracker.reset();

        SelectionSort standardSelection = new SelectionSort(false);
        standardSelection.sort(array1);

        System.out.println("Result: ");
        printArray(array1);
        System.out.println("Metrics: " + tracker);

        // Bidirectional selection sort
        System.out.println("\n2. Bidirectional selection sort:");
        int[] array2 = data.clone();
        tracker.reset();

        SelectionSort bidirectionalSelection = new SelectionSort(true);
        bidirectionalSelection.sort(array2);

        System.out.println("Result: ");
        printArray(array2);
        System.out.println("Metrics: " + tracker);

        // Test with already sorted array
        System.out.println("\n3. Test with sorted array (optimization):");
        int[] sortedArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        tracker.reset();

        standardSelection.sortWithEarlyTermination(sortedArray);

        System.out.println("Result: ");
        printArray(sortedArray);
        System.out.println("Metrics: " + tracker);
    }

    private static void compareAlgorithms(int[] data) {
        System.out.println("=== ALGORITHM COMPARISON ===");

        PerformanceTracker tracker = PerformanceTracker.getInstance();

        // Insertion Sort
        int[] array1 = data.clone();
        tracker.reset();
        InsertionSort insertionSort = new InsertionSort();
        insertionSort.sort(array1);
        long insertionTime = tracker.getExecutionTimeNanos();
        long insertionComparisons = tracker.getComparisons();
        long insertionSwaps = tracker.getSwaps();

        // Selection Sort
        int[] array2 = data.clone();
        tracker.reset();
        SelectionSort selectionSort = new SelectionSort();
        selectionSort.sort(array2);
        long selectionTime = tracker.getExecutionTimeNanos();
        long selectionComparisons = tracker.getComparisons();
        long selectionSwaps = tracker.getSwaps();

        System.out.println("Array size: " + data.length);
        System.out.println();

        System.out.printf("%-20s | %12s | %12s | %12s%n",
            "Algorithm", "Time (ns)", "Comparisons", "Swaps");
        System.out.println("-".repeat(65));
        System.out.printf("%-20s | %12d | %12d | %12d%n",
            "Insertion Sort", insertionTime, insertionComparisons, insertionSwaps);
        System.out.printf("%-20s | %12d | %12d | %12d%n",
            "Selection Sort", selectionTime, selectionComparisons, selectionSwaps);

        System.out.println();
        System.out.println("Ratios:");
        System.out.printf("Time Insertion/Selection: %.2fx%n",
            (double) insertionTime / selectionTime);
        System.out.printf("Comparisons Insertion/Selection: %.2fx%n",
            (double) insertionComparisons / selectionComparisons);
        System.out.printf("Swaps Insertion/Selection: %.2fx%n",
            (double) insertionSwaps / selectionSwaps);
    }

    private static void printArray(int[] array) {
        System.out.print("[");
        for (int i = 0; i < array.length; i++) {
            System.out.print(array[i]);
            if (i < array.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println("]");
    }
}
