import Strategy.ParallelApproach;
import Strategy.ProducerConsumer;
import Strategy.SerializedApproach;
import Strategy.StreamApproach;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

public class TemperatureAnalysis {
    static void main() throws IOException, ExecutionException, InterruptedException {

        // method1 serial way
        SerializedApproach serializedApproach =new SerializedApproach();
        serializedApproach.executeSerialCalculation();
        System.out.println(serializedApproach.getMeanTemperature());
        System.out.println(serializedApproach.getMinTemperature());
        System.out.println(serializedApproach.getMaxTemperature());

        // method2 parallelapproach
        ParallelApproach parallelApproach = new ParallelApproach();
        parallelApproach.executeParallelApproach();
        System.out.println(parallelApproach.getMeanTemperatureParallelApproach());
        System.out.println(parallelApproach.getMinTemperatureParallelApproach());
        System.out.println(parallelApproach.getMaxTemperatureParallelApproach());

        // method3 producerconsumer approch
        ProducerConsumer producerConsumer = new ProducerConsumer();
        producerConsumer.executeProducerConsumer();
        System.out.println(producerConsumer.getMeanTemperatureProducerConsumer());
        System.out.println(producerConsumer.getMinTemperatureProducerConsumer());
        System.out.println(producerConsumer.getMaxTemperatureProducerConsumer());

        // method4 stream approach
        StreamApproach streamApproach = new StreamApproach();
        streamApproach.executeStreamApproach();
        System.out.println(streamApproach.getMeanTemperatureStreamApproach());
        System.out.println(streamApproach.getMinTemperatureStreamApproach());
        System.out.println(streamApproach.getMaxTemperatureStreamApproach());

    }
}

/**
 *  Read the files -> list of files -> Read -> data ->
 *  Reader ->
 *
 *  Evaluate Temp based on read file -> data -> calucate(data) -> result Produce
 *
 *
 * S -> single responsibiilty
 *
 * Open to extension / Closed for Modification
 *
 * L iskove pricinclipe of inversion ->
 *
 */
/
