package com.sait.parking.utils;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class FormData {

    private final Map<String, Object> values;

    FormData(Map<String, Object> values) {
        this.values = new LinkedHashMap<>(values);
    }

    public String getString(String key) {
        return get(key, String.class);
    }

    public int getInt(String key) {
        return get(key, Integer.class);
    }

    public double getDouble(String key) {
        return get(key, Double.class);
    }

    public LocalDate getDate(String key) {
        return get(key, LocalDate.class);
    }

    public boolean getBoolean(String key) {
        return get(key, Boolean.class);
    }

    public <T> T get(String key, Class<T> type) {
        if (!values.containsKey(key)) {
            throw new IllegalArgumentException("unknown field: " + key);
        }
        return type.cast(values.get(key));
    }
}
