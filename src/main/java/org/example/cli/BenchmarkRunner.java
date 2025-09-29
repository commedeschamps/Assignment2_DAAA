package org.example.cli;

import org.example.algorithms.InsertionSort;
import org.example.algorithms.SelectionSort;
import org.example.metrics.PerformanceTracker;
import com.opencsv.CSVWriter;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * CLI interface for running sorting algorithm benchmarks
 */
public class BenchmarkRunner {

    private static final int[] DEFAULT_SIZES = {100, 1000, 10000, 100000};
    private static final int WARMUP_ITERATIONS = 5;
    private static final int BENCHMARK_ITERATIONS = 10;

    public static void main(String[] args) {
        BenchmarkRunner runner = new BenchmarkRunner();

        if (args.length == 0) {
            runner.runAllBenchmarks();
        } else {
            runner.parseArgsAndRun(args);
        }
    }

    private void parseArgsAndRun(String[] args) {
        String algorithm = null;
        int[] sizes = DEFAULT_SIZES;
        String dataType = "random";
        boolean export = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--algorithm":
                case "-a":
                    if (i + 1 < args.length) {
                        algorithm = args[++i];
                    }
                    break;
                case "--sizes":
                case "-s":
                    if (i + 1 < args.length) {
                        sizes = parseIntArray(args[++i]);
                    }
                    break;
                case "--data":
                case "-d":
                    if (i + 1 < args.length) {
                        dataType = args[++i];
                    }
                    break;
                case "--export":
                case "-e":
                    export = true;
                    break;
                case "--help":
                case "-h":
                    printHelp();
                    return;
            }
        }

        if (algorithm == null) {
            runAllBenchmarks();
        } else {
            runSpecificBenchmark(algorithm, sizes, dataType, export);
        }
    }

    private void printHelp() {
        System.out.println("Benchmark Runner for sorting algorithms");
        System.out.println("Usage: java BenchmarkRunner [options]");
        System.out.println("\nOptions:");
        System.out.println("  -a, --algorithm <name>    Algorithm: insertion, selection, both");
        System.out.println("  -s, --sizes <sizes>       Array sizes (comma-separated): 100,1000,10000");
        System.out.println("  -d, --data <type>         Data type: random, sorted, reverse, nearly");
        System.out.println("  -e, --export              Export results to CSV");
        System.out.println("  -h, --help               Show this help");
        System.out.println("\nExample:");
        System.out.println("  java BenchmarkRunner -a insertion -s 1000,10000 -d random -e");
    }

    private int[] parseIntArray(String str) {
        String[] parts = str.split(",");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Integer.parseInt(parts[i].trim());
        }
        return result;
    }

    private void runAllBenchmarks() {
        System.out.println("=== Comprehensive Sorting Algorithm Benchmark ===\n");

        String[] dataTypes = {"random", "sorted", "reverse", "nearly"};
        List<BenchmarkResult> allResults = new ArrayList<>();

        for (String dataType : dataTypes) {
            System.out.println("Testing on " + getDataTypeDescription(dataType) + " data:");
            System.out.println("=" + "=".repeat(50));

            for (int size : DEFAULT_SIZES) {
                BenchmarkResult insertionResult = benchmarkInsertionSort(size, dataType);
                BenchmarkResult selectionResult = benchmarkSelectionSort(size, dataType);

                allResults.add(insertionResult);
                allResults.add(selectionResult);

                printComparison(insertionResult, selectionResult);
            }
            System.out.println();
        }

        // Export all results
        try {
            exportResultsToCSV(allResults, "benchmark_results_all.csv");
            System.out.println("Results exported to benchmark_results_all.csv");
        } catch (IOException e) {
            System.err.println("Export error: " + e.getMessage());
        }
    }

    private void runSpecificBenchmark(String algorithm, int[] sizes, String dataType, boolean export) {
        System.out.println("=== Benchmark: " + algorithm + " ===");
        System.out.println("Data type: " + getDataTypeDescription(dataType));
        System.out.println("Sizes: " + Arrays.toString(sizes));
        System.out.println();

        List<BenchmarkResult> results = new ArrayList<>();

        for (int size : sizes) {
            BenchmarkResult result;

            switch (algorithm.toLowerCase()) {
                case "insertion":
                    result = benchmarkInsertionSort(size, dataType);
                    break;
                case "selection":
                    result = benchmarkSelectionSort(size, dataType);
                    break;
                case "both":
                    BenchmarkResult insertionResult = benchmarkInsertionSort(size, dataType);
                    BenchmarkResult selectionResult = benchmarkSelectionSort(size, dataType);
                    results.add(insertionResult);
                    results.add(selectionResult);
                    printComparison(insertionResult, selectionResult);
                    continue;
                default:
                    System.err.println("Unknown algorithm: " + algorithm);
                    return;
            }

            results.add(result);
            printResult(result);
        }

        if (export) {
            try {
                String filename = String.format("benchmark_%s_%s.csv", algorithm, dataType);
                exportResultsToCSV(results, filename);
                System.out.println("Results exported to " + filename);
            } catch (IOException e) {
                System.err.println("Export error: " + e.getMessage());
            }
        }
    }

    private BenchmarkResult benchmarkInsertionSort(int size, String dataType) {
        int[] data = generateData(size, dataType);
        PerformanceTracker tracker = PerformanceTracker.getInstance();

        // Warmup
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            int[] copy = Arrays.copyOf(data, data.length);
            tracker.reset();
            new InsertionSort().sort(copy);
        }

        // Benchmark
        long totalTime = 0;
        long totalComparisons = 0;
        long totalSwaps = 0;

        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            int[] copy = Arrays.copyOf(data, data.length);
            tracker.reset();

            new InsertionSort().sort(copy);

            totalTime += tracker.getExecutionTimeNanos();
            totalComparisons += tracker.getComparisons();
            totalSwaps += tracker.getSwaps();
        }

        return new BenchmarkResult(
            "InsertionSort",
            size,
            dataType,
            totalTime / BENCHMARK_ITERATIONS,
            totalComparisons / BENCHMARK_ITERATIONS,
            totalSwaps / BENCHMARK_ITERATIONS
        );
    }

    private BenchmarkResult benchmarkSelectionSort(int size, String dataType) {
        int[] data = generateData(size, dataType);
        PerformanceTracker tracker = PerformanceTracker.getInstance();

        // Warmup
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            int[] copy = Arrays.copyOf(data, data.length);
            tracker.reset();
            new SelectionSort().sort(copy);
        }

        // Benchmark
        long totalTime = 0;
        long totalComparisons = 0;
        long totalSwaps = 0;

        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            int[] copy = Arrays.copyOf(data, data.length);
            tracker.reset();

            new SelectionSort().sort(copy);

            totalTime += tracker.getExecutionTimeNanos();
            totalComparisons += tracker.getComparisons();
            totalSwaps += tracker.getSwaps();
        }

        return new BenchmarkResult(
            "SelectionSort",
            size,
            dataType,
            totalTime / BENCHMARK_ITERATIONS,
            totalComparisons / BENCHMARK_ITERATIONS,
            totalSwaps / BENCHMARK_ITERATIONS
        );
    }

    private int[] generateData(int size, String type) {
        int[] data = new int[size];
        Random random = new Random(42); // Fixed seed for reproducibility

        switch (type.toLowerCase()) {
            case "random":
                for (int i = 0; i < size; i++) {
                    data[i] = random.nextInt(size * 2);
                }
                break;

            case "sorted":
                for (int i = 0; i < size; i++) {
                    data[i] = i;
                }
                break;

            case "reverse":
                for (int i = 0; i < size; i++) {
                    data[i] = size - i;
                }
                break;

            case "nearly":
                // Nearly sorted: 90% of elements in correct positions
                for (int i = 0; i < size; i++) {
                    data[i] = i;
                }
                int swaps = Math.max(1, size / 10);
                for (int i = 0; i < swaps; i++) {
                    int pos1 = random.nextInt(size);
                    int pos2 = random.nextInt(size);
                    int temp = data[pos1];
                    data[pos1] = data[pos2];
                    data[pos2] = temp;
                }
                break;

            default:
                throw new IllegalArgumentException("Unknown data type: " + type);
        }

        return data;
    }

    private String getDataTypeDescription(String type) {
        switch (type.toLowerCase()) {
            case "random": return "random";
            case "sorted": return "sorted";
            case "reverse": return "reverse sorted";
            case "nearly": return "nearly sorted";
            default: return type;
        }
    }

    private void printResult(BenchmarkResult result) {
        System.out.printf("%-15s | Size: %6d | Time: %8.3f ms | Comparisons: %8d | Swaps: %8d%n",
            result.algorithm, result.size, result.avgTimeNanos / 1_000_000.0,
            result.avgComparisons, result.avgSwaps);
    }

    private void printComparison(BenchmarkResult insertion, BenchmarkResult selection) {
        System.out.printf("Size %d:%n", insertion.size);
        System.out.printf("  Insertion Sort: %8.3f ms, %8d comparisons, %8d swaps%n",
            insertion.avgTimeNanos / 1_000_000.0, insertion.avgComparisons, insertion.avgSwaps);
        System.out.printf("  Selection Sort: %8.3f ms, %8d comparisons, %8d swaps%n",
            selection.avgTimeNanos / 1_000_000.0, selection.avgComparisons, selection.avgSwaps);

        double timeRatio = (double) insertion.avgTimeNanos / selection.avgTimeNanos;
        System.out.printf("  Insertion/Selection time ratio: %.2fx%n", timeRatio);
        System.out.println();
    }

    private void exportResultsToCSV(List<BenchmarkResult> results, String filename) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filename))) {
            // Headers
            String[] header = {"Algorithm", "Size", "DataType", "AvgTimeNanos", "AvgTimeMs",
                              "AvgComparisons", "AvgSwaps"};
            writer.writeNext(header);

            // Data
            for (BenchmarkResult result : results) {
                String[] row = {
                    result.algorithm,
                    String.valueOf(result.size),
                    result.dataType,
                    String.valueOf(result.avgTimeNanos),
                    String.valueOf(result.avgTimeNanos / 1_000_000.0),
                    String.valueOf(result.avgComparisons),
                    String.valueOf(result.avgSwaps)
                };
                writer.writeNext(row);
            }
        }
    }

    private static class BenchmarkResult {
        final String algorithm;
        final int size;
        final String dataType;
        final long avgTimeNanos;
        final long avgComparisons;
        final long avgSwaps;

        BenchmarkResult(String algorithm, int size, String dataType,
                       long avgTimeNanos, long avgComparisons, long avgSwaps) {
            this.algorithm = algorithm;
            this.size = size;
            this.dataType = dataType;
            this.avgTimeNanos = avgTimeNanos;
            this.avgComparisons = avgComparisons;
            this.avgSwaps = avgSwaps;
        }
    }
}
