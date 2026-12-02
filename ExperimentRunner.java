


import java.util.Scanner;

public class ExperimentRunner {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("======================================");
        System.out.println("       MONTE CARLO PI ESTIMATOR");
        System.out.println("======================================");

        // Get experiment configuration
        long totalPoints = readPositiveLong(
            scanner, "Enter number of points: "
        );

        int numberOfThreads = readPositiveInt(
            scanner, "Enter number of threads: "
        );

        int repetitions = readPositiveInt(
            scanner, "Enter number of repetitions: "
        );

        // Create estimators
        PiEstimator sequential = new SequentialEstimator();

        PiEstimator parallel =
            new ParallelEstimator(numberOfThreads);

        // Warm-up
        System.out.println("\nPerforming warm-up...");

        sequential.estimateInsidePoints(totalPoints);
        parallel.estimateInsidePoints(totalPoints);

        System.out.println("Warm-up completed.");

        // Benchmark totals
        double sequentialTotalTime = 0;
        double parallelTotalTime = 0;

        // Pi estimate totals
        double sequentialPiTotal = 0;
        double parallelPiTotal = 0;

        // Absolute error totals
        double sequentialErrorTotal = 0;
        double parallelErrorTotal = 0;

        System.out.println("\nRunning experiments...\n");

        for (int i = 1; i <= repetitions; i++) {

            // -------------------------------
            // Sequential execution
            // -------------------------------

            long start = System.nanoTime();

            long sequentialInside =
                sequential.estimateInsidePoints(totalPoints);

            long end = System.nanoTime();

            double sequentialTime =
                (end - start) / 1_000_000.0;

            // Calculate sequential estimate and error
            double sequentialPi =
                4.0 * sequentialInside / totalPoints;

            double sequentialError =
                Math.abs(Math.PI - sequentialPi);

            // Accumulate sequential results
            sequentialTotalTime += sequentialTime;
            sequentialPiTotal += sequentialPi;
            sequentialErrorTotal += sequentialError;


            // -------------------------------
            // Parallel execution
            // -------------------------------

            start = System.nanoTime();

            long parallelInside =
                parallel.estimateInsidePoints(totalPoints);

            end = System.nanoTime();

            double parallelTime =
                (end - start) / 1_000_000.0;

            // Calculate parallel estimate and error
            double parallelPi =
                4.0 * parallelInside / totalPoints;

            double parallelError =
                Math.abs(Math.PI - parallelPi);

            // Accumulate parallel results
            parallelTotalTime += parallelTime;
            parallelPiTotal += parallelPi;
            parallelErrorTotal += parallelError;


            // Display current trial
            System.out.printf(
                "Trial %d/%d%n", i, repetitions
            );

            System.out.printf(
                "Sequential | Pi: %.12f | Error: %.12f | Time: %.3f ms%n",
                sequentialPi, sequentialError, sequentialTime
            );

            System.out.printf(
                "Parallel   | Pi: %.12f | Error: %.12f | Time: %.3f ms%n",
                parallelPi, parallelError, parallelTime
            );

            System.out.println("--------------------------------------");
        }


        // -------------------------------
        // Calculate averages
        // -------------------------------

        double averageSequentialTime =
            sequentialTotalTime / repetitions;

        double averageParallelTime =
            parallelTotalTime / repetitions;

        double averageSequentialPi =
            sequentialPiTotal / repetitions;

        double averageParallelPi =
            parallelPiTotal / repetitions;

        double averageSequentialError =
            sequentialErrorTotal / repetitions;

        double averageParallelError =
            parallelErrorTotal / repetitions;


        // Calculate speedup
        double speedup =
            averageSequentialTime / averageParallelTime;


        // -------------------------------
        // Display final results
        // -------------------------------

        System.out.println("\n======================================");
        System.out.println("             FINAL RESULTS");
        System.out.println("======================================");

        System.out.println("Total Points: " + totalPoints);
        System.out.println("Number of Threads: " + numberOfThreads);
        System.out.println("Repetitions: " + repetitions);

        System.out.println("\n--- SEQUENTIAL AVERAGES ---");

        System.out.printf(
            "Average Pi Estimate: %.12f%n",
            averageSequentialPi
        );

        System.out.printf(
            "Average Absolute Error: %.12f%n",
            averageSequentialError
        );

        System.out.printf(
            "Average Execution Time: %.3f ms%n",
            averageSequentialTime
        );


        System.out.println("\n--- PARALLEL AVERAGES ---");

        System.out.printf(
            "Average Pi Estimate: %.12f%n",
            averageParallelPi
        );

        System.out.printf(
            "Average Absolute Error: %.12f%n",
            averageParallelError
        );

        System.out.printf(
            "Average Execution Time: %.3f ms%n",
            averageParallelTime
        );


        System.out.println("\n--- PERFORMANCE COMPARISON ---");

        System.out.printf(
            "Speedup: %.3fx%n", speedup
        );

        if (speedup > 1) {

            System.out.println(
                "Parallel execution was faster."
            );

        } else if (speedup < 1) {

            System.out.println(
                "Sequential execution was faster."
            );

        } else {

            System.out.println(
                "Both executions took equal time."
            );
        }

        System.out.println("\nActual Pi: " + Math.PI);

        System.out.println("======================================");

        scanner.close();
    }


    // Read a positive long integer
    private static long readPositiveLong(
        Scanner scanner, String message
    ) {

        while (true) {

            System.out.print(message);

            try {

                long value = Long.parseLong(scanner.nextLine());

                if (value > 0) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // Invalid input
            }

            System.out.println(
                "Invalid input. Enter a positive whole number."
            );
        }
    }


    // Read a positive integer
    private static int readPositiveInt(
        Scanner scanner, String message
    ) {

        while (true) {

            System.out.print(message);

            try {

                int value = Integer.parseInt(scanner.nextLine());

                if (value > 0) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // Invalid input
            }

            System.out.println(
                "Invalid input. Enter a positive integer."
            );
        }
    }
}
