package org.labpro.ctf.datastore.serializers;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Custom deserializer for java.nio.file.Path objects. Converts string representations back to Path
 * objects during deserialization.
 */
public class PathDeserializer extends StdDeserializer<Path> {

    public PathDeserializer() {
        super(Path.class);
    }

    @Override
    public Path deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        return value == null ? null : Paths.get(value);
    }
}
