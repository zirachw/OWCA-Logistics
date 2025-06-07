package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.labpro.ctf.datastore.serializers.PathDeserializer;
import org.labpro.ctf.datastore.serializers.PathSerializer;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.model.shipment.*;
import org.labpro.ctf.model.user.*;

public class JsonAdapter<T extends Identifiable> implements DataStoreAdapter<T> {
    private final File file;
    private final ObjectMapper mapper;
    private final Class<T> clazz;

    public JsonAdapter(String filePath, Class<T> clazz) {
        this.file = new File(filePath);
        this.mapper = new ObjectMapper();

        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // Register the Java 8 date/time module
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        // Register custom serializers/deserializers
        SimpleModule pathModule = new SimpleModule();
        pathModule.addSerializer(Path.class, new PathSerializer());
        pathModule.addDeserializer(Path.class, new PathDeserializer());
        mapper.registerModule(pathModule);

        this.clazz = clazz;
    }

    // ...existing code...
    @Override
    public Map<String, T> loadAll() {
        try {
            if (!file.exists()) {
                return new HashMap<>();
            }
            return mapper.readValue(
                    file,
                    mapper.getTypeFactory().constructMapType(HashMap.class, String.class, clazz));
        } catch (IOException e) {
            System.err.println("Error loading JSON from " + file.getAbsolutePath());
            System.err.println("Error details: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to load JSON", e);
        }
    }

    @Override
    public void saveAll(Map<String, T> entities) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, entities);
        } catch (IOException e) {
            System.err.println("Error saving JSON to " + file.getAbsolutePath());
            System.err.println("Error details: " + e.getMessage());
            throw new RuntimeException("Failed to save JSON", e);
        }
    }
}
