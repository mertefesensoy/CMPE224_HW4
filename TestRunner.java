//-----------------------------------------------------
// Title: Sample Sorter Test Runner
// Author: Mert Efe Şensoy
// ID: 11650180158
// Section: 2
// Assignment: 4
// Description: This class tests the SampleSorter by reading
//              test data from input.txt file and executing all
//              three radix sorting algorithms.
//-----------------------------------------------------

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Test runner for SampleSorter that reads from input.txt file
 */
public class TestRunner {
    public static void main(String[] args) {
        try {
            Scanner scanner = new Scanner(new File("input.txt"));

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
            SampleSorter.lsdRadixSort(lsdArray);
            SampleSorter.msdRadixSort(msdArray);
            SampleSorter.threeWayRadixQuicksort(radixQuickArray);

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

        } catch (FileNotFoundException e) {
            System.err.println("Error: input.txt file not found");
            e.printStackTrace();
        }
    }
}
