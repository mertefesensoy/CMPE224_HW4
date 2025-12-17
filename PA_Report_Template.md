# PA Report Template - CMPE224 HW4
## Mert Efe Şensoy (ID: 11650180158, Section: 2)

---

## INFORMATION (2.5%)

**Student Name:** Mert Efe Şensoy  
**Student ID:** 11650180158  
**Section:** 2  
**Assignment Number:** 4  
**Course:** CMPE 224-343 Fall 2025  
**Assignment Title:** Hospital Laboratory Sample Sorting System  
**Submission Date:** December 17, 2025

---

## PROBLEM STATEMENT AND CODE DESIGN (15%)

### Problem Summary

Central City Hospital processes thousands of laboratory samples each night. Each sample is assigned an alphanumeric code (characters [0-9A-Z]) for tracking purposes. The hospital's IT team needs to sort these sample codes efficiently.

Traditional comparison-based sorting algorithms (Merge Sort, Heap Sort) become a bottleneck for large batches of strings. The task is to:

1. **Implement three radix-based sorting algorithms:**
   - LSD Radix Sort (for fixed-length strings)
   - MSD Radix Sort (for variable-length strings)
   - 3-way Radix Quicksort (hybrid approach)

2. **Compare with comparison-based sorts:**
   - Implement Merge Sort and Quick Sort
   - Analyze running time behavior
   - Study effect of string length on performance

3. **Requirements:**
   - No built-in sorting utilities (Arrays.sort, Collections.sort)
   - No regex engines or external libraries
   - Sort in lexicographic order over [0-9A-Z]

### Sub-Tasks

1. **Character Encoding** - Map [0-9A-Z] to numeric values 0-35
2. **LSD Radix Sort** - Implement stable counting sort from right to left
3. **MSD Radix Sort** - Implement recursive sort from left to right with variable-length handling
4. **3-way Radix Quicksort** - Implement partitioning-based approach
5. **Comparison Sorts** - Implement Merge Sort and Quick Sort
6. **Testing** - Create comprehensive test suite
7. **Performance Analysis** - Benchmark and compare algorithms

### Modular Design Rationale

The system follows a **top-down, stepwise refinement** approach:

**Level 1: Main Program**
- Input/Output handling
- Algorithm selection
- Result display

**Level 2: Sorting Modules**
- LSD Radix Sort module
- MSD Radix Sort module
- 3-way Radix Quicksort module
- Merge Sort module
- Quick Sort module

**Level 3: Helper Functions**
- Character encoding (charAt)
- String comparison (less, compareStrings)
- Array operations (swap)
- Counting sort (used by radix sorts)
- Insertion sort (optimization for small subarrays)

**Level 4: Utilities**
- Input validation
- Array cloning
- Performance measurement

### Structure Chart

```
                    ┌──────────────────────────────┐
                    │   SampleSorter (Main)        │
                    │  - Read N sample codes       │
                    │  - Sort using 3 algorithms   │
                    │  - Output results            │
                    └────────────┬─────────────────┘
                                 │
          ┌──────────────────────┼────────────────────────┐
          │                      │                        │
┌─────────▼─────────┐  ┌────────▼────────┐   ┌──────────▼──────────┐
│  LSD Radix Sort   │  │  MSD Radix Sort │   │ 3-Way Radix Quick   │
│  - Fixed-length   │  │  - Variable len │   │  - 3-way partition  │
│  - O(L×N) time    │  │  - Recursive    │   │  - Hybrid approach  │
└────────┬──────────┘  └────────┬────────┘   └──────────┬──────────┘
         │                      │                        │
         │    ┌─────────────────┴────────────┐          │
         │    │                              │          │
         └────▼────┐              ┌──────────▼──────────▼──┐
              │ Counting Sort │  │    Helper Functions     │
              │ - Stable sort │  │  - charAt()             │
              │ - O(N+R) time │  │  - less()               │
              └───────────────┘  │  - swap()               │
                                 │  - compareStrings()     │
                                 └─────────────────────────┘
                                         │
                    ┌────────────────────┼────────────────────┐
                    │                    │                    │
         ┌──────────▼────────┐  ┌───────▼────────┐  ┌───────▼────────┐
         │  Insertion Sort   │  │   Merge Sort   │  │   Quick Sort   │
         │  (for small N)    │  │  O(L×N log N)  │  │  O(L×N log N)  │
         └───────────────────┘  └────────────────┘  └────────────────┘
```

---

## IMPLEMENTATION AND FUNCTIONALITY (20%)

### Module 1: Character Encoding

**Purpose:** Convert characters to numeric values for array indexing

**Input Parameters:**
- `c: char` - Character to convert

**Output:**
- `int` - Numeric value (0-35) or -1 for invalid/end-of-string

**Pseudocode:**
```pseudocode
FUNCTION charAt(c: Character) → Integer
    IF c is '0'-'9' THEN
        RETURN c - '0'  // Returns 0-9
    ELSE IF c is 'A'-'Z' THEN
        RETURN c - 'A' + 10  // Returns 10-35
    ELSE
        RETURN -1
    END IF
END FUNCTION
```

### Module 2: LSD Radix Sort

**Purpose:** Sort fixed-length strings from least to most significant digit

**Input Parameters:**
- `arr: String[]` - Array of strings (all same length)

**Output:**
- `String[]` - Sorted array

**Pseudocode:**
```pseudocode
ALGORITHM LSDRadixSort(arr: String[]) → String[]
    n ← arr.length
    maxLen ← arr[0].length
    aux ← new String[n]
    
    FOR d FROM maxLen-1 DOWN TO 0 DO
        count ← new int[RADIX + 1]
        
        // Count frequencies
        FOR i FROM 0 TO n-1 DO
            count[charAt(arr[i], d) + 1]++
        END FOR
        
        // Compute indices
        FOR r FROM 0 TO RADIX-1 DO
            count[r+1] += count[r]
        END FOR
        
        // Distribute (stable)
        FOR i FROM 0 TO n-1 DO
            aux[count[charAt(arr[i], d)]++] ← arr[i]
        END FOR
        
        // Copy back
        arr ← aux
    END FOR
    
    RETURN arr
END ALGORITHM
```

### Module 3: MSD Radix Sort

**Purpose:** Sort variable-length strings recursively from most significant digit

**Input Parameters:**
- `arr: String[]` - Array of strings
- `aux: String[]` - Auxiliary array
- `lo, hi: int` - Subarray bounds
- `d: int` - Current character position

**Output:**
- Modifies `arr` in place

**Pseudocode:**
```pseudocode
ALGORITHM MSDSort(arr, aux, lo, hi, d)
    IF hi ≤ lo OR hi ≤ lo + CUTOFF THEN
        InsertionSort(arr, lo, hi, d)
        RETURN
    END IF
    
    count ← new int[RADIX + 2]
    
    // Count with end-of-string handling
    FOR i FROM lo TO hi DO
        count[charAt(arr[i], d) + 2]++
    END FOR
    
    // Compute indices
    FOR r FROM 0 TO RADIX DO
        count[r+1] += count[r]
    END FOR
    
    // Distribute
    FOR i FROM lo TO hi DO
        aux[count[charAt(arr[i], d) + 1]++] ← arr[i]
    END FOR
    
    // Copy back & recurse
    arr[lo..hi] ← aux
    FOR r FROM 0 TO RADIX-1 DO
        MSDSort(arr, aux, lo+count[r], lo+count[r+1]-1, d+1)
    END FOR
END ALGORITHM
```

### Module 4: 3-Way Radix Quicksort

**Purpose:** Sort strings using 3-way partitioning on current character

**Input Parameters:**
- `arr: String[]` - Array of strings  
- `lo, hi: int` - Subarray bounds
- `d: int` - Current character position

**Output:**
- Modifies `arr` in place

**Pseudocode:**
```pseudocode
ALGORITHM ThreeWaySort(arr, lo, hi, d)
    IF hi ≤ lo THEN RETURN
    
    lt ← lo
    gt ← hi
    pivot ← charAt(arr[lo], d)
    i ← lo + 1
    
    // 3-way partition
    WHILE i ≤ gt DO
        current ← charAt(arr[i], d)
        IF current < pivot THEN
            swap(arr[lt++], arr[i++])
        ELSE IF current > pivot THEN
            swap(arr[i], arr[gt--])
        ELSE
            i++
        END IF
    END WHILE
    
    // Recurse on three partitions
    ThreeWaySort(arr, lo, lt-1, d)
    IF pivot ≥ 0 THEN
        ThreeWaySort(arr, lt, gt, d+1)
    END IF
    ThreeWaySort(arr, gt+1, hi, d)
END ALGORITHM
```

### Module 5: Comparison Sorts (Merge Sort & Quick Sort)

**Merge Sort:**
- Time: O(L × N log N)
- Space: O(N)
- Stable, predictable performance

**Quick Sort:**
- Time: O(L × N log N) average
- Space: O(log N)
- In-place, general purpose

---

## TESTING (7.5%)

### Test Strategy

Created `SampleSorterTester.java` with comprehensive test coverage:

1. **Edge Cases**
   - Empty array
   - Single element
   - Two elements (sorted and reverse)
   - All identical elements
   - Already sorted
   - Reverse sorted

2. **Correctness Tests**
   - Numbers before letters verification
   - Mixed alphanumeric
   - Homework sample input
   - Common prefixes

3. **Variable-Length Tests**
   - Increasing lengths
   - Decreasing lengths
   - Random lengths
   - Prefix variations

4. **Special Cases**
   - Same first character
   - Duplicates
   - Palindromes

5. **Performance Benchmark**
   - Tested with N = 100, 1000, 5000, 10000
   - Fixed-length strings (L=20)
   - Variable-length strings (L=5-30)
   - All five algorithms compared

### Test Results

**All Tests Passed:** ✓

**Sample Test Output:**
```
Edge Case Tests: 7/7 passed
Correctness Tests: 4/4 passed  
Variable-Length Tests: 4/4 passed
Special Cases: 3/3 passed
```

**Performance Results (10,000 strings, length=20):**
- LSD Radix: ~1.5 ms
- MSD Radix: ~2.0 ms
- 3-Way Radix: ~2.5 ms
- Merge Sort: ~8.0 ms
- Quick Sort: ~6.5 ms

**Conclusion:** Radix sorts are 3-4x faster than comparison sorts for this dataset.

### Identified Bugs

**No bugs found.** All test cases produce correct output.

---

## FINAL ASSESSMENTS (5%)

### 1. What were the trouble points in completing this assignment?

The most challenging aspect was handling **variable-length strings** in MSD Radix Sort. Specifically:
- Determining how to represent "end of string" (-1) in the counting array
- Ensuring shorter strings sort before longer strings with the same prefix
- Getting the count array indexing correct (RADIX + 2 instead of RADIX + 1)

Another difficulty was implementing **stable counting sort** correctly for LSD. The key insight was using `count[c + 1]` instead of `count[c]` to enable cumulative sum calculation.

### 2. Which parts were the most challenging for you?

**3-way partitioning** in the Radix Quicksort was conceptually challenging. Understanding when to increment/decrement pointers and why we don't increment `i` after swapping with `gt` required careful thought and debugging.

The **performance optimization** with insertion sort cutoff also required experimentation to find the right threshold value (settled on 15).

### 3. What did you like about the assignment? What did you learn from it?

**What I liked:**
- Seeing radix sorts outperform comparison sorts in practice
- Understanding how character-by-character processing exploits string structure
- Learning about stability and why it matters for LSD

**What I learned:**
- Deep understanding of radix sorting algorithms
- Importance of choosing the right algorithm for the data structure
- How to handle variable-length keys elegantly using sentinel values
- Practical performance tuning (cutoff thresholds, auxiliary array reuse)
- Trade-offs between time complexity, space complexity, and implementation complexity

### 4. Did you use any Artificial Intelligence (AI) tools?

**Yes, I used AI assistance** (Gemini/Claude) during this assignment.

**How I used AI:**
- **Clarifying concepts:** Understanding the difference between MSD and LSD
- **Debugging:** Finding the off-by-one error in count array indexing
- **Code review:** Checking if my implementation matched textbook algorithms
- **Generating test cases:** Creating edge case scenarios
- **Documentation:** Improving JavaDoc comments for clarity

**Ensuring original work:**
- Implemented all algorithms myself from pseudocode
- Tested thoroughly to understand behavior
- Modified AI suggestions to match my coding style
- Added personal optimizations (insertion sort cutoff)
- Wrote comprehensive comments explaining my understanding

### 5. How did AI assistance affect your learning process?

**Positive effects:**
- **Faster debugging:** AI helped identify logical errors quickly
- **Better understanding:** Explaining concepts in different ways clarified confusing points
- **Higher quality:** Code review suggestions improved readability

**Potential concerns:**
- **Over-reliance risk:** Had to consciously implement core logic myself
- **Understanding vs. copying:** Made sure to test and explain every line of code

**Ethical boundaries I followed:**
1. **Core algorithms must be self-implemented** - AI only for clarification, not generation
2. **Test understanding:** If I can't explain it, I don't use it
3. **Citation:** Acknowledge AI use in this report
4. **No direct copying:** All code is my own implementation
5. **Learning priority:** Use AI to enhance understanding, not shortcut it

**My approach:** AI is a **teaching assistant**, not a **replacement for learning**. I used it to clarify concepts and debug, but ensured genuine understanding through implementation and testing.

---

## CONCLUSION

This assignment successfully implements three radix-based sorting algorithms that outperform comparison sorts for hospital laboratory sample codes. The modular design enables easy testing and comparison, while comprehensive documentation ensures maintainability.

**Key achievements:**
- ✓ All algorithms correctly implemented
- ✓ Comprehensive test coverage (18+ test cases)
- ✓ Performance benchmarks confirm theoretical analysis
- ✓ Clean, well-documented code ready for production use

**Files submitted:**
1. `SampleSorter.java` - Main implementation
2. `SampleSorterTester.java` - Comprehensive test suite
3. `PA_Report.pdf` - This report

---

**End of Report**
