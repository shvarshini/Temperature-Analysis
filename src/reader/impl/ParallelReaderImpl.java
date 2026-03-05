package reader.impl;

import models.TemperatureStats;
import reader.Reader;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Reads temperature data files in parallel — spawns one thread per file.
 * Each file is parsed concurrently and the results are collected into
 * a {@code List<List<TemperatureStats>>} in the same order as the input paths.
 */
public class ParallelReaderImpl implements Reader {

    @Override
    public List<List<TemperatureStats>> ReadFile(List<String> filePaths) {
        List<List<TemperatureStats>> result = new ArrayList<>();

        // One thread per file
        try (ExecutorService executor = Executors.newFixedThreadPool(filePaths.size())) {

            // Submit a parsing task for every file
            List<Future<List<TemperatureStats>>> futures = new ArrayList<>();
            for (String filePath : filePaths) {
                futures.add(executor.submit(() -> parseFile(filePath)));
            }

            // Collect results in submission order
            for (Future<List<TemperatureStats>> future : futures) {
                try {
                    result.add(future.get());
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error during parallel read: " + e.getMessage());
                    result.add(List.of()); // keep index alignment
                }
            }
        }

        return result;
    }

    /**
     * Parses a single CSV-style temperature file.
     * Each line is expected in the format: {@code CityName,temperature}
     */
    private List<TemperatureStats> parseFile(String filePath) {
        List<TemperatureStats> stats = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty())
                    continue;

                String[] parts = trimmed.split(",", 2);
                if (parts.length != 2)
                    continue;

                String cityName = parts[0].trim();
                double temp = Double.parseDouble(parts[1].trim());
                stats.add(new TemperatureStats(cityName, temp));
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath + " — " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Malformed temperature value in file: " + filePath + " — " + e.getMessage());
        }

        return stats;
    }
}
