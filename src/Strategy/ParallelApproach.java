package Strategy;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

public class ParallelApproach {

    private final File folder = new File("data");
    private final File[] files = folder.listFiles();
    private double totalTemp=0.0;
    private double min = 100.0;
    private double max = 0.0;

    public void executeParallelApproach() throws ExecutionException, InterruptedException {
        List<Future<Double>> temps = new ArrayList<>();
        ExecutorService executor =  Executors.newFixedThreadPool(files.length);
        for (File file: files){
            Callable<Double>task = () ->{
                return ReadTemperature.readTemperatureFromFile(file);
            };
            temps.add(executor.submit(task));
        }

        for (Future<Double> future: temps){
            double temp =future.get();
            totalTemp+= temp;
            min = Math.min(min,temp);
            max = Math.max(max,temp);

        }
        executor.shutdown();

    }

    public double getMeanTemperatureParallelApproach(){
            return totalTemp/files.length;
    }
    public double getMinTemperatureParallelApproach(){
        return min;
    }

    public double getMaxTemperatureParallelApproach(){
        return max;
    }

}
