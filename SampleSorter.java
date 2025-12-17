//-----------------------------------------------------
// Title: Hospital Laboratory Sample Sorting System
// Author: Mert Efe Şensoy
// ID: 11650180158
// Section: 2
// Assignment: 4
// Description: This class implements three radix-based sorting
//              algorithms (LSD, MSD, 3-way Radix Quicksort) and
//              two comparison-based sorts (Merge Sort, Quick Sort)
//              for sorting hospital laboratory sample codes.
//-----------------------------------------------------

import java.util.Scanner;

/**
 * CMPE224 HW4: Hospital Laboratory Sample Sorting System
 * 
 * This program implements three radix-based sorting algorithms for sorting
 * hospital laboratory sample codes consisting of alphanumeric characters
 * [0-9A-Z].
 * 
 * Implemented Algorithms:
 * 1. LSD Radix Sort - Least Significant Digit first (for fixed-length strings)
 * 2. MSD Radix Sort - Most Significant Digit first (for variable-length
 * strings)
 * 3. 3-way Radix Quicksort - Hybrid approach combining radix sort with
 * quicksort
 * 
 * Additionally includes comparison-based sorts for benchmarking:
 * - Merge Sort
 * - Quick Sort
 * 
 */
public class SampleSorter {

    // Radix (alphabet size): 0-9 (10) + A-Z (26) = 36 characters
    private static final int RADIX = 36;

    // Cutoff to insertion sort for small subarrays (optimization)
    private static final int INSERTION_SORT_CUTOFF = 15;

    // --------------------------------------------------------
    // Summary: Converts a character to its corresponding
    // numeric value for sorting. Maps '0'-'9' to 0-9
    // and 'A'-'Z' to 10-35.
    // Precondition: c is a char value in the range [0-9A-Z]
    // Postcondition: Returns integer 0-35 for valid chars,
    // -1 for invalid characters
    // --------------------------------------------------------
    private static int charAt(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        } else if (c >= 'A' && c <= 'Z') {
            return c - 'A' + 10;
        }
        return -1; // Invalid character
    }

    // --------------------------------------------------------
    // Summary: Gets the numeric value of character at
    // position d in string s. Returns -1 if position
    // d is beyond string length.
    // Precondition: s is a String, d is an integer >= 0
    // Postcondition: Returns 0-35 if position valid, -1 if
    // d >= s.length()
    // --------------------------------------------------------
    private static int charAt(String s, int d) {
        if (d < s.length()) {
            return charAt(s.charAt(d));
        }
        return -1;
    }

    // ========================================================================
    // LSD RADIX SORT - Least Significant Digit First
    // ========================================================================

    // --------------------------------------------------------
    // Summary: Sorts an array of fixed-length strings using
    // LSD (Least Significant Digit) radix sort.
    // Performs stable counting sort on each character
    // position from right to left.
    // Precondition: arr is an array of Strings where all
    // strings have the same length L
    // Postcondition: Array is sorted in lexicographic order.
    // Time O(W*N), Space O(N+R)
    // --------------------------------------------------------
    public static String[] lsdRadixSort(String[] arr) {
        if (arr == null || arr.length <= 1) {
            return arr;
        }

        int n = arr.length;

        // Find maximum length (all should be same for LSD)
        int maxLen = arr[0].length();

        // Create auxiliary array for stable sorting
        String[] aux = new String[n];

        // Sort by each character position from right to left (least to most
        // significant)
        for (int d = maxLen - 1; d >= 0; d--) {
            // Counting sort on character at position d

            // Count frequencies of each character value
            int[] count = new int[RADIX + 1];

            // Compute frequency counts
            for (int i = 0; i < n; i++) {
                int c = charAt(arr[i], d);
                count[c + 1]++;
            }

            // Transform counts to indices (cumulative sum)
            for (int r = 0; r < RADIX; r++) {
                count[r + 1] += count[r];
            }

            // Distribute records to auxiliary array (stable sort)
            for (int i = 0; i < n; i++) {
                int c = charAt(arr[i], d);
                aux[count[c]++] = arr[i];
            }

            // Copy back to original array
            for (int i = 0; i < n; i++) {
                arr[i] = aux[i];
            }
        }

        return arr;
    }

    // ========================================================================
    // MSD RADIX SORT - Most Significant Digit First
    // ========================================================================

    // --------------------------------------------------------
    // Summary: Sorts strings of variable length using MSD
    // (Most Significant Digit) radix sort. Uses
    // recursive partitioning from left to right.
    // Precondition: arr is an array of Strings of any length
    // Postcondition: Array is sorted in lexicographic order.
    // Handles variable-length strings correctly.
    // Time O(W*N) avg, Space O(N+R*W)
    // --------------------------------------------------------
    public static String[] msdRadixSort(String[] arr) {
        if (arr == null || arr.length <= 1) {
            return arr;
        }

        String[] aux = new String[arr.length];
        msdSort(arr, aux, 0, arr.length - 1, 0);
        return arr;
    }

    // --------------------------------------------------------
    // Summary: Recursive helper for MSD radix sort. Sorts
    // subarray arr[lo..hi] based on characters
    // from position d onward.
    // Precondition: arr and aux are valid arrays, lo <= hi,
    // d >= 0
    // Postcondition: Subarray arr[lo..hi] is sorted from
    // position d onward
    // --------------------------------------------------------
    private static void msdSort(String[] arr, String[] aux, int lo, int hi, int d) {
        // Use insertion sort for small subarrays (optimization)
        if (hi <= lo + INSERTION_SORT_CUTOFF) {
            insertionSort(arr, lo, hi, d);
            return;
        }

        // Count frequencies (including -1 for end-of-string)
        int[] count = new int[RADIX + 2];

        // Compute frequency counts
        for (int i = lo; i <= hi; i++) {
            int c = charAt(arr[i], d);
            count[c + 2]++;
        }

        // Transform counts to indices
        for (int r = 0; r < RADIX + 1; r++) {
            count[r + 1] += count[r];
        }

        // Distribute
        for (int i = lo; i <= hi; i++) {
            int c = charAt(arr[i], d);
            aux[count[c + 1]++] = arr[i];
        }

        // Copy back
        for (int i = lo; i <= hi; i++) {
            arr[i] = aux[i - lo];
        }

        // Recursively sort for each character value
        // Note: strings that ended (charAt returned -1) are already in correct position
        for (int r = 0; r < RADIX; r++) {
            msdSort(arr, aux, lo + count[r], lo + count[r + 1] - 1, d + 1);
        }
    }

    // --------------------------------------------------------
    // Summary: Performs insertion sort on subarray arr[lo..hi]
    // starting comparison from character position d.
    // Used for small subarrays (optimization).
    // Precondition: arr is valid array, lo <= hi, d >= 0
    // Postcondition: Subarray arr[lo..hi] is sorted from
    // position d onward
    // --------------------------------------------------------
    private static void insertionSort(String[] arr, int lo, int hi, int d) {
        for (int i = lo + 1; i <= hi; i++) {
            for (int j = i; j > lo && less(arr[j], arr[j - 1], d); j--) {
                swap(arr, j, j - 1);
            }
        }
    }

    // --------------------------------------------------------
    // Summary: Compares two strings lexicographically starting
    // from character position d.
    // Precondition: s1 and s2 are Strings, d >= 0
    // Postcondition: Returns true if s1 < s2 from position d,
    // false otherwise
    // --------------------------------------------------------
    private static boolean less(String s1, String s2, int d) {
        int len1 = s1.length();
        int len2 = s2.length();
        int minLen = Math.min(len1, len2);

        for (int i = d; i < minLen; i++) {
            int c1 = charAt(s1.charAt(i));
            int c2 = charAt(s2.charAt(i));
            if (c1 < c2)
                return true;
            if (c1 > c2)
                return false;
        }

        // If all characters match up to minLen, shorter string comes first
        return len1 < len2;
    }

    // --------------------------------------------------------
    // Summary: Swaps two elements at positions i and j in
    // the given array.
    // Precondition: arr is a valid String array, 0 <= i < arr.length,
    // 0 <= j < arr.length
    // Postcondition: Elements at positions i and j are exchanged
    // --------------------------------------------------------
    private static void swap(String[] arr, int i, int j) {
        String temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    // ========================================================================
    // 3-WAY RADIX QUICKSORT
    // ========================================================================

    // --------------------------------------------------------
    // Summary: Sorts strings using 3-way radix quicksort.
    // Partitions array into <, =, > groups based on
    // character at current position, then recurses.
    // Precondition: arr is an array of Strings
    // Postcondition: Array is sorted in lexicographic order.
    // Time O(W*N) avg, O(W*N^2) worst
    // Space O(W + log N)
    // --------------------------------------------------------
    public static String[] threeWayRadixQuicksort(String[] arr) {
        if (arr == null || arr.length <= 1) {
            return arr;
        }

        threeWaySort(arr, 0, arr.length - 1, 0);
        return arr;
    }

    // --------------------------------------------------------
    // Summary: Recursive helper for 3-way radix quicksort.
    // Partitions arr[lo..hi] into 3 groups by
    // character at position d, then recurses.
    // Precondition: arr is valid array, lo <= hi, d >= 0
    // Postcondition: Subarray arr[lo..hi] is sorted from
    // position d onwards
    // --------------------------------------------------------
    private static void threeWaySort(String[] arr, int lo, int hi, int d) {
        if (hi <= lo) {
            return;
        }

        // Use insertion sort for small subarrays
        if (hi <= lo + INSERTION_SORT_CUTOFF) {
            insertionSort(arr, lo, hi, d);
            return;
        }

        // 3-way partitioning
        int lt = lo; // arr[lo..lt-1] < pivot
        int gt = hi; // arr[gt+1..hi] > pivot
        int pivot = charAt(arr[lo], d); // pivot character
        int i = lo + 1; // current element

        while (i <= gt) {
            int current = charAt(arr[i], d);

            if (current < pivot) {
                // Current element < pivot, swap with lt partition
                swap(arr, lt++, i++);
            } else if (current > pivot) {
                // Current element > pivot, swap with gt partition
                swap(arr, i, gt--);
            } else {
                // Current element == pivot, move to next
                i++;
            }
        }

        // Now array is partitioned:
        // arr[lo...lt-1] < pivot
        // arr[lt...gt] == pivot
        // arr[gt+1...hi] > pivot

        // Recursively sort the three partitions
        threeWaySort(arr, lo, lt - 1, d); // Sort < partition at same position

        if (pivot >= 0) {
            // Sort = partition at next position (if not end-of-string)
            threeWaySort(arr, lt, gt, d + 1);
        }

        threeWaySort(arr, gt + 1, hi, d); // Sort > partition at same position
    }

    // ========================================================================
    // COMPARISON-BASED SORTING ALGORITHMS (for comparison)
    // ========================================================================

    // --------------------------------------------------------
    // Summary: Sorts an array using merge sort algorithm.
    // Divides array recursively and merges sorted
    // halves.
    // Precondition: arr is an array of Strings
    // Postcondition: Array is sorted in lexicographic order.
    // Time O(N log N), Space O(N)
    // --------------------------------------------------------
    public static String[] mergeSort(String[] arr) {
        if (arr == null || arr.length <= 1) {
            return arr;
        }

        String[] aux = new String[arr.length];
        mergeSortHelper(arr, aux, 0, arr.length - 1);
        return arr;
    }

    // --------------------------------------------------------
    // Summary: Recursive helper for merge sort. Divides
    // subarray arr[lo..hi] and merges sorted halves.
    // Precondition: arr and aux are valid arrays, lo <= hi
    // Postcondition: Subarray arr[lo..hi] is sorted
    // --------------------------------------------------------
    private static void mergeSortHelper(String[] arr, String[] aux, int lo, int hi) {
        if (hi <= lo) {
            return;
        }

        int mid = lo + (hi - lo) / 2;

        // Sort left and right halves
        mergeSortHelper(arr, aux, lo, mid);
        mergeSortHelper(arr, aux, mid + 1, hi);

        // Merge the sorted halves
        merge(arr, aux, lo, mid, hi);
    }

    // --------------------------------------------------------
    // Summary: Merges two sorted subarrays arr[lo..mid] and
    // arr[mid+1..hi] into a single sorted subarray.
    // Precondition: arr[lo..mid] and arr[mid+1..hi] are sorted,
    // aux is auxiliary array
    // Postcondition: arr[lo..hi] is sorted
    // --------------------------------------------------------
    private static void merge(String[] arr, String[] aux, int lo, int mid, int hi) {
        // Copy to auxiliary array
        for (int k = lo; k <= hi; k++) {
            aux[k] = arr[k];
        }

        // Merge back to arr
        int i = lo;
        int j = mid + 1;

        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                // Left half exhausted
                arr[k] = aux[j++];
            } else if (j > hi) {
                // Right half exhausted
                arr[k] = aux[i++];
            } else if (compareStrings(aux[j], aux[i]) < 0) {
                // Right element is smaller
                arr[k] = aux[j++];
            } else {
                // Left element is smaller or equal
                arr[k] = aux[i++];
            }
        }
    }

    // --------------------------------------------------------
    // Summary: Sorts an array using quicksort algorithm with
    // partitioning around a pivot element.
    // Precondition: arr is an array of Strings
    // Postcondition: Array is sorted in lexicographic order.
    // Time O(N log N) avg, O(N^2) worst
    // --------------------------------------------------------
    public static String[] quickSort(String[] arr) {
        if (arr == null || arr.length <= 1) {
            return arr;
        }

        quickSortHelper(arr, 0, arr.length - 1);
        return arr;
    }

    // --------------------------------------------------------
    // Summary: Recursive helper for quicksort. Partitions
    // subarray arr[lo..hi] and sorts partitions.
    // Precondition: arr is valid array, lo <= hi
    // Postcondition: Subarray arr[lo..hi] is sorted
    // --------------------------------------------------------
    private static void quickSortHelper(String[] arr, int lo, int hi) {
        if (hi <= lo) {
            return;
        }

        // Partition and get pivot position
        int pivotIndex = partition(arr, lo, hi);

        // Recursively sort partitions
        quickSortHelper(arr, lo, pivotIndex - 1);
        quickSortHelper(arr, pivotIndex + 1, hi);
    }

    // --------------------------------------------------------
    // Summary: Partitions array around a pivot element.
    // Elements < pivot move left, > pivot move right.
    // Precondition: arr is valid array, lo <= hi
    // Postcondition: Returns final position j of pivot where
    // arr[lo..j-1] <= arr[j] <= arr[j+1..hi]
    // --------------------------------------------------------
    private static int partition(String[] arr, int lo, int hi) {
        // Use first element as pivot
        String pivot = arr[lo];
        int i = lo + 1;
        int j = hi;

        while (true) {
            // Find element on left to swap
            while (i <= j && compareStrings(arr[i], pivot) < 0) {
                i++;
            }

            // Find element on right to swap
            while (j >= i && compareStrings(arr[j], pivot) > 0) {
                j--;
            }

            // Check if pointers cross
            if (i >= j) {
                break;
            }

            // Swap elements
            swap(arr, i, j);
        }

        // Put pivot in final position
        swap(arr, lo, j);

        return j;
    }

    // --------------------------------------------------------
    // Summary: Compares two strings lexicographically using
    // custom character ordering [0-9A-Z].
    // Precondition: s1 and s2 are Strings
    // Postcondition: Returns negative if s1 < s2, positive if
    // s1 > s2, zero if equal
    // --------------------------------------------------------
    private static int compareStrings(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();
        int minLen = Math.min(len1, len2);

        for (int i = 0; i < minLen; i++) {
            int c1 = charAt(s1.charAt(i));
            int c2 = charAt(s2.charAt(i));

            if (c1 != c2) {
                return c1 - c2;
            }
        }

        // All characters match up to minLen, compare lengths
        return len1 - len2;
    }

    // ========================================================================
    // MAIN PROGRAM
    // ========================================================================

    // --------------------------------------------------------
    // Summary: Main entry point. Reads N sample codes from
    // standard input, sorts using all three radix
    // algorithms, and outputs results.
    // Precondition: Input has integer N followed by N strings
    // Postcondition: Outputs sorted results in three sections:
    // LSD, MSD, and RadixQuick
    // --------------------------------------------------------
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Read number of sample codes
        int n = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        // Read sample codes
        String[] codes = new String[n];
        for (int i = 0; i < n; i++) {
            codes[i] = scanner.nextLine().trim();
        }

        scanner.close();

        // Create copies for each sorting algorithm
        String[] lsdArray = codes.clone();
        String[] msdArray = codes.clone();
        String[] radixQuickArray = codes.clone();

        // Sort using different algorithms
        lsdRadixSort(lsdArray);
        msdRadixSort(msdArray);
        threeWayRadixQuicksort(radixQuickArray);

        // Output results
        System.out.println("LSD:");
        for (String code : lsdArray) {
            System.out.println(code);
        }

        System.out.println("MSD:");
        for (String code : msdArray) {
            System.out.println(code);
        }

        System.out.println("RadixQuick:");
        for (String code : radixQuickArray) {
            System.out.println(code);
        }
    }
}
