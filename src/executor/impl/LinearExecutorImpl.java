package executor.impl;

import executor.Executor;
import models.ExecutorResult;
import models.TemperatureStats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes per-city temperature statistics sequentially —
 * iterates through every record one by one in a single thread.
 */
public class LinearExecutorImpl implements Executor {

    @Override
    public Map<String, ExecutorResult> execute(List<List<TemperatureStats>> data) {
        // Intermediate accumulators: cityName → [sum, count, min, max]
        Map<String, double[]> accumulators = new HashMap<>();

        for (List<TemperatureStats> fileStats : data) {
            for (TemperatureStats stat : fileStats) {
                String city = stat.cityName();
                double temp = stat.temp();

                accumulators.compute(city, (key, acc) -> {
                    if (acc == null) {
                        // [sum, count, min, max]
                        return new double[] { temp, 1, temp, temp };
                    }
                    acc[0] += temp; // sum
                    acc[1] += 1; // count
                    acc[2] = Math.min(acc[2], temp); // min
                    acc[3] = Math.max(acc[3], temp); // max
                    return acc;
                });
            }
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
