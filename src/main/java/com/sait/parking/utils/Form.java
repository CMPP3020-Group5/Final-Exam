package com.sait.parking.utils;

import java.util.*;
import java.util.function.Supplier;

public class Form {
    private final InputHelper input;

    private final List<FieldDef> fields = new ArrayList<>();

    public Form(InputHelper input) {
        this.input = input;
    }

    public Form field(String key, String label, Supplier<Object> reader) {
        if (isKeyExist(key)) {
            throw new IllegalArgumentException("duplicate field: " + key);
        }
        FieldDef fieldDef = new FieldDef(key, label, reader);
        fields.add(fieldDef);
        return this;
    }

    public Form text(String key, String label) {
        return field(key, label, () -> input.readNonEmpty(label));
    }

    public Form integer(String key, String label, int min, int max) {
        return field(key, label, () -> input.readInt(label, min, max));
    }

    public Form decimal(String key, String label, double min, double max) {
        return field(key, label, () -> input.readDouble(label, min, max));
    }

    public Form date(String key, String label) {
        return field(key, label, () -> input.readDate(label));
    }

    public Form yesNo(String key, String label) {
        return field(key, label, () -> input.readYesNo(label));
    }

    public <E extends Enum<E>> Form choice(String key, String label, Class<E> type) {
        return field(key, label, () -> input.readEnum(label, type));
    }

    public Optional<FormData> run() {
        Map<String, Object> values = new LinkedHashMap<>();
        for (FieldDef field : fields) {
            values.put(field.key, field.reader.get());
        }
        Output.blank();
        for (FieldDef field : fields) {
            Output.info(field.label + ": " + values.get(field.key));
        }
        boolean save = input.readYesNo("Save (Y or N)");
        return save ? Optional.of(new FormData(values)) : Optional.empty();
    }

    private boolean isKeyExist(String key) {
        for (FieldDef fieldDef : fields) {
            if (fieldDef.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    private static class FieldDef {
        private final String key;
        private final String label;
        private final Supplier<Object> reader;

        public FieldDef(String key, String label, Supplier<Object> reader) {
            this.key = key;
            this.label = label;
            this.reader = reader;
        }
    }
}
