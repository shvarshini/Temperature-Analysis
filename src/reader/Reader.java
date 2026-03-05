package reader;

import models.TemperatureStats;

import java.util.List;

public interface Reader {
    List<List<TemperatureStats>> ReadFile(List<String> filePaths);
}

