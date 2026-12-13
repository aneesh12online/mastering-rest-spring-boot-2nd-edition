package com.aneesh.rest.library.web;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

/** Remembers which resource an Idempotency-Key created, so a retried POST does not create a duplicate. */
@Component
public class IdempotencyStore {

    private final Map<String, Long> created = new ConcurrentHashMap<>();

    /** Returns the id stored for the key, or runs the supplier once and stores its result. */
    public Long computeIfAbsent(String key, Supplier<Long> creator) {
        return created.computeIfAbsent(key, k -> creator.get());
    }
}
