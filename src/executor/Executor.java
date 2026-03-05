package executor;

import models.ExecutorResult;
import models.TemperatureStats;

import java.util.List;
import java.util.Map;

/**
 * Common interface for all temperature-analysis executor strategies.
 * Each implementation receives the pre-read data (from a {@code Reader})
 * and computes per-city aggregate statistics.
 */
public interface Executor {

    /**
     * Processes the temperature data and returns per-city statistics.
     *
     * @param data a list of lists of {@link TemperatureStats}, one inner list per
     *             source file
     * @return a map of city name → {@link ExecutorResult} with min, max, sum,
     *         count, avg
     */
    Map<String, ExecutorResult> execute(List<List<TemperatureStats>> data);
}
