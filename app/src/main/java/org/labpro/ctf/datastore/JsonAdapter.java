package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.model.shipment.Shipment;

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

        // Only enable polymorphic type handling for Shipment classes
        if (Shipment.class.isAssignableFrom(clazz)) {
            BasicPolymorphicTypeValidator typeValidator =
                    BasicPolymorphicTypeValidator.builder()
                            // allow any Shipment subclass (so Jackson can pick DomesticShipment vs.
                            // InternationalShipment)
                            .allowIfSubType("org.labpro.ctf.model.shipment")
                            // allow any Parcel subclass (so nested Map<String,Parcel> can be
                            // unwrapped)
                            .allowIfSubType("org.labpro.ctf.model.parcel")
                            // allow all Collection‐implementations (Lists, Sets, etc.), if you ever
                            // use lists in your POJOs
                            .allowIfSubType(Collection.class)
                            // allow all Map‐implementations (so Jackson can wrap/unwrap
                            // Map<String,Parcel>)
                            .allowIfSubType(Map.class)
                            .build();

            mapper.activateDefaultTyping(
                    typeValidator, ObjectMapper.DefaultTyping.OBJECT_AND_NON_CONCRETE);
        }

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
