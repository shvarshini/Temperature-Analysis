package reader;

import models.ReaderStrategy;
import reader.impl.LinerReaderImpl;
import reader.impl.MemoryMappedReaderImpl;
import reader.impl.ParallelReaderImpl;

public class ReaderFactory {
    public Reader getReader(final ReaderStrategy readerStrategy) {
        return switch (readerStrategy) {
            case LINEAR -> new LinerReaderImpl();
            case PARALLEL -> new ParallelReaderImpl();
            case MEMORY_MAPPED -> new MemoryMappedReaderImpl();
        };
    }
}
