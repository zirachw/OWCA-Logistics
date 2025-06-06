package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.labpro.ctf.model.Identifiable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class JsonAdapter<T extends Identifiable> implements DataStoreAdapter<T> {
    private final File file;
    private final ObjectMapper mapper;
    private final Class<T> clazz;

    public JsonAdapter(String filePath, Class<T> clazz) {
        this.file = new File(filePath);
        this.mapper = new ObjectMapper();
        
        // Register the Java 8 date/time module
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        
        // Register custom serializers/deserializers
        SimpleModule pathModule = new SimpleModule();
        pathModule.addSerializer(Path.class, new PathSerializer());
        pathModule.addDeserializer(Path.class, new PathDeserializer());
        mapper.registerModule(pathModule);
        
        this.clazz = clazz;
    }

    @Override
    public Map<String, T> loadAll() {
        try {
            if (!file.exists()) {
                return new HashMap<>();
            }
            return mapper.readValue(
                    file,
                    mapper.getTypeFactory().constructMapType(Map.class, String.class, clazz));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load JSON", e);
        }
    }

    @Override
    public void saveAll(Map<String, T> entities) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, entities);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save JSON", e);
        }
    }
}
