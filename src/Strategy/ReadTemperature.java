package Strategy;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class ReadTemperature {
    public static double readTemperatureFromFile(File file) throws IOException {
        BufferedReader br =new BufferedReader( new FileReader(file));
        String cityLine = br.readLine();
        String tempLine = br.readLine();
        return Double.parseDouble(tempLine.split(":")[1].trim());
    }
}
