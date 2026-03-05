package reader.impl;

import models.TemperatureStats;
import reader.Reader;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads temperature data files sequentially — one file at a time.
 * Each file is parsed into a {@code List<TemperatureStats>}, and the
 * results are collected into a {@code List<List<TemperatureStats>>}.
 */
public class LinerReaderImpl implements Reader {

    @Override
    public List<List<TemperatureStats>> ReadFile(List<String> filePaths) {
        List<List<TemperatureStats>> result = new ArrayList<>();

        for (String filePath : filePaths) {
            result.add(parseFile(filePath));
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
