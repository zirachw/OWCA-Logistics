package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.datastore.serializers.PathDeserializer;
import org.labpro.ctf.datastore.serializers.PathSerializer;

public class XmlAdapter<T, S> implements DataStoreAdapter<T, S> {
    private final File file;
    private final XmlMapper xmlMapper;
    private final Class<T> clazz;

    public XmlAdapter(String filePath, Class<T> clazz) {
        this.file = new File(filePath);
        this.xmlMapper = new XmlMapper();

        // Register the Java 8 date/time module
        xmlMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        // Register custom serializers/deserializers
        SimpleModule pathModule = new SimpleModule();
        pathModule.addSerializer(Path.class, new PathSerializer());
        pathModule.addDeserializer(Path.class, new PathDeserializer());
        xmlMapper.registerModule(pathModule);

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
                    xmlMapper.readValue(
                            file,
                            xmlMapper
                                    .getTypeFactory()
                                    .constructMapType(Map.class, String.class, clazz));
        } catch (IOException e) {
            throw new Exception(
                    "[Loading Error] - Failed to load XML from " + file.getAbsolutePath());
        }
    }

    @Override
    public void saveAll(S entities) throws Exception {
        try {
            xmlMapper.writerWithDefaultPrettyPrinter().writeValue(file, entities);
        } catch (IOException e) {
            throw new Exception(
                    "[Saving Error] - Failed to save XML to " + file.getAbsolutePath(), e);
        }
    }
}
