package executor.impl;

import executor.Executor;
import models.ExecutorResult;
import models.TemperatureStats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Computes per-city temperature statistics in parallel —
 * spawns one thread per inner list (file), computes per-file
 * partial city maps, then merges them into a global result.
 */
public class ParallelExecutorImpl implements Executor {

    @Override
    public Map<String, ExecutorResult> execute(List<List<TemperatureStats>> data) {
        if (data.isEmpty()) {
            return Map.of();
        }

        try (ExecutorService executor = Executors.newFixedThreadPool(data.size())) {

            // Submit one task per file's data
            List<Future<Map<String, double[]>>> futures = new ArrayList<>();
            for (List<TemperatureStats> fileStats : data) {
                futures.add(executor.submit(() -> computePartial(fileStats)));
            }

            // Merge all partial maps
            Map<String, double[]> merged = new HashMap<>();
            for (Future<Map<String, double[]>> future : futures) {
                try {
                    Map<String, double[]> partial = future.get();
                    for (Map.Entry<String, double[]> entry : partial.entrySet()) {
                        merged.merge(entry.getKey(), entry.getValue(), this::mergeAccumulators);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error in parallel executor: " + e.getMessage());
                }
            }

            return buildResults(merged);
        }
    }

    /**
     * Computes partial per-city statistics for a single file's data.
     *
     * @return map of cityName → [sum, count, min, max]
     */
    private Map<String, double[]> computePartial(List<TemperatureStats> stats) {
        Map<String, double[]> accumulators = new HashMap<>();

        for (TemperatureStats stat : stats) {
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

        return accumulators;
    }

    private double[] mergeAccumulators(double[] a, double[] b) {
        a[0] += b[0]; // sum
        a[1] += b[1]; // count
        a[2] = Math.min(a[2], b[2]); // min
        a[3] = Math.max(a[3], b[3]); // max
        return a;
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
