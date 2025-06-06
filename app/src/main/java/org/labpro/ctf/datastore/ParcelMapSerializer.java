package org.labpro.ctf.datastore;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;
import java.util.Map;
import org.labpro.ctf.model.parcel.Parcel;

public class ParcelMapSerializer extends StdSerializer<Map<String, Parcel>> {

    public ParcelMapSerializer() {
        super((Class<Map<String, Parcel>>) (Class<?>) Map.class);
    }

    @Override
    public void serialize(
            Map<String, Parcel> parcelMap, JsonGenerator gen, SerializerProvider provider)
            throws IOException {
        gen.writeStartArray();
        for (String parcelID : parcelMap.keySet()) {
            gen.writeString(parcelID);
        }
        gen.writeEndArray();
    }

    @Override
    public void serializeWithType(
            Map<String, Parcel> parcelMap,
            JsonGenerator gen,
            SerializerProvider provider,
            TypeSerializer typeSer)
            throws IOException {
        // Just delegate to the regular serialize method for this custom serializer
        serialize(parcelMap, gen, provider);
    }
}
