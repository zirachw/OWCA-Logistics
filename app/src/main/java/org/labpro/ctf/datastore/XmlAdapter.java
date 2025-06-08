package org.labpro.ctf.datastore;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.datastore.serializers.PathDeserializer;
import org.labpro.ctf.datastore.serializers.PathSerializer;
import org.labpro.ctf.model.Identifiable;

public class XmlAdapter<T extends Identifiable> implements DataStoreAdapter<T> {
    private final File file;
    private final XmlMapper xmlMapper;
    private final Class<T> clazz;

    public XmlAdapter(String filePath, Class<T> clazz) {
        this.file = new File(filePath);
        this.xmlMapper = new XmlMapper();

        xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        xmlMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        SimpleModule pathModule = new SimpleModule();
        pathModule.addSerializer(Path.class, new PathSerializer());
        pathModule.addDeserializer(Path.class, new PathDeserializer());

        xmlMapper.registerModule(pathModule);

        if (clazz.getSimpleName().equals("Shipment")
                || org.labpro.ctf.model.shipment.Shipment.class.isAssignableFrom(clazz)) {
            xmlMapper.addMixIn(
                    org.labpro.ctf.model.shipment.Shipment.class,
                    org.labpro.ctf.datastore.mixins.ShipmentXmlMixin.class);
        }

        this.clazz = clazz;
    }

    @Override
    public Map<String, T> loadAll() throws Exception {
        try {
            if (!file.exists()) {
                return new HashMap<>();
            }

            XmlMapWrapper<T> wrapper =
                    xmlMapper.readValue(
                            file,
                            xmlMapper
                                    .getTypeFactory()
                                    .constructParametricType(XmlMapWrapper.class, clazz));

            Map<String, T> result = wrapper.getMap();

            return result;
        } catch (Exception e) {
            throw new Exception(
                    "[Loading Error] - Failed to load XML from "
                            + file.getAbsolutePath()
                            + " for class "
                            + clazz.getSimpleName(),
                    e);
        }
    }

    @Override
    public void saveAll(Map<String, T> entities) throws Exception {
        try {
            XmlMapWrapper<T> wrapper = new XmlMapWrapper<>(entities);
            xmlMapper.writerWithDefaultPrettyPrinter().writeValue(file, wrapper);
        } catch (Exception e) {
            throw new Exception(
                    "[Saving Error] - Failed to save XML to "
                            + file.getAbsolutePath()
                            + " for class "
                            + clazz.getSimpleName(),
                    e);
        }
    }
}
