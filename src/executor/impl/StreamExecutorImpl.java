package executor.impl;

import executor.Executor;
import models.ExecutorResult;
import models.TemperatureStats;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Computes per-city temperature statistics using Java Streams with parallel
 * execution.
 * Groups records by city name and collects {@link DoubleSummaryStatistics} per
 * city.
 */
public class StreamExecutorImpl implements Executor {

    @Override
    public Map<String, ExecutorResult> execute(List<List<TemperatureStats>> data) {
        return data.stream()
                .parallel()
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(
                        TemperatureStats::cityName,
                        Collectors.summarizingDouble(TemperatureStats::temp)))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            DoubleSummaryStatistics stats = entry.getValue();
                            return new ExecutorResult(
                                    stats.getMin(),
                                    stats.getMax(),
                                    stats.getSum(),
                                    stats.getCount(),
                                    stats.getAverage());
                        }));
    }
}
