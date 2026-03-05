package executor;

import executor.impl.LinearExecutorImpl;
import executor.impl.ParallelExecutorImpl;
import executor.impl.ProducerConsumerExecutorImpl;
import executor.impl.StreamExecutorImpl;
import models.ExecutorStrategy;

/**
 * Factory that returns the correct {@link Executor} implementation
 * based on the chosen {@link ExecutorStrategy}.
 */
public class ExecutorFactory {

    public Executor getExecutor(final ExecutorStrategy strategy) {
        return switch (strategy) {
            case LINEAR -> new LinearExecutorImpl();
            case PARALLEL -> new ParallelExecutorImpl();
            case PRODUCER_CONSUMER -> new ProducerConsumerExecutorImpl();
            case STREAM -> new StreamExecutorImpl();
        };
    }
}
