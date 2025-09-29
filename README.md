# Assignment 2: Algorithmic Analysis and Peer Code Review

Implementation and analysis of **Insertion Sort** and **Selection Sort** algorithms with comprehensive performance analysis.

## Project Structure

```
Assignment2/
├── src/main/java/
│   ├── org/example/
│   │   ├── App.java                     # Main demonstration class
│   │   ├── algorithms/
│   │   │   ├── InsertionSort.java       # Insertion sort with optimizations
│   │   │   └── SelectionSort.java       # Selection sort with optimizations
│   │   ├── metrics/
│   │   │   └── PerformanceTracker.java  # Metrics tracking system
│   │   └── cli/
│   │       └── BenchmarkRunner.java     # CLI for benchmarks
├── src/test/java/
│   └── org/example/algorithms/
│       ├── InsertionSortTest.java       # Tests for Insertion Sort
│       └── SelectionSortTest.java       # Tests for Selection Sort
├── docs/                                # Documentation and reports
├── pom.xml                             # Maven configuration
└── README.md                           # This file
```

## Algorithms

### 1. Insertion Sort

**Key Features:**
- Stable sorting algorithm
- Efficient for small arrays and nearly sorted data
- Adaptive (performance improves on partially sorted data)

**Implemented Optimizations:**
- **Early termination**: Check for already sorted data
- **Binary search**: Reduce comparisons from O(n²) to O(n log n)
- **Nearly sorted optimization**: Skip elements already in correct positions

**Time Complexity:**
- **Best case**: O(n) - array already sorted
- **Average case**: O(n²)
- **Worst case**: O(n²) - array reverse sorted

**Space Complexity**: O(1) - in-place sorting

### 2. Selection Sort

**Key Features:**
- Unstable sorting algorithm
- Performs minimal number of swaps (at most n-1)
- Non-adaptive (performance independent of input data)

**Implemented Optimizations:**
- **Early termination**: Check for completion of sorting
- **Bidirectional search**: Simultaneous search for minimum and maximum
- **Range checking**: Optimization for partially sorted segments

**Time Complexity:**
- **All cases**: O(n²) - number of comparisons always the same

**Space Complexity**: O(1) - in-place sorting

## Installation and Execution

### Requirements
- Java 11 or higher
- Maven 3.6 or higher

### Project Compilation

```bash
mvn clean compile
```

### Running Tests

```bash
mvn test
```

### Basic Demonstration

```bash
mvn exec:java -Dexec.mainClass="org.example.App"
```

### Running Benchmarks

#### Full benchmark of all algorithms:
```bash
mvn exec:java -Dexec.mainClass="org.example.App" -Dexec.args="benchmark"
```

#### Specific algorithm benchmark:
```bash
# Insertion Sort only
mvn exec:java -Dexec.mainClass="org.example.cli.BenchmarkRunner" -Dexec.args="-a insertion -s 1000,10000,100000 -d random -e"

# Selection Sort only
mvn exec:java -Dexec.mainClass="org.example.cli.BenchmarkRunner" -Dexec.args="-a selection -s 1000,10000,100000 -d sorted -e"

# Compare both algorithms
mvn exec:java -Dexec.mainClass="org.example.cli.BenchmarkRunner" -Dexec.args="-a both -s 100,1000,10000 -d nearly"
```

#### CLI Options:
- `-a, --algorithm <name>`: Algorithm (`insertion`, `selection`, `both`)
- `-s, --sizes <sizes>`: Array sizes comma-separated (e.g., `100,1000,10000`)
- `-d, --data <type>`: Data type (`random`, `sorted`, `reverse`, `nearly`)
- `-e, --export`: Export results to CSV file
- `-h, --help`: Show help

#### Test Data Types:
- **random**: Random data
- **sorted**: Sorted data (best case for Insertion Sort)
- **reverse**: Reverse sorted data (worst case)
- **nearly**: Nearly sorted data (90% elements in correct positions)

## Metrics System

The `PerformanceTracker` class tracks the following metrics:

- **Comparisons**: Number of element comparisons
- **Swaps**: Number of element exchanges
- **Array Accesses**: Total number of reads/writes
- **Execution Time**: In nanoseconds and milliseconds
- **Memory Allocations**: Additional memory allocations

## Usage Examples

### Simple Sorting

```java
// Insertion Sort
int[] array1 = {64, 34, 25, 12, 22, 11, 90};
InsertionSort sorter1 = new InsertionSort();
sorter1.sort(array1);

// Selection Sort
int[] array2 = {64, 34, 25, 12, 22, 11, 90};
SelectionSort sorter2 = new SelectionSort();
sorter2.sort(array2);
```

### Sorting with Optimizations

```java
// Insertion Sort with binary search
InsertionSort binaryInsertion = new InsertionSort(true);
binaryInsertion.sort(array);

// Selection Sort with bidirectional search
SelectionSort bidirectional = new SelectionSort(true);
bidirectional.sort(array);

// Sorting with early termination
sorter.sortWithEarlyTermination(array);
```

### Metrics Collection

```java
PerformanceTracker tracker = PerformanceTracker.getInstance();
tracker.reset();

InsertionSort sorter = new InsertionSort();
sorter.sort(array);

System.out.println("Comparisons: " + tracker.getComparisons());
System.out.println("Swaps: " + tracker.getSwaps());
System.out.println("Time: " + tracker.getExecutionTimeMillis() + " ms");
```

## Analysis Results

### Theoretical Complexity

| Algorithm | Best Case | Average Case | Worst Case | Space |
|-----------|-----------|--------------|------------|-------|
| Insertion Sort | O(n) | O(n²) | O(n²) | O(1) |
| Selection Sort | O(n²) | O(n²) | O(n²) | O(1) |

### Practical Observations

1. **Insertion Sort** shows better performance on:
   - Small arrays (< 50 elements)
   - Nearly sorted data
   - Partially sorted data

2. **Selection Sort** is more predictable:
   - Stable performance regardless of input data
   - Fewer element swaps
   - Useful when write cost is high

3. **Optimizations**:
   - Binary search in Insertion Sort reduces comparisons
   - Bidirectional Selection Sort can be more efficient on some data
   - Early termination is critical for already sorted data

## Testing

The project includes comprehensive tests:

- **Correctness**: Tests on various data types
- **Edge Cases**: Empty arrays, single element, duplicates
- **Performance**: Metrics measurement on different input data
- **Stability**: Order preservation of equal elements (where applicable)

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=InsertionSortTest
mvn test -Dtest=SelectionSortTest
```

## Results Export

Benchmark results are automatically exported to CSV files:
- `benchmark_results_all.csv` - complete results of all tests
- `benchmark_[algorithm]_[datatype].csv` - specific test results

CSV file format:
```
Algorithm,Size,DataType,AvgTimeNanos,AvgTimeMs,AvgComparisons,AvgSwaps
InsertionSort,1000,random,1250000,1.25,248532,124266
SelectionSort,1000,random,1875000,1.875,499500,999
```

## Future Development

Potential improvements:
1. Additional sorting algorithms
2. Sorting process visualization
3. Memory profiling
4. Parallel algorithm versions
5. Adaptive hybrid algorithms

## License

This project was created for educational purposes as part of Assignment 2.
