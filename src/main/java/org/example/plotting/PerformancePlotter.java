package org.example.plotting;

import org.example.algorithms.InsertionSort;
import org.example.algorithms.SelectionSort;
import org.example.metrics.PerformanceTracker;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Performance plotting utility for generating CSV data and plot scripts
 * Generates data for time vs input size charts and complexity verification
 */
public class PerformancePlotter {

    private static final int[] PLOT_SIZES = {50, 100, 200, 500, 1000, 2000, 5000, 10000};
    private static final int ITERATIONS = 5;
    private static final String[] DATA_TYPES = {"random", "sorted", "reverse", "nearly"};

    /**
     * Generate all performance plots data
     */
    public static void generateAllPlots() {
        System.out.println("=== Performance Plot Generation ===");

        try {
            generateTimeComplexityPlots();
            generateComparisonPlots();
            generateOptimizationComparisonPlots();
            generatePythonPlotScript();

            System.out.println("All plots generated successfully!");
            System.out.println("Files created in docs/performance-plots/");
            System.out.println("Run 'python generate_plots.py' to create visualizations");

        } catch (IOException e) {
            System.err.println("Error generating plots: " + e.getMessage());
        }
    }

    /**
     * Generate time complexity validation plots
     */
    private static void generateTimeComplexityPlots() throws IOException {
        System.out.println("Generating time complexity plots...");

        try (FileWriter writer = new FileWriter("docs/performance-plots/time_complexity_data.csv")) {
            writer.write("Algorithm,DataType,Size,TimeMs,Comparisons,Swaps\n");

            for (String dataType : DATA_TYPES) {
                for (int size : PLOT_SIZES) {
                    // Insertion Sort measurements
                    PlotDataPoint insertionData = measureAlgorithm("insertion", size, dataType);
                    writer.write(String.format("InsertionSort,%s,%d,%.3f,%d,%d\n",
                        dataType, size, insertionData.timeMs, insertionData.comparisons, insertionData.swaps));

                    // Selection Sort measurements
                    PlotDataPoint selectionData = measureAlgorithm("selection", size, dataType);
                    writer.write(String.format("SelectionSort,%s,%d,%.3f,%d,%d\n",
                        dataType, size, selectionData.timeMs, selectionData.comparisons, selectionData.swaps));

                    System.out.printf("Completed size %d for %s data\n", size, dataType);
                }
            }
        }
    }

    /**
     * Generate comparison plots between algorithms
     */
    private static void generateComparisonPlots() throws IOException {
        System.out.println("Generating algorithm comparison plots...");

        try (FileWriter writer = new FileWriter("docs/performance-plots/algorithm_comparison.csv")) {
            writer.write("Size,InsertionTime,SelectionTime,InsertionComparisons,SelectionComparisons,InsertionSwaps,SelectionSwaps\n");

            for (int size : PLOT_SIZES) {
                PlotDataPoint insertionData = measureAlgorithm("insertion", size, "random");
                PlotDataPoint selectionData = measureAlgorithm("selection", size, "random");

                writer.write(String.format("%d,%.3f,%.3f,%d,%d,%d,%d\n",
                    size, insertionData.timeMs, selectionData.timeMs,
                    insertionData.comparisons, selectionData.comparisons,
                    insertionData.swaps, selectionData.swaps));
            }
        }
    }

    /**
     * Generate optimization impact comparison
     */
    private static void generateOptimizationComparisonPlots() throws IOException {
        System.out.println("Generating optimization comparison plots...");

        try (FileWriter writer = new FileWriter("docs/performance-plots/optimization_impact.csv")) {
            writer.write("Size,StandardInsertion,BinaryInsertion,StandardSelection,BidirectionalSelection\n");

            for (int size : PLOT_SIZES) {
                PlotDataPoint standardInsertion = measureInsertionSort(size, "random", false);
                PlotDataPoint binaryInsertion = measureInsertionSort(size, "random", true);
                PlotDataPoint standardSelection = measureSelectionSort(size, "random", false);
                PlotDataPoint bidirectionalSelection = measureSelectionSort(size, "random", true);

                writer.write(String.format("%d,%.3f,%.3f,%.3f,%.3f\n",
                    size, standardInsertion.timeMs, binaryInsertion.timeMs,
                    standardSelection.timeMs, bidirectionalSelection.timeMs));
            }
        }
    }

    /**
     * Generate Python script for creating visualizations
     */
    private static void generatePythonPlotScript() throws IOException {
        System.out.println("Generating Python plotting script...");

        String pythonScript = """
import pandas as pd
import matplotlib.pyplot as plt
import numpy as np
import seaborn as sns
from pathlib import Path

# Set style for better-looking plots
plt.style.use('seaborn-v0_8-whitegrid')
sns.set_palette("husl")

def create_plots():
    # Create output directory
    Path('docs/performance-plots/charts').mkdir(exist_ok=True)

    # 1. Time Complexity Validation Plot
    create_time_complexity_plot()

    # 2. Algorithm Comparison Plot
    create_algorithm_comparison_plot()

    # 3. Optimization Impact Plot
    create_optimization_plot()

    # 4. Data Type Performance Plot
    create_data_type_plot()

    # 5. Complexity Growth Rate Plot
    create_growth_rate_plot()

    print("All plots generated in docs/performance-plots/charts/")

def create_time_complexity_plot():
    df = pd.read_csv('docs/performance-plots/time_complexity_data.csv')

    fig, axes = plt.subplots(2, 2, figsize=(15, 12))
    fig.suptitle('Time Complexity Analysis: Insertion Sort vs Selection Sort', fontsize=16)

    data_types = ['random', 'sorted', 'reverse', 'nearly']
    titles = ['Random Data', 'Sorted Data', 'Reverse Sorted Data', 'Nearly Sorted Data']

    for i, (data_type, title) in enumerate(zip(data_types, titles)):
        row, col = i // 2, i % 2
        ax = axes[row, col]

        # Filter data for current type
        data = df[df['DataType'] == data_type]

        # Plot both algorithms
        insertion_data = data[data['Algorithm'] == 'InsertionSort']
        selection_data = data[data['Algorithm'] == 'SelectionSort']

        ax.plot(insertion_data['Size'], insertion_data['TimeMs'], 'o-', label='Insertion Sort', linewidth=2)
        ax.plot(selection_data['Size'], selection_data['TimeMs'], 's-', label='Selection Sort', linewidth=2)

        ax.set_xlabel('Input Size (n)')
        ax.set_ylabel('Time (ms)')
        ax.set_title(title)
        ax.legend()
        ax.grid(True, alpha=0.3)
        ax.set_xscale('log')
        ax.set_yscale('log')

    plt.tight_layout()
    plt.savefig('docs/performance-plots/charts/time_complexity_analysis.png', dpi=300, bbox_inches='tight')
    plt.close()

def create_algorithm_comparison_plot():
    df = pd.read_csv('docs/performance-plots/algorithm_comparison.csv')

    fig, axes = plt.subplots(1, 3, figsize=(18, 6))

    # Time comparison
    axes[0].plot(df['Size'], df['InsertionTime'], 'o-', label='Insertion Sort', linewidth=2)
    axes[0].plot(df['Size'], df['SelectionTime'], 's-', label='Selection Sort', linewidth=2)
    axes[0].set_xlabel('Input Size (n)')
    axes[0].set_ylabel('Time (ms)')
    axes[0].set_title('Execution Time Comparison')
    axes[0].legend()
    axes[0].grid(True, alpha=0.3)
    axes[0].set_xscale('log')
    axes[0].set_yscale('log')

    # Comparisons
    axes[1].plot(df['Size'], df['InsertionComparisons'], 'o-', label='Insertion Sort', linewidth=2)
    axes[1].plot(df['Size'], df['SelectionComparisons'], 's-', label='Selection Sort', linewidth=2)
    axes[1].set_xlabel('Input Size (n)')
    axes[1].set_ylabel('Number of Comparisons')
    axes[1].set_title('Comparisons Count')
    axes[1].legend()
    axes[1].grid(True, alpha=0.3)
    axes[1].set_xscale('log')
    axes[1].set_yscale('log')

    # Swaps
    axes[2].plot(df['Size'], df['InsertionSwaps'], 'o-', label='Insertion Sort', linewidth=2)
    axes[2].plot(df['Size'], df['SelectionSwaps'], 's-', label='Selection Sort', linewidth=2)
    axes[2].set_xlabel('Input Size (n)')
    axes[2].set_ylabel('Number of Swaps')
    axes[2].set_title('Swaps Count')
    axes[2].legend()
    axes[2].grid(True, alpha=0.3)
    axes[2].set_xscale('log')
    axes[2].set_yscale('log')

    plt.tight_layout()
    plt.savefig('docs/performance-plots/charts/algorithm_comparison.png', dpi=300, bbox_inches='tight')
    plt.close()

def create_optimization_plot():
    df = pd.read_csv('docs/performance-plots/optimization_impact.csv')

    fig, axes = plt.subplots(1, 2, figsize=(15, 6))

    # Insertion Sort optimizations
    axes[0].plot(df['Size'], df['StandardInsertion'], 'o-', label='Standard Insertion', linewidth=2)
    axes[0].plot(df['Size'], df['BinaryInsertion'], 's-', label='Binary Insertion', linewidth=2)
    axes[0].set_xlabel('Input Size (n)')
    axes[0].set_ylabel('Time (ms)')
    axes[0].set_title('Insertion Sort Optimization Impact')
    axes[0].legend()
    axes[0].grid(True, alpha=0.3)
    axes[0].set_xscale('log')
    axes[0].set_yscale('log')

    # Selection Sort optimizations
    axes[1].plot(df['Size'], df['StandardSelection'], 'o-', label='Standard Selection', linewidth=2)
    axes[1].plot(df['Size'], df['BidirectionalSelection'], 's-', label='Bidirectional Selection', linewidth=2)
    axes[1].set_xlabel('Input Size (n)')
    axes[1].set_ylabel('Time (ms)')
    axes[1].set_title('Selection Sort Optimization Impact')
    axes[1].legend()
    axes[1].grid(True, alpha=0.3)
    axes[1].set_xscale('log')
    axes[1].set_yscale('log')

    plt.tight_layout()
    plt.savefig('docs/performance-plots/charts/optimization_impact.png', dpi=300, bbox_inches='tight')
    plt.close()

def create_data_type_plot():
    df = pd.read_csv('docs/performance-plots/time_complexity_data.csv')

    fig, axes = plt.subplots(1, 2, figsize=(15, 6))

    # Insertion Sort on different data types
    for data_type in ['random', 'sorted', 'reverse', 'nearly']:
        data = df[(df['Algorithm'] == 'InsertionSort') & (df['DataType'] == data_type)]
        axes[0].plot(data['Size'], data['TimeMs'], 'o-', label=data_type.title(), linewidth=2)

    axes[0].set_xlabel('Input Size (n)')
    axes[0].set_ylabel('Time (ms)')
    axes[0].set_title('Insertion Sort: Performance on Different Data Types')
    axes[0].legend()
    axes[0].grid(True, alpha=0.3)
    axes[0].set_xscale('log')
    axes[0].set_yscale('log')

    # Selection Sort on different data types
    for data_type in ['random', 'sorted', 'reverse', 'nearly']:
        data = df[(df['Algorithm'] == 'SelectionSort') & (df['DataType'] == data_type)]
        axes[1].plot(data['Size'], data['TimeMs'], 's-', label=data_type.title(), linewidth=2)

    axes[1].set_xlabel('Input Size (n)')
    axes[1].set_ylabel('Time (ms)')
    axes[1].set_title('Selection Sort: Performance on Different Data Types')
    axes[1].legend()
    axes[1].grid(True, alpha=0.3)
    axes[1].set_xscale('log')
    axes[1].set_yscale('log')

    plt.tight_layout()
    plt.savefig('docs/performance-plots/charts/data_type_performance.png', dpi=300, bbox_inches='tight')
    plt.close()

def create_growth_rate_plot():
    df = pd.read_csv('docs/performance-plots/algorithm_comparison.csv')

    # Calculate theoretical curves
    sizes = np.array(df['Size']);
    n_squared = sizes**2 / (sizes[0]**2) * df.iloc[0]['InsertionTime'];
    n_linear = sizes / sizes[0] * df.iloc[0]['InsertionTime'];

    plt.figure(figsize=(12, 8))

    # Plot actual data
    plt.plot(df['Size'], df['InsertionTime'], 'o-', label='Insertion Sort (Actual)', linewidth=2, markersize=8)
    plt.plot(df['Size'], df['SelectionTime'], 's-', label='Selection Sort (Actual)', linewidth=2, markersize=8)

    # Plot theoretical curves
    plt.plot(sizes, n_squared, '--', alpha=0.7, label='O(n²) Reference', linewidth=2)
    plt.plot(sizes, n_linear, '--', alpha=0.7, label='O(n) Reference', linewidth=2)

    plt.xlabel('Input Size (n)', fontsize=12)
    plt.ylabel('Time (ms)', fontsize=12)
    plt.title('Growth Rate Analysis: Actual vs Theoretical Complexity', fontsize=14)
    plt.legend(fontsize=11)
    plt.grid(True, alpha=0.3)
    plt.xscale('log')
    plt.yscale('log')

    # Add text annotations
    plt.text(0.7, 0.3, 'Both algorithms follow\\nO(n²) growth pattern\\nfor random data',
             transform=plt.gca().transAxes, fontsize=10,
             bbox=dict(boxstyle="round,pad=0.3", facecolor="lightblue", alpha=0.7))

    plt.tight_layout()
    plt.savefig('docs/performance-plots/charts/growth_rate_analysis.png', dpi=300, bbox_inches='tight')
    plt.close()

if __name__ == "__main__":
    create_plots()
""";

        try (FileWriter writer = new FileWriter("docs/performance-plots/generate_plots.py")) {
            writer.write(pythonScript);
        }
    }

    /**
     * Measure algorithm performance
     */
    private static PlotDataPoint measureAlgorithm(String algorithm, int size, String dataType) {
        if ("insertion".equals(algorithm)) {
            return measureInsertionSort(size, dataType, false);
        } else {
            return measureSelectionSort(size, dataType, false);
        }
    }

    /**
     * Measure Insertion Sort performance
     */
    private static PlotDataPoint measureInsertionSort(int size, String dataType, boolean useBinarySearch) {
        long totalTime = 0;
        long totalComparisons = 0;
        long totalSwaps = 0;

        for (int i = 0; i < ITERATIONS; i++) {
            int[] data = generateData(size, dataType);
            PerformanceTracker tracker = PerformanceTracker.getInstance();
            tracker.reset();

            InsertionSort sorter = new InsertionSort(useBinarySearch);
            sorter.sort(data);

            totalTime += tracker.getExecutionTimeNanos();
            totalComparisons += tracker.getComparisons();
            totalSwaps += tracker.getSwaps();
        }

        return new PlotDataPoint(
            (double) totalTime / ITERATIONS / 1_000_000.0, // Convert to milliseconds
            totalComparisons / ITERATIONS,
            totalSwaps / ITERATIONS
        );
    }

    /**
     * Measure Selection Sort performance
     */
    private static PlotDataPoint measureSelectionSort(int size, String dataType, boolean useBidirectional) {
        long totalTime = 0;
        long totalComparisons = 0;
        long totalSwaps = 0;

        for (int i = 0; i < ITERATIONS; i++) {
            int[] data = generateData(size, dataType);
            PerformanceTracker tracker = PerformanceTracker.getInstance();
            tracker.reset();

            SelectionSort sorter = new SelectionSort(useBidirectional);
            sorter.sort(data);

            totalTime += tracker.getExecutionTimeNanos();
            totalComparisons += tracker.getComparisons();
            totalSwaps += tracker.getSwaps();
        }

        return new PlotDataPoint(
            (double) totalTime / ITERATIONS / 1_000_000.0, // Convert to milliseconds
            totalComparisons / ITERATIONS,
            totalSwaps / ITERATIONS
        );
    }

    /**
     * Generate test data
     */
    private static int[] generateData(int size, String type) {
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
                // Nearly sorted: 90% elements in correct positions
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

    /**
     * Data point for plot generation
     */
    private static class PlotDataPoint {
        final double timeMs;
        final long comparisons;
        final long swaps;

        PlotDataPoint(double timeMs, long comparisons, long swaps) {
            this.timeMs = timeMs;
            this.comparisons = comparisons;
            this.swaps = swaps;
        }
    }

    /**
     * Main method for standalone execution
     */
    public static void main(String[] args) {
        // Create plots directory
        try {
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get("docs/performance-plots"));
            generateAllPlots();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
