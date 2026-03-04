package Strategy;

import java.io.*;

import static Strategy.ReadTemperature.readTemperatureFromFile;


public class SerializedApproach {
    private final File folder =new File("data");
    private final File[] files = folder.listFiles();

    private double meanTemperature =0;
    private int count =0;
    private double max =0.0;
    private double min = 100.0;

    public void executeSerialCalculation() throws IOException {
        if(files!=null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".txt")) {
                    double temp = readTemperatureFromFile(file);
                    meanTemperature += temp;
                    count++;
                    max = Math.max(max, temp);
                    min = Math.min(min, temp);
                }

            }
        }
    }

    public double getMeanTemperature(){
        return meanTemperature/count;
    }

    public double getMaxTemperature(){
        return  max;
    }

    public double getMinTemperature(){
        return min;
    }



}
