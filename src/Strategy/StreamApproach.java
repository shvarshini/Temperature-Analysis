package Strategy;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.DoubleSummaryStatistics;

public class StreamApproach {
    private final File folder = new File("data");
    private final File[] files = folder.listFiles();
    private DoubleSummaryStatistics stats;
    public void executeStreamApproach(){
        stats =Arrays.stream(files).parallel().mapToDouble(file ->{
            try {
                return ReadTemperature.readTemperatureFromFile(file);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).summaryStatistics();

    }

    public double getMeanTemperatureStreamApproach(){
        return stats.getAverage();
    }

    public double getMinTemperatureStreamApproach(){
        return stats.getMin();
    }

    public double getMaxTemperatureStreamApproach(){
        return stats.getMax();
    }

}
