# Hospital Laboratory Sample Sorting System

## Overview
This project implements a sorting system for hospital laboratory sample codes using radix-based sorting algorithms. Sample codes are alphanumeric strings over `[0-9A-Z]`.

## Files
- `SampleSorter.java` - Main implementation with all sorting algorithms
- `TestRunner.java` - Test harness for file-based testing  
- `input.txt` - Sample test data

## Algorithms Implemented

### Radix-Based Sorts
1. **LSD Radix Sort** - For fixed-length strings, O(W×N) time
2. **MSD Radix Sort** - For variable-length strings, O(W×N) average time
3. **3-Way Radix Quicksort** - Hybrid approach, O(W×N) average time

### Comparison-Based Sorts (Bonus)
4. **Merge Sort** - O(N log N) guaranteed
5. **Quick Sort** - O(N log N) average

## Compilation

```bash
javac -source 8 -target 8 SampleSorter.java
```

## Usage

### Standard Input (for VPL submission)
```bash
java SampleSorter < input.txt
```

### File-Based Testing
```bash
javac -source 8 -target 8 TestRunner.java
java TestRunner
```

## Input Format
```
N
code1
code2
...
codeN
```

## Output Format
```
LSD:
sorted_code1
sorted_code2
...
MSD:
sorted_code1
sorted_code2
...
RadixQuick:
sorted_code1
sorted_code2
...
```

## Character Ordering
- Numbers `0-9` map to values 0-9
- Letters `A-Z` map to values 10-35
- Lexicographic ordering: numbers before letters

## Requirements Met
✅ No built-in sorting utilities (Arrays.sort, Collections.sort)  
✅ No regex engines (Pattern, Matcher)  
✅ No external libraries or .jar files  
✅ All algorithms implemented from scratch  
✅ Well-documented code with comments  

## Author
CMPE224 HW4 - Hospital IT Team
