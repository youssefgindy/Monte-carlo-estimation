

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

public class ParallelEstimator implements PiEstimator {

    private final int numberOfThreads;

    public ParallelEstimator(int numberOfThreads) {

        if (numberOfThreads <= 0) {
            throw new IllegalArgumentException(
                "Number of threads must be positive."
            );
        }

        this.numberOfThreads = numberOfThreads;
    }

    @Override
    public long estimateInsidePoints(long totalPoints) {

        if (totalPoints <= 0) {
            throw new IllegalArgumentException(
                "Total points must be positive."
            );
        }

        ExecutorService executor =
            Executors.newFixedThreadPool(numberOfThreads);

        List<Future<Long>> results = new ArrayList<>();

        // Divide the workload among threads
        long pointsPerThread = totalPoints / numberOfThreads;
        long remainder = totalPoints % numberOfThreads;

        try {

            for (int i = 0; i < numberOfThreads; i++) {

                long taskPoints = pointsPerThread;

                if (i < remainder) {
                    taskPoints++;
                }

                // Final variable captured by the lambda
                final long pointsToProcess = taskPoints;

                Callable<Long> task = () -> {

                    long insidePoints = 0;

                    for (long j = 0; j < pointsToProcess; j++) {

                        double x =
                            ThreadLocalRandom.current().nextDouble();

                        double y =
                            ThreadLocalRandom.current().nextDouble();

                        if (x * x + y * y <= 1.0) {
                            insidePoints++;
                        }
                    }

                    return insidePoints;
                };

                Future<Long> future = executor.submit(task);

                results.add(future);
            }

            // Collect and aggregate results
            long totalInsidePoints = 0;

            for (Future<Long> future : results) {
                totalInsidePoints += future.get();
            }

            return totalInsidePoints;

        } catch (InterruptedException e) {

            executor.shutdownNow();
            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Parallel estimation was interrupted.", e
            );

        } catch (ExecutionException e) {

            executor.shutdownNow();

            throw new RuntimeException(
                "A worker task failed.", e
            );

        } finally {

            executor.shutdown();
        }
    }
}
