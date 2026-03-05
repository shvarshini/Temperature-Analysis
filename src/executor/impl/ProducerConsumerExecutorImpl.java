package executor.impl;

import executor.Executor;
import models.ExecutorResult;
import models.TemperatureStats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Computes per-city temperature statistics using a Producer-Consumer pattern.
 * <p>
 * A single producer enqueues {@link TemperatureStats} records into a
 * {@link BlockingQueue}. Multiple consumer threads drain the queue,
 * accumulating per-city stats in a {@link ConcurrentHashMap}.
 * A poison-pill sentinel signals the consumers to stop.
 */
public class ProducerConsumerExecutorImpl implements Executor {

    private static final int CONSUMER_COUNT = 4;
    private static final TemperatureStats POISON_PILL = new TemperatureStats("__STOP__", 0.0);

    @Override
    public Map<String, ExecutorResult> execute(List<List<TemperatureStats>> data) {
        if (data.isEmpty()) {
            return Map.of();
        }

        BlockingQueue<TemperatureStats> queue = new LinkedBlockingQueue<>();

        // Thread-safe per-city accumulators: cityName → [sum, count, min, max]
        // We use ConcurrentHashMap with synchronized merge to ensure correctness
        ConcurrentHashMap<String, double[]> accumulators = new ConcurrentHashMap<>();

        // Start consumer threads
        ExecutorService executor = Executors.newFixedThreadPool(CONSUMER_COUNT);
        for (int i = 0; i < CONSUMER_COUNT; i++) {
            executor.execute(() -> {
                try {
                    while (true) {
                        TemperatureStats stat = queue.take();
                        if (stat == POISON_PILL)
                            break;

                        String city = stat.cityName();
                        double temp = stat.temp();

                        accumulators.compute(city, (key, acc) -> {
                            if (acc == null) {
                                return new double[] { temp, 1, temp, temp };
                            }
                            acc[0] += temp;
                            acc[1] += 1;
                            acc[2] = Math.min(acc[2], temp);
                            acc[3] = Math.max(acc[3], temp);
                            return acc;
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Producer: enqueue all records
        try {
            for (List<TemperatureStats> fileStats : data) {
                for (TemperatureStats stat : fileStats) {
                    queue.put(stat);
                }
            }

            // Send one poison pill per consumer
            for (int i = 0; i < CONSUMER_COUNT; i++) {
                queue.put(POISON_PILL);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Wait for consumers to finish
        executor.shutdown();
        try {
            executor.awaitTermination(2, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return buildResults(accumulators);
    }

    private Map<String, ExecutorResult> buildResults(Map<String, double[]> accumulators) {
        Map<String, ExecutorResult> results = new HashMap<>();
        for (Map.Entry<String, double[]> entry : accumulators.entrySet()) {
            double[] acc = entry.getValue();
            double sum = acc[0];
            long count = (long) acc[1];
            double min = acc[2];
            double max = acc[3];
            double avg = sum / count;
            results.put(entry.getKey(), new ExecutorResult(min, max, sum, count, avg));
        }
        return results;
    }
}
