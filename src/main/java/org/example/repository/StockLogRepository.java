package org.example.repository;

import java.util.List;

/** Append-only stock adjustment history. */
public interface StockLogRepository {

    /**
     * US29. Append this formatted adjustment record to the end of the log.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void append(String entry);

    /**
     * US29. Read the complete history, oldest first. No input is required.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<String> entries();
}
