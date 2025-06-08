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

    @Override
    public Map<String, T> loadAll() throws Exception {
        try {
            if (!file.exists()) {
                return new HashMap<>();
            }
            return mapper.readValue(
                    file,
                    mapper.getTypeFactory().constructMapType(HashMap.class, String.class, clazz));
        } catch (IOException e) {
            throw new Exception(
                    "[Loading Error] - Failed to load JSON from " + file.getAbsolutePath());
        }
    }

    @Override
    public void saveAll(Map<String, T> entities) throws Exception {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, entities);
        } catch (IOException e) {
            throw new Exception(
                    "[Saving Error] - Failed to save JSON to " + file.getAbsolutePath());
        }
    }
}
