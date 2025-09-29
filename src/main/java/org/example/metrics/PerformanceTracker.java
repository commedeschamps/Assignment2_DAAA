package org.example.metrics;

import java.util.HashMap;
import java.util.Map;

/**
 * Performance tracker for collecting sorting algorithm metrics
 * Tracks comparisons, swaps, array accesses, and memory allocations
 */
public class PerformanceTracker {
    private long comparisons = 0;
    private long swaps = 0;
    private long arrayAccesses = 0;
    private long memoryAllocations = 0;
    private long startTime = 0;
    private long endTime = 0;

    private static final ThreadLocal<PerformanceTracker> instance =
        ThreadLocal.withInitial(PerformanceTracker::new);

    public static PerformanceTracker getInstance() {
        return instance.get();
    }

    public void reset() {
        comparisons = 0;
        swaps = 0;
        arrayAccesses = 0;
        memoryAllocations = 0;
        startTime = 0;
        endTime = 0;
    }

    public void startTiming() {
        startTime = System.nanoTime();
    }

    public void stopTiming() {
        endTime = System.nanoTime();
    }

    public void incrementComparisons() {
        comparisons++;
    }

    public void incrementSwaps() {
        swaps++;
    }

    public void incrementArrayAccesses() {
        arrayAccesses++;
    }

    public void incrementMemoryAllocations() {
        memoryAllocations++;
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getSwaps() {
        return swaps;
    }

    public long getArrayAccesses() {
        return arrayAccesses;
    }

    public long getMemoryAllocations() {
        return memoryAllocations;
    }

    public long getExecutionTimeNanos() {
        return endTime - startTime;
    }

    public double getExecutionTimeMillis() {
        return (endTime - startTime) / 1_000_000.0;
    }

    public Map<String, Object> getAllMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("comparisons", comparisons);
        metrics.put("swaps", swaps);
        metrics.put("arrayAccesses", arrayAccesses);
        metrics.put("memoryAllocations", memoryAllocations);
        metrics.put("executionTimeNanos", getExecutionTimeNanos());
        metrics.put("executionTimeMillis", getExecutionTimeMillis());
        return metrics;
    }

    @Override
    public String toString() {
        return String.format(
            "PerformanceTracker{comparisons=%d, swaps=%d, arrayAccesses=%d, " +
            "memoryAllocations=%d, executionTime=%.3fms}",
            comparisons, swaps, arrayAccesses, memoryAllocations, getExecutionTimeMillis()
        );
    }
}
