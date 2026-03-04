package Strategy;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.DoubleAccumulator;
import java.util.concurrent.atomic.DoubleAdder;


public class ProducerConsumer {
    private static final File POISON_PILL = new File("STOP");
    private static final DoubleAdder totalSum = new DoubleAdder();
    private static final int CONSUMER_COUNT =4;
    private static final DoubleAccumulator maxTemp = new DoubleAccumulator(Math::max,0.0);
    private static final DoubleAccumulator minTemp = new DoubleAccumulator(Math::min,100.0);

    private final File folder = new File("data");
    private final File[] files = folder.listFiles();
    public void executeProducerConsumer() throws InterruptedException {
        BlockingQueue<File> queue = new LinkedBlockingQueue<>();

        ExecutorService executor = Executors.newFixedThreadPool(CONSUMER_COUNT);
        for (int i=0;i<CONSUMER_COUNT;i++){
            executor.execute(() -> {

                try {
                    consume(queue);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            });
        }

        for (File file : files){
            queue.put(file);
        }

        for (int i=0;i< CONSUMER_COUNT; i++){
            queue.put(POISON_PILL);
        }

        executor.shutdown();
        executor.awaitTermination(1,TimeUnit.MINUTES);

    }

    private static void consume(BlockingQueue<File> queue) throws  IOException {
        try {
            while (true){
                File file = queue.take();
                if(file == POISON_PILL){
                    break;
                }
                double temp = ReadTemperature.readTemperatureFromFile(file);
                totalSum.add(temp);
                maxTemp.accumulate(temp);
                minTemp.accumulate(temp);
            }
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    public double getMeanTemperatureProducerConsumer(){
        return totalSum.sum()/files.length;
    }

    public double getMinTemperatureProducerConsumer(){
        return minTemp.get();
    }

    public double getMaxTemperatureProducerConsumer(){
        return maxTemp.get();
    }

}
