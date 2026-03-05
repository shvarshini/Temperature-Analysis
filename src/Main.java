import executor.Executor;
import executor.ExecutorFactory;
import models.ExecutorResult;
import models.ExecutorStrategy;
import models.ReaderStrategy;
import models.TemperatureStats;
import reader.Reader;
import reader.ReaderFactory;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

void main() {

    
    File folder = new File("data");
    File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));
    Arrays.sort(files);
    List<String> filePaths = Arrays.stream(files).map(File::getPath).toList();

    ReaderStrategy readerStrategy = ReaderStrategy.MEMORY_MAPPED;
    ExecutorStrategy executorStrategy = ExecutorStrategy.STREAM;

    Reader reader = new ReaderFactory().getReader(readerStrategy);
    long readStart = System.currentTimeMillis();
    List<List<TemperatureStats>> data = reader.ReadFile(filePaths);
    long readTime = System.currentTimeMillis() - readStart;

    Executor executor = new ExecutorFactory().getExecutor(executorStrategy);
    long execStart = System.currentTimeMillis();
    Map<String, ExecutorResult> results = executor.execute(data);
    long execTime = System.currentTimeMillis() - execStart;

    System.out.println("Reader: " + readerStrategy + " | Executor: " + executorStrategy);
    System.out.println("Read time: " + readTime + " ms | Exec time: " + execTime + " ms");
    System.out.println();
    results.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> System.out.printf("%-12s → %s%n", e.getKey(), e.getValue()));
}
