package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import org.labpro.ctf.datastore.serializers.PathDeserializer;
import org.labpro.ctf.datastore.serializers.PathSerializer;

public class JsonAdapter<T, S> implements DataStoreAdapter<T, S> {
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
    @SuppressWarnings("unchecked")
    public S loadAll() throws Exception {
        try {
            if (!file.exists()) {
                return (S) new HashMap<String, T>();
            }
            return (S)
                    mapper.readValue(
                            file,
                            mapper.getTypeFactory()
                                    .constructMapType(HashMap.class, String.class, clazz));
        } catch (IOException e) {
            throw new Exception(
                    "[Loading Error] - Failed to load JSON from " + file.getAbsolutePath());
        }
    }

    @Override
    public void saveAll(S entities) throws Exception {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, entities);
        } catch (IOException e) {
            throw new Exception(
                    "[Saving Error] - Failed to save JSON to " + file.getAbsolutePath());
        }
    }
}
