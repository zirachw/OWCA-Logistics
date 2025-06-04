package org.labpro.ctf.datastore;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.Identifiable;

public class XmlAdapter<T extends Identifiable> implements DataStoreAdapter<T> {
    private final File file;
    private final XmlMapper xmlMapper;
    private final Class<T> clazz;

    public XmlAdapter(String filePath, Class<T> clazz) {
        this.file = new File(filePath);
        this.xmlMapper = new XmlMapper();
        this.clazz = clazz;
    }

    @Override
    public Map<String, T> loadAll() {
        try {
            if (!file.exists()) {
                return new HashMap<>();
            }
            return xmlMapper.readValue(
                    file,
                    xmlMapper.getTypeFactory().constructMapType(Map.class, String.class, clazz));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load XML", e);
        }
    }

    @Override
    public void saveAll(Map<String, T> entities) {
        try {
            xmlMapper.writerWithDefaultPrettyPrinter().writeValue(file, entities);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save XML", e);
        }
    }
}
