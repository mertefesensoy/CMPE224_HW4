# Pseudocode for Radix Sorting Algorithms
## CMPE224 HW4 - Mert Efe Şensoy (11650180158)

---

## 1. LSD Radix Sort (Least Significant Digit First)

### Purpose
Sort an array of N strings of fixed length L using stable counting sort on each character position from right to left.

### Algorithm

```pseudocode
ALGORITHM LSDRadixSort(arr: Array of String) → Array of String
    // Precondition: All strings in arr have the same length L
    // Postcondition: arr is sorted in lexicographic order
    
    IF arr is null OR arr.length ≤ 1 THEN
        RETURN arr
    END IF
    
    n ← arr.length
    maxLen ← arr[0].length
    aux ← new Array of String[n]
    
    // Process each character position from right to left
    FOR d FROM maxLen-1 DOWN TO 0 DO
        // Perform counting sort on character at position d
        count ← new Array of Integer[RADIX + 1]  // RADIX = 36
        
        // Step 1: Count frequencies
        FOR i FROM 0 TO n-1 DO
            c ← getCharValue(arr[i], d)  // Get numeric value 0-35
            count[c + 1] ← count[c + 1] + 1
        END FOR
        
        // Step 2: Compute cumulative counts (transform to indices)
        FOR r FROM 0 TO RADIX-1 DO
            count[r + 1] ← count[r + 1] + count[r]
        END FOR
        
        // Step 3: Distribute to auxiliary array (stable)
        FOR i FROM 0 TO n-1 DO
            c ← getCharValue(arr[i], d)
            aux[count[c]] ← arr[i]
            count[c] ← count[c] + 1
        END FOR
        
        // Step 4: Copy back to original array
        FOR i FROM 0 TO n-1 DO
            arr[i] ← aux[i]
        END FOR
    END FOR
    
    RETURN arr
END ALGORITHM

// Helper Function
FUNCTION getCharValue(c: Character) → Integer
    // Precondition: c is in [0-9A-Z]
    // Postcondition: Returns numeric value 0-35
    
    IF c is digit '0'-'9' THEN
        RETURN c - '0'  // Returns 0-9
    ELSE IF c is letter 'A'-'Z' THEN
        RETURN c - 'A' + 10  // Returns 10-35
    ELSE
        RETURN -1  // Invalid character
    END IF
END FUNCTION

FUNCTION getCharValue(s: String, d: Integer) → Integer
    // Precondition: s is a string, d is position index
    // Postcondition: Returns character value at position d, or -1 if out of bounds
    
    IF d < s.length THEN
        RETURN getCharValue(s[d])
    ELSE
        RETURN -1  // End of string
    END IF
END FUNCTION
```

### Time Complexity
- Each pass: O(N + R) where R = RADIX = 36
- Total passes: L (string length)
- **Overall: O(L × (N + R)) = O(L × N)** since R is constant

### Space Complexity
- Auxiliary array: O(N)
- Count array: O(R) = O(1) since R is constant
- **Overall: O(N)**

---

## 2. MSD Radix Sort (Most Significant Digit First)

### Purpose
Sort an array of N strings of variable length using recursive partitioning from left to right.

### Algorithm

```pseudocode
ALGORITHM MSDRadixSort(arr: Array of String) → Array of String
    // Precondition: arr contains strings of any length
    // Postcondition: arr is sorted in lexicographic order
    
    IF arr is null OR arr.length ≤ 1 THEN
        RETURN arr
    END IF
    
    aux ← new Array of String[arr.length]
    MSDSort(arr, aux, 0, arr.length - 1, 0)
    RETURN arr
END ALGORITHM

ALGORITHM MSDSort(arr: Array, aux: Array, lo: Integer, hi: Integer, d: Integer)
    // Precondition: lo ≤ hi, d ≥ 0
    // Postcondition: arr[lo..hi] is sorted based on characters from position d onward
    
    // Base case 1: Single or no element
    IF hi ≤ lo THEN
        RETURN
    END IF
    
    // Optimization: Use insertion sort for small subarrays
    CUTOFF ← 15
    IF hi ≤ lo + CUTOFF THEN
        InsertionSort(arr, lo, hi, d)
        RETURN
    END IF
    
    // Count frequencies for characters at position d
    count ← new Array of Integer[RADIX + 2]  // +2 for end-of-string handling
    
    // Step 1: Count frequencies
    FOR i FROM lo TO hi DO
        c ← getCharValue(arr[i], d)  // Returns -1 if d ≥ length
        count[c + 2] ← count[c + 2] + 1  // Shift by 2
    END FOR
    
    // Step 2: Compute cumulative counts
    FOR r FROM 0 TO RADIX DO
        count[r + 1] ← count[r + 1] + count[r]
    END FOR
    
    // Step 3: Distribute to auxiliary array
    FOR i FROM lo TO hi DO
        c ← getCharValue(arr[i], d)
        aux[count[c + 1]] ← arr[i]
        count[c + 1] ← count[c + 1] + 1
    END FOR
    
    // Step 4: Copy back
    FOR i FROM lo TO hi DO
        arr[i] ← aux[i - lo]
    END FOR
    
    // Step 5: Recursively sort each partition
    FOR r FROM 0 TO RADIX - 1 DO
        // Sort strings with character value r at next position
        MSDSort(arr, aux, lo + count[r], lo + count[r+1] - 1, d + 1)
    END FOR
END ALGORITHM

ALGORITHM InsertionSort(arr: Array, lo: Integer, hi: Integer, d: Integer)
    // Precondition: lo ≤ hi, d ≥ 0
    // Postcondition: arr[lo..hi] is sorted from position d onward
    
    FOR i FROM lo + 1 TO hi DO
        FOR j FROM i DOWN TO lo + 1 DO
            IF less(arr[j], arr[j-1], d) THEN
                swap(arr[j], arr[j-1])
            ELSE
                BREAK  // Inner loop
            END IF
        END FOR
    END FOR
END ALGORITHM

FUNCTION less(s1: String, s2: String, d: Integer) → Boolean
    // Compare strings starting from position d
    
    len1 ← s1.length
    len2 ← s2.length
    minLen ← min(len1, len2)
    
    FOR i FROM d TO minLen - 1 DO
        c1 ← getCharValue(s1[i])
        c2 ← getCharValue(s2[i])
        IF c1 < c2 THEN
            RETURN true
        ELSE IF c1 > c2 THEN
            RETURN false
        END IF
    END FOR
    
    // All characters match; shorter string comes first
    RETURN len1 < len2
END FUNCTION
```

### Time Complexity
- Average case: **O(L × N)** where L is average string length
- Worst case: **O(L × N × log N)** (all strings have same long prefix)

### Space Complexity
- Auxiliary array: O(N)
- Recursion depth: O(L)
- Count arrays: O(R × L)
- **Overall: O(N + R × L)**

---

## 3. Three-Way Radix Quicksort

### Purpose
Sort strings using 3-way partitioning based on characters at current position, combining quicksort and radix sort.

### Algorithm

```pseudocode
ALGORITHM ThreeWayRadixQuicksort(arr: Array of String) → Array of String
    // Precondition: arr contains strings of any length
    // Postcondition: arr is sorted in lexicographic order
    
    IF arr is null OR arr.length ≤ 1 THEN
        RETURN arr
    END IF
    
    ThreeWaySort(arr, 0, arr.length - 1, 0)
    RETURN arr
END ALGORITHM

ALGORITHM ThreeWaySort(arr: Array, lo: Integer, hi: Integer, d: Integer)
    // Precondition: lo ≤ hi, d ≥ 0
    // Postcondition: arr[lo..hi] is sorted from position d onward
    
    // Base case
    IF hi ≤ lo THEN
        RETURN
    END IF
    
    // Optimization: Use insertion sort for small subarrays
    CUTOFF ← 15
    IF hi ≤ lo + CUTOFF THEN
        InsertionSort(arr, lo, hi, d)
        RETURN
    END IF
    
    // 3-way partitioning
    lt ← lo                          // Boundary of < partition
    gt ← hi                          // Boundary of > partition
    pivot ← getCharValue(arr[lo], d) // Pivot character value
    i ← lo + 1                       // Current element
    
    // Partition into three groups
    WHILE i ≤ gt DO
        current ← getCharValue(arr[i], d)
        
        IF current < pivot THEN
            // Element belongs to < partition
            swap(arr[lt], arr[i])
            lt ← lt + 1
            i ← i + 1
        ELSE IF current > pivot THEN
            // Element belongs to > partition
            swap(arr[i], arr[gt])
            gt ← gt - 1
            // Don't increment i (need to examine swapped element)
        ELSE
            // Element equals pivot
            i ← i + 1
        END IF
    END WHILE
    
    // Result: arr[lo..lt-1] < pivot
    //         arr[lt..gt] == pivot
    //         arr[gt+1..hi] > pivot
    
    // Recursively sort three partitions
    ThreeWaySort(arr, lo, lt - 1, d)  // Sort < partition at same position
    
    IF pivot ≥ 0 THEN
        // Sort = partition at next position (if not end-of-string)
        ThreeWaySort(arr, lt, gt, d + 1)
    END IF
    
    ThreeWaySort(arr, gt + 1, hi, d)  // Sort > partition at same position
END ALGORITHM

PROCEDURE swap(a: String, b: String)
    // Precondition: a and b are string variables
    // Postcondition: Values of a and b are exchanged
    
    temp ← a
    a ← b
    b ← temp
END PROCEDURE
```

### Time Complexity
- Average case: **O(L × N)** where L is average string length
- Worst case: **O(L × N²)** (poor pivot choices, highly skewed partitions)
- Best case: **O(N)** (all strings identical or very similar)

### Space Complexity
- Recursion depth: O(L + log N)
- No auxiliary arrays needed (in-place partitioning)
- **Overall: O(L + log N)**

---

## 4. Comparison: Why Radix Sorts Are Faster

### Traditional Comparison Sort (e.g., Merge Sort)
```pseudocode
ALGORITHM MergeSort(arr: Array of String) → Array of String
    IF arr.length ≤ 1 THEN
        RETURN arr
    END IF
    
    mid ← arr.length / 2
    left ← MergeSort(arr[0..mid-1])
    right ← MergeSort(arr[mid..end])
    
    RETURN Merge(left, right)
END ALGORITHM

// Each merge requires string comparisons
// Each comparison: O(L) time to compare characters
// Total comparisons: O(N log N)
// Total time: O(L × N log N)
```

**Key Difference**: 
- Comparison sorts: O(L × N log N) - must compare entire strings
- Radix sorts: O(L × N) - process one character position at a time
- **For large N, radix sorts are asymptotically faster!**

---

## Summary

| Algorithm | Time (Average) | Space | Best For |
|-----------|---------------|-------|----------|
| LSD Radix | O(L×N) | O(N) | Fixed-length strings |
| MSD Radix | O(L×N) | O(N+R×L) | Variable-length strings |
| 3-Way Radix | O(L×N) | O(L+log N) | Common prefixes, duplicates |
| Merge Sort | O(L×N×log N) | O(N) | Guaranteed performance |
| Quick Sort | O(L×N×log N) | O(log N) | General purpose |

Where:
- N = number of strings
- L = average string length
- R = radix (alphabet size = 36)
