//-----------------------------------------------------
// Title: Comprehensive Sample Sorter Tester
// Author: Mert Efe Şensoy
// ID: 11650180158
// Section: 2
// Assignment: 4
// Description: This class provides comprehensive testing for
//              all sorting algorithms including edge cases,
//              correctness verification, and performance benchmarking.
//-----------------------------------------------------

import java.util.Random;

/**
 * Comprehensive tester class for SampleSorter.
 * Tests all three radix-based algorithms and comparison-based sorts
 * with various test cases including edge cases and performance benchmarks.
 */
public class SampleSorterTester {

    // ANSI color codes for better output readability
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final String ANSI_CYAN = "\u001B[36m";

    private static int testsPassed = 0;
    private static int totalTests = 0;

    /**
     * Main method - runs all tests
     */
    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("  CMPE224 HW4: Hospital Laboratory Sample Sorting System - Comprehensive Tests");
        System.out.println("  Author: Mert Efe Şensoy (ID: 11650180158)");
        System.out.println("================================================================================\n");

        // Run all test suites
        testEdgeCases();
        testCorrectness();
        testVariableLengthStrings();
        testSpecialCases();
        performanceBenchmark();

        // Print summary
        printSummary();
    }

    /**
     * Tests edge cases: empty arrays, single elements, duplicates, etc.
     */
    private static void testEdgeCases() {
        printSectionHeader("Edge Case Tests");

        // Test 1: Empty array
        testAlgorithm("Empty Array", new String[] {});

        // Test 2: Single element
        testAlgorithm("Single Element", new String[] { "A" });

        // Test 3: Two elements (already sorted)
        testAlgorithm("Two Elements (sorted)", new String[] { "A", "B" });

        // Test 4: Two elements (reverse sorted)
        testAlgorithm("Two Elements (reverse)", new String[] { "B", "A" });

        // Test 5: All identical elements
        testAlgorithm("All Identical", new String[] { "AAA", "AAA", "AAA", "AAA" });

        // Test 6: Already sorted
        testAlgorithm("Already Sorted", new String[] { "0000", "AAAA", "BBBB", "ZZZZ" });

        // Test 7: Reverse sorted
        testAlgorithm("Reverse Sorted", new String[] { "ZZZZ", "BBBB", "AAAA", "0000" });

        System.out.println();
    }

    /**
     * Tests correctness with various inputs
     */
    private static void testCorrectness() {
        printSectionHeader("Correctness Tests");

        // Test 1: Numbers vs Letters (numbers should come first)
        testAlgorithm("Numbers Before Letters",
                new String[] { "Z", "A", "9", "0" },
                new String[] { "0", "9", "A", "Z" });

        // Test 2: Mixed alphanumeric
        testAlgorithm("Mixed Alphanumeric",
                new String[] { "A1", "1A", "AA", "11" },
                new String[] { "11", "1A", "A1", "AA" });

        // Test 3: Sample from homework
        testAlgorithm("Homework Sample",
                new String[] { "A9Z13B2024QWER1234X", "LAB2025XYZ900ABCD77", "0001AB99TTQPL9988ZZ",
                        "Z0Z0Z0A1B2C3D4E5F6G", "A9Z130GGTT229QWER00" },
                new String[] { "0001AB99TTQPL9988ZZ", "A9Z130GGTT229QWER00", "A9Z13B2024QWER1234X",
                        "LAB2025XYZ900ABCD77", "Z0Z0Z0A1B2C3D4E5F6G" });

        // Test 4: Common prefixes
        testAlgorithm("Common Prefixes",
                new String[] { "ABC123", "ABC", "ABC12", "AB", "ABCD" },
                new String[] { "AB", "ABC", "ABC12", "ABC123", "ABCD" });

        System.out.println();
    }

    /**
     * Tests variable-length string handling (MSD and 3-way)
     */
    private static void testVariableLengthStrings() {
        printSectionHeader("Variable-Length String Tests");

        // Test 1: Various lengths
        String[] input1 = { "A", "AAA", "AA", "AAAA" };
        String[] expected1 = { "A", "AA", "AAA", "AAAA" };
        testMSDAndRadixQuick("Increasing Lengths", input1, expected1);

        // Test 2: Decreasing lengths
        String[] input2 = { "AAAA", "AAA", "AA", "A" };
        String[] expected2 = { "A", "AA", "AAA", "AAAA" };
        testMSDAndRadixQuick("Decreasing Lengths", input2, expected2);

        // Test 3: Random lengths
        String[] input3 = { "Z", "AA", "B", "AAA", "C", "A" };
        String[] expected3 = { "A", "AA", "AAA", "B", "C", "Z" };
        testMSDAndRadixQuick("Random Lengths", input3, expected3);

        // Test 4: Short vs long with same prefix
        String[] input4 = { "LAB", "LAB2025", "LAB000", "L", "LABORATORY" };
        String[] expected4 = { "L", "LAB", "LAB000", "LAB2025", "LABORATORY" };
        testMSDAndRadixQuick("Prefix Variations", input4, expected4);

        System.out.println();
    }

    /**
     * Tests special patterns and corner cases
     */
    private static void testSpecialCases() {
        printSectionHeader("Special Case Tests");

        // Test 1: All start with same character
        testAlgorithm("Same First Character",
                new String[] { "A999", "A111", "A555", "A222" },
                new String[] { "A111", "A222", "A555", "A999" });

        // Test 2: Duplicates
        testAlgorithm("With Duplicates",
                new String[] { "ABC", "DEF", "ABC", "GHI", "DEF" },
                new String[] { "ABC", "ABC", "DEF", "DEF", "GHI" });

        // Test 3: Palindromes
        testAlgorithm("Palindromes",
                new String[] { "ABA", "AAA", "ACA", "A" },
                new String[] { "A", "AAA", "ABA", "ACA" });

        System.out.println();
    }

    /**
     * Performance benchmark comparing all algorithms
     */
    private static void performanceBenchmark() {
        printSectionHeader("Performance Benchmark");

        int[] sizes = { 100, 1000, 5000, 10000 };
        int stringLength = 20;

        System.out.println("Testing with fixed-length strings (length=" + stringLength + "):\n");
        System.out.println("N\t\tLSD (ms)\tMSD (ms)\t3-Way (ms)\tMerge (ms)\tQuick (ms)");
        System.out.println("--------------------------------------------------------------------------------");

        for (int n : sizes) {
            // Generate random test data
            String[] data = generateRandomCodes(n, stringLength, stringLength);

            // Measure LSD Radix Sort
            long lsdTime = measureTime(() -> SampleSorter.lsdRadixSort(data.clone()));

            // Measure MSD Radix Sort
            long msdTime = measureTime(() -> SampleSorter.msdRadixSort(data.clone()));

            // Measure 3-Way Radix Quicksort
            long radixQuickTime = measureTime(() -> SampleSorter.threeWayRadixQuicksort(data.clone()));

            // Measure Merge Sort
            long mergeTime = measureTime(() -> SampleSorter.mergeSort(data.clone()));

            // Measure Quick Sort
            long quickTime = measureTime(() -> SampleSorter.quickSort(data.clone()));

            System.out.printf("%d\t\t%.2f\t\t%.2f\t\t%.2f\t\t%.2f\t\t%.2f\n",
                    n, lsdTime / 1e6, msdTime / 1e6, radixQuickTime / 1e6, mergeTime / 1e6, quickTime / 1e6);
        }

        System.out.println("\nTesting with variable-length strings (length 5-30):\n");
        System.out.println("N\t\tMSD (ms)\t3-Way (ms)\tMerge (ms)\tQuick (ms)");
        System.out.println("------------------------------------------------------------------------");

        for (int n : sizes) {
            // Generate random variable-length test data
            String[] data = generateRandomCodes(n, 5, 30);

            // Measure MSD Radix Sort
            long msdTime = measureTime(() -> SampleSorter.msdRadixSort(data.clone()));

            // Measure 3-Way Radix Quicksort
            long radixQuickTime = measureTime(() -> SampleSorter.threeWayRadixQuicksort(data.clone()));

            // Measure Merge Sort
            long mergeTime = measureTime(() -> SampleSorter.mergeSort(data.clone()));

            // Measure Quick Sort
            long quickTime = measureTime(() -> SampleSorter.quickSort(data.clone()));

            System.out.printf("%d\t\t%.2f\t\t%.2f\t\t%.2f\t\t%.2f\n",
                    n, msdTime / 1e6, radixQuickTime / 1e6, mergeTime / 1e6, quickTime / 1e6);
        }

        System.out.println();
    }

    /**
     * Tests an algorithm with expected output
     */
    private static void testAlgorithm(String testName, String[] input, String[] expected) {
        totalTests++;

        // Test LSD (only if all strings same length)
        boolean sameLengthLSD = allSameLength(input);
        boolean lsdPass = true;
        if (sameLengthLSD && input.length > 0) {
            String[] result = SampleSorter.lsdRadixSort(input.clone());
            lsdPass = arraysEqual(result, expected);
        }

        // Test MSD
        String[] msdResult = SampleSorter.msdRadixSort(input.clone());
        boolean msdPass = arraysEqual(msdResult, expected);

        // Test 3-Way Radix Quicksort
        String[] radixQuickResult = SampleSorter.threeWayRadixQuicksort(input.clone());
        boolean radixQuickPass = arraysEqual(radixQuickResult, expected);

        boolean allPass = (!sameLengthLSD || lsdPass) && msdPass && radixQuickPass;

        if (allPass) {
            testsPassed++;
            System.out.println(ANSI_GREEN + "✓ PASS" + ANSI_RESET + " - " + testName);
        } else {
            System.out.println(ANSI_RED + "✗ FAIL" + ANSI_RESET + " - " + testName);
            if (sameLengthLSD && !lsdPass)
                System.out.println("  LSD failed");
            if (!msdPass)
                System.out.println("  MSD failed");
            if (!radixQuickPass)
                System.out.println("  3-Way Radix Quicksort failed");
        }
    }

    /**
     * Tests an algorithm with auto-generated expected output
     */
    private static void testAlgorithm(String testName, String[] input) {
        // Use MSD as reference (it handles all cases)
        String[] expected = SampleSorter.msdRadixSort(input.clone());
        testAlgorithm(testName, input, expected);
    }

    /**
     * Tests only MSD and 3-Way Radix Quicksort (for variable-length strings)
     */
    private static void testMSDAndRadixQuick(String testName, String[] input, String[] expected) {
        totalTests++;

        // Test MSD
        String[] msdResult = SampleSorter.msdRadixSort(input.clone());
        boolean msdPass = arraysEqual(msdResult, expected);

        // Test 3-Way Radix Quicksort
        String[] radixQuickResult = SampleSorter.threeWayRadixQuicksort(input.clone());
        boolean radixQuickPass = arraysEqual(radixQuickResult, expected);

        boolean allPass = msdPass && radixQuickPass;

        if (allPass) {
            testsPassed++;
            System.out.println(ANSI_GREEN + "✓ PASS" + ANSI_RESET + " - " + testName + " (MSD & 3-Way)");
        } else {
            System.out.println(ANSI_RED + "✗ FAIL" + ANSI_RESET + " - " + testName);
            if (!msdPass)
                System.out.println("  MSD failed");
            if (!radixQuickPass)
                System.out.println("  3-Way Radix Quicksort failed");
        }
    }

    /**
     * Generates random sample codes
     */
    private static String[] generateRandomCodes(int count, int minLength, int maxLength) {
        Random rand = new Random(42); // Fixed seed for reproducibility
        String[] codes = new String[count];
        String alphabet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

        for (int i = 0; i < count; i++) {
            int length = minLength + rand.nextInt(maxLength - minLength + 1);
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < length; j++) {
                sb.append(alphabet.charAt(rand.nextInt(alphabet.length())));
            }
            codes[i] = sb.toString();
        }

        return codes;
    }

    /**
     * Measures execution time of a sorting operation
     */
    private static long measureTime(Runnable sortOperation) {
        long start = System.nanoTime();
        sortOperation.run();
        long end = System.nanoTime();
        return end - start;
    }

    /**
     * Checks if all strings in array have the same length
     */
    private static boolean allSameLength(String[] arr) {
        if (arr.length <= 1)
            return true;
        int length = arr[0].length();
        for (String s : arr) {
            if (s.length() != length)
                return false;
        }
        return true;
    }

    /**
     * Checks if two arrays are equal
     */
    private static boolean arraysEqual(String[] arr1, String[] arr2) {
        if (arr1.length != arr2.length)
            return false;
        for (int i = 0; i < arr1.length; i++) {
            if (!arr1[i].equals(arr2[i]))
                return false;
        }
        return true;
    }

    /**
     * Prints a section header
     */
    private static void printSectionHeader(String title) {
        System.out
                .println(ANSI_CYAN + "═══════════════════════════════════════════════════════════════════════════════");
        System.out.println("  " + title);
        System.out.println(
                "═══════════════════════════════════════════════════════════════════════════════" + ANSI_RESET);
        System.out.println();
    }

    /**
     * Prints test summary
     */
    private static void printSummary() {
        System.out.println("================================================================================");
        System.out.println("  TEST SUMMARY");
        System.out.println("================================================================================");
        System.out.println();

        double passRate = (totalTests > 0) ? (100.0 * testsPassed / totalTests) : 0;

        if (testsPassed == totalTests) {
            System.out.println(ANSI_GREEN + "  ✓ ALL TESTS PASSED!" + ANSI_RESET);
        } else {
            System.out.println(ANSI_YELLOW + "  ⚠ SOME TESTS FAILED" + ANSI_RESET);
        }

        System.out.println();
        System.out.println("  Total Tests: " + totalTests);
        System.out.println("  Passed: " + ANSI_GREEN + testsPassed + ANSI_RESET);
        System.out.println("  Failed: " + ANSI_RED + (totalTests - testsPassed) + ANSI_RESET);
        System.out.println("  Pass Rate: " + String.format("%.1f%%", passRate));
        System.out.println();
        System.out.println("================================================================================");
    }
}
