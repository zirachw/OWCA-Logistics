package org.labpro.ctf.datastore.serializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.util.Map;
import org.labpro.ctf.model.parcel.Parcel;

public class ParcelMapXmlSerializer extends JsonSerializer<Map<String, Parcel>> {
    @Override
    public void serialize(
            Map<String, Parcel> value, JsonGenerator gen, SerializerProvider serializers)
            throws IOException {
        if (value == null || value.isEmpty()) {
            gen.writeStartArray();
            gen.writeEndArray();
            return;
        }

        gen.writeStartArray();
        for (String parcelId : value.keySet()) {
            gen.writeString(parcelId);
        }
        gen.writeEndArray();
    }
}
