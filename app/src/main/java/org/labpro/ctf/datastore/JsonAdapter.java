package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.Identifiable;

public class JsonAdapter<T extends Identifiable> implements DataStoreAdapter<T> {
    private final File file;
    private final ObjectMapper mapper;
    private final Class<T> clazz;

    public JsonAdapter(String filePath, Class<T> clazz) {
        this.file = new File(filePath);
        this.mapper = new ObjectMapper();
        this.clazz = clazz;
    }

    @Override
    public Map<String, T> loadAll() {
        try {
            if (!file.exists()) {
                return new HashMap<>();
            }
            JavaType type =
                    mapper.getTypeFactory().constructMapType(Map.class, String.class, clazz);
            return mapper.readValue(file, type);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load data from JSON file", e);
        }
    }

    @Override
    public void saveAll(Map<String, T> entities) {
        try {
            mapper.writeValue(file, entities);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data to JSON file", e);
        }
    }
}
