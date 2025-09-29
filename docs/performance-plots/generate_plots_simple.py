import pandas as pd
import matplotlib.pyplot as plt
import numpy as np
from pathlib import Path

def create_plots():
    """
    Alternative plotting script that doesn't require seaborn
    Creates professional charts for Assignment 2 performance analysis
    """
    # Create output directory
    Path('charts').mkdir(exist_ok=True)

    # Set matplotlib style for better appearance
    plt.rcParams['figure.facecolor'] = 'white'
    plt.rcParams['axes.facecolor'] = 'white'
    plt.rcParams['axes.grid'] = True
    plt.rcParams['grid.alpha'] = 0.3

    print("Generating performance plots...")

    try:
        # 1. Time Complexity Validation Plot
        create_time_complexity_plot()
        print("✓ Time complexity analysis chart created")

        # 2. Algorithm Comparison Plot
        create_algorithm_comparison_plot()
        print("✓ Algorithm comparison charts created")

        # 3. Optimization Impact Plot
        create_optimization_plot()
        print("✓ Optimization impact charts created")

        # 4. Data Type Performance Plot
        create_data_type_plot()
        print("✓ Data type performance charts created")

        # 5. Complexity Growth Rate Plot
        create_growth_rate_plot()
        print("✓ Growth rate analysis chart created")

        print("\n🎉 All plots generated successfully in charts/")

    except FileNotFoundError as e:
        print(f"❌ Error: Could not find data files. Please run plot generation first.")
        print(f"   Make sure CSV files exist in current directory")
    except Exception as e:
        print(f"❌ Error generating plots: {e}")

def create_time_complexity_plot():
    df = pd.read_csv('time_complexity_data.csv')

    fig, axes = plt.subplots(2, 2, figsize=(15, 12))
    fig.suptitle('Time Complexity Analysis: Insertion Sort vs Selection Sort', fontsize=16, fontweight='bold')

    data_types = ['random', 'sorted', 'reverse', 'nearly']
    titles = ['Random Data', 'Sorted Data', 'Reverse Sorted Data', 'Nearly Sorted Data']
    colors = ['#1f77b4', '#ff7f0e', '#2ca02c', '#d62728']

    for i, (data_type, title) in enumerate(zip(data_types, titles)):
        row, col = i // 2, i % 2
        ax = axes[row, col]

        # Filter data for current type
        data = df[df['DataType'] == data_type]

        # Plot both algorithms
        insertion_data = data[data['Algorithm'] == 'InsertionSort']
        selection_data = data[data['Algorithm'] == 'SelectionSort']

        ax.plot(insertion_data['Size'], insertion_data['TimeMs'], 'o-',
                label='Insertion Sort', linewidth=2.5, markersize=6, color=colors[0])
        ax.plot(selection_data['Size'], selection_data['TimeMs'], 's-',
                label='Selection Sort', linewidth=2.5, markersize=6, color=colors[1])

        ax.set_xlabel('Input Size (n)', fontsize=11)
        ax.set_ylabel('Time (ms)', fontsize=11)
        ax.set_title(title, fontsize=12, fontweight='bold')
        ax.legend(fontsize=10)
        ax.grid(True, alpha=0.3)
        ax.set_xscale('log')
        ax.set_yscale('log')

    plt.tight_layout()
    plt.savefig('charts/time_complexity_analysis.png',
                dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()

def create_algorithm_comparison_plot():
    df = pd.read_csv('algorithm_comparison.csv')

    fig, axes = plt.subplots(1, 3, figsize=(18, 6))
    colors = ['#1f77b4', '#ff7f0e']

    # Time comparison
    axes[0].plot(df['Size'], df['InsertionTime'], 'o-',
                label='Insertion Sort', linewidth=3, markersize=8, color=colors[0])
    axes[0].plot(df['Size'], df['SelectionTime'], 's-',
                label='Selection Sort', linewidth=3, markersize=8, color=colors[1])
    axes[0].set_xlabel('Input Size (n)', fontsize=12)
    axes[0].set_ylabel('Time (ms)', fontsize=12)
    axes[0].set_title('Execution Time Comparison', fontsize=14, fontweight='bold')
    axes[0].legend(fontsize=11)
    axes[0].grid(True, alpha=0.3)
    axes[0].set_xscale('log')
    axes[0].set_yscale('log')

    # Comparisons
    axes[1].plot(df['Size'], df['InsertionComparisons'], 'o-',
                label='Insertion Sort', linewidth=3, markersize=8, color=colors[0])
    axes[1].plot(df['Size'], df['SelectionComparisons'], 's-',
                label='Selection Sort', linewidth=3, markersize=8, color=colors[1])
    axes[1].set_xlabel('Input Size (n)', fontsize=12)
    axes[1].set_ylabel('Number of Comparisons', fontsize=12)
    axes[1].set_title('Comparisons Count', fontsize=14, fontweight='bold')
    axes[1].legend(fontsize=11)
    axes[1].grid(True, alpha=0.3)
    axes[1].set_xscale('log')
    axes[1].set_yscale('log')

    # Swaps
    axes[2].plot(df['Size'], df['InsertionSwaps'], 'o-',
                label='Insertion Sort', linewidth=3, markersize=8, color=colors[0])
    axes[2].plot(df['Size'], df['SelectionSwaps'], 's-',
                label='Selection Sort', linewidth=3, markersize=8, color=colors[1])
    axes[2].set_xlabel('Input Size (n)', fontsize=12)
    axes[2].set_ylabel('Number of Swaps', fontsize=12)
    axes[2].set_title('Swaps Count', fontsize=14, fontweight='bold')
    axes[2].legend(fontsize=11)
    axes[2].grid(True, alpha=0.3)
    axes[2].set_xscale('log')
    axes[2].set_yscale('log')

    plt.tight_layout()
    plt.savefig('charts/algorithm_comparison.png',
                dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()

def create_optimization_plot():
    df = pd.read_csv('optimization_impact.csv')

    fig, axes = plt.subplots(1, 2, figsize=(15, 6))
    colors = ['#2ca02c', '#d62728', '#9467bd', '#8c564b']

    # Insertion Sort optimizations
    axes[0].plot(df['Size'], df['StandardInsertion'], 'o-',
                label='Standard Insertion', linewidth=3, markersize=8, color=colors[0])
    axes[0].plot(df['Size'], df['BinaryInsertion'], 's-',
                label='Binary Insertion', linewidth=3, markersize=8, color=colors[1])
    axes[0].set_xlabel('Input Size (n)', fontsize=12)
    axes[0].set_ylabel('Time (ms)', fontsize=12)
    axes[0].set_title('Insertion Sort Optimization Impact', fontsize=14, fontweight='bold')
    axes[0].legend(fontsize=11)
    axes[0].grid(True, alpha=0.3)
    axes[0].set_xscale('log')
    axes[0].set_yscale('log')

    # Selection Sort optimizations
    axes[1].plot(df['Size'], df['StandardSelection'], 'o-',
                label='Standard Selection', linewidth=3, markersize=8, color=colors[2])
    axes[1].plot(df['Size'], df['BidirectionalSelection'], 's-',
                label='Bidirectional Selection', linewidth=3, markersize=8, color=colors[3])
    axes[1].set_xlabel('Input Size (n)', fontsize=12)
    axes[1].set_ylabel('Time (ms)', fontsize=12)
    axes[1].set_title('Selection Sort Optimization Impact', fontsize=14, fontweight='bold')
    axes[1].legend(fontsize=11)
    axes[1].grid(True, alpha=0.3)
    axes[1].set_xscale('log')
    axes[1].set_yscale('log')

    plt.tight_layout()
    plt.savefig('charts/optimization_impact.png',
                dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()

def create_data_type_plot():
    df = pd.read_csv('time_complexity_data.csv')

    fig, axes = plt.subplots(1, 2, figsize=(15, 6))
    colors = ['#1f77b4', '#ff7f0e', '#2ca02c', '#d62728']

    # Insertion Sort on different data types
    for i, data_type in enumerate(['random', 'sorted', 'reverse', 'nearly']):
        data = df[(df['Algorithm'] == 'InsertionSort') & (df['DataType'] == data_type)]
        axes[0].plot(data['Size'], data['TimeMs'], 'o-',
                    label=data_type.title(), linewidth=2.5, markersize=6, color=colors[i])

    axes[0].set_xlabel('Input Size (n)', fontsize=12)
    axes[0].set_ylabel('Time (ms)', fontsize=12)
    axes[0].set_title('Insertion Sort: Performance on Different Data Types', fontsize=14, fontweight='bold')
    axes[0].legend(fontsize=11)
    axes[0].grid(True, alpha=0.3)
    axes[0].set_xscale('log')
    axes[0].set_yscale('log')

    # Selection Sort on different data types
    for i, data_type in enumerate(['random', 'sorted', 'reverse', 'nearly']):
        data = df[(df['Algorithm'] == 'SelectionSort') & (df['DataType'] == data_type)]
        axes[1].plot(data['Size'], data['TimeMs'], 's-',
                    label=data_type.title(), linewidth=2.5, markersize=6, color=colors[i])

    axes[1].set_xlabel('Input Size (n)', fontsize=12)
    axes[1].set_ylabel('Time (ms)', fontsize=12)
    axes[1].set_title('Selection Sort: Performance on Different Data Types', fontsize=14, fontweight='bold')
    axes[1].legend(fontsize=11)
    axes[1].grid(True, alpha=0.3)
    axes[1].set_xscale('log')
    axes[1].set_yscale('log')

    plt.tight_layout()
    plt.savefig('charts/data_type_performance.png',
                dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()

def create_growth_rate_plot():
    df = pd.read_csv('algorithm_comparison.csv')

    # Calculate theoretical curves
    sizes = np.array(df['Size'])
    baseline_time = df.iloc[0]['InsertionTime']
    baseline_size = sizes[0]

    n_squared = (sizes / baseline_size)**2 * baseline_time
    n_linear = (sizes / baseline_size) * baseline_time

    plt.figure(figsize=(12, 8))

    # Plot actual data
    plt.plot(df['Size'], df['InsertionTime'], 'o-',
            label='Insertion Sort (Actual)', linewidth=3, markersize=10, color='#1f77b4')
    plt.plot(df['Size'], df['SelectionTime'], 's-',
            label='Selection Sort (Actual)', linewidth=3, markersize=10, color='#ff7f0e')

    # Plot theoretical curves
    plt.plot(sizes, n_squared, '--', alpha=0.8,
            label='O(n²) Reference', linewidth=2.5, color='red')
    plt.plot(sizes, n_linear, '--', alpha=0.8,
            label='O(n) Reference', linewidth=2.5, color='green')

    plt.xlabel('Input Size (n)', fontsize=14)
    plt.ylabel('Time (ms)', fontsize=14)
    plt.title('Growth Rate Analysis: Actual vs Theoretical Complexity', fontsize=16, fontweight='bold')
    plt.legend(fontsize=12)
    plt.grid(True, alpha=0.3)
    plt.xscale('log')
    plt.yscale('log')

    # Add text annotations
    plt.text(0.02, 0.98, 'Both algorithms follow\nO(n²) growth pattern\nfor random data',
             transform=plt.gca().transAxes, fontsize=12, verticalalignment='top',
             bbox=dict(boxstyle="round,pad=0.4", facecolor="lightblue", alpha=0.8))

    plt.tight_layout()
    plt.savefig('charts/growth_rate_analysis.png',
                dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()

if __name__ == "__main__":
    create_plots()
