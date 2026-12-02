
import java.util.concurrent.ThreadLocalRandom;

public class SequentialEstimator implements PiEstimator {

    @Override
    public long estimateInsidePoints(long totalPoints) {

        long insidePoints = 0;

        for (long i = 0; i < totalPoints; i++) {

            double x = ThreadLocalRandom.current().nextDouble();
            double y = ThreadLocalRandom.current().nextDouble();

            if (x * x + y * y <= 1) {
                insidePoints++;
            }
        }

        return insidePoints;
    }
}
