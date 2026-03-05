package reader.impl;

import models.TemperatureStats;
import reader.Reader;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Reads temperature data files using memory-mapped I/O for maximum speed.
 * <p>
 * Each file is mapped directly into memory via {@link FileChannel#map},
 * bypassing traditional buffered I/O overhead. Files are processed in
 * parallel using virtual threads for near-zero thread creation cost.
 */
public class MemoryMappedReaderImpl implements Reader {

    @Override
    public List<List<TemperatureStats>> ReadFile(List<String> filePaths) {
        List<List<TemperatureStats>> result = new ArrayList<>();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            // Submit all files for parallel memory-mapped reading
            List<Future<List<TemperatureStats>>> futures = new ArrayList<>();
            for (String filePath : filePaths) {
                futures.add(executor.submit(() -> parseFileMemoryMapped(filePath)));
            }

            // Collect results in order
            for (Future<List<TemperatureStats>> future : futures) {
                try {
                    result.add(future.get());
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error during memory-mapped read: " + e.getMessage());
                    result.add(List.of());
                }
            }
        }

        return result;
    }

    /**
     * Memory-maps the entire file and parses it in one shot.
     * Avoids repeated syscalls — the OS pages in the file content directly.
     */
    private List<TemperatureStats> parseFileMemoryMapped(String filePath) throws IOException {
        List<TemperatureStats> stats = new ArrayList<>();

        try (RandomAccessFile raf = new RandomAccessFile(filePath, "r");
                FileChannel channel = raf.getChannel()) {

            long fileSize = channel.size();
            if (fileSize == 0)
                return stats;

            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_ONLY, 0, fileSize);

            // Parse the mapped buffer directly
            byte[] lineBytes = new byte[256]; // temp buffer for a single line
            int linePos = 0;

            while (buffer.hasRemaining()) {
                byte b = buffer.get();

                if (b == '\n') {
                    if (linePos > 0) {
                        parseLine(lineBytes, linePos, stats);
                        linePos = 0;
                    }
                } else {
                    if (linePos < lineBytes.length) {
                        lineBytes[linePos++] = b;
                    }
                }
            }

            // Handle last line (no trailing newline)
            if (linePos > 0) {
                parseLine(lineBytes, linePos, stats);
            }
        }

        return stats;
    }

    /**
     * Parses a single line from raw bytes — avoids String.split() overhead.
     * Finds the comma, extracts city name and temperature directly.
     */
    private void parseLine(byte[] lineBytes, int length, List<TemperatureStats> stats) {
        // Find comma separator
        int commaIdx = -1;
        for (int i = 0; i < length; i++) {
            if (lineBytes[i] == ',') {
                commaIdx = i;
                break;
            }
        }

        if (commaIdx <= 0 || commaIdx >= length - 1)
            return;

        String cityName = new String(lineBytes, 0, commaIdx, StandardCharsets.UTF_8).trim();
        String tempStr = new String(lineBytes, commaIdx + 1, length - commaIdx - 1, StandardCharsets.UTF_8).trim();

        try {
            double temp = Double.parseDouble(tempStr);
            stats.add(new TemperatureStats(cityName, temp));
        } catch (NumberFormatException e) {
            // skip malformed line
        }
    }
}
