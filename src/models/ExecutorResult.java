package models;

/**
 * Holds the computed temperature statistics for a single city:
 * min, max, sum, count, and average.
 */
public record ExecutorResult(double min, double max, double sum, long count, double avg) {

    @Override
    public String toString() {
        return "{ min=%.2f, max=%.2f, sum=%.2f, count=%d, avg=%.2f }".formatted(min, max, sum, count, avg);
    }
}
