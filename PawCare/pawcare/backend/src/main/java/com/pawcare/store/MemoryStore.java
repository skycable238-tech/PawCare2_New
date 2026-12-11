package com.pawcare.store;

import com.pawcare.core.Store;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.HashMap;
import java.util.function.Function;

public class MemoryStore implements Store {
    private final Map<String, Map<String, Map<String, Object>>> data = new HashMap<>();

    private Map<String, Map<String, Object>> col(String collection) {
        return data.computeIfAbsent(collection, key -> new LinkedHashMap<>());
    }

    @Override
    public synchronized Map<String, Object> get(String collection, String id) {
        Map<String, Object> document = col(collection).get(id);
        return document == null ? null : new LinkedHashMap<>(document);
    }

    @Override
    public synchronized List<Map<String, Object>> list(String collection) {
        return col(collection).values().stream()
                .<Map<String, Object>>map(LinkedHashMap::new)
                .toList();
    }

    @Override
    public synchronized List<Map<String, Object>> findBy(String collection, String field, Object value) {
        return list(collection).stream()
                .filter(document -> Objects.equals(document.get(field), value))
                .toList();
    }

    @Override
    public synchronized void put(String collection, Map<String, Object> document) {
        col(collection).put((String) document.get("id"), new LinkedHashMap<>(document));
    }

    @Override
    public synchronized void delete(String collection, String id) {
        col(collection).remove(id);
    }

    @Override
    public synchronized <T> T transaction(Function<Store, T> work) {
        return work.apply(this);
    }
}
