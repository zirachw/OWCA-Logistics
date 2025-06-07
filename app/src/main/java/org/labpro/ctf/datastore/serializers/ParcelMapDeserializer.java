package org.labpro.ctf.datastore.serializers;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.parcel.Parcel;

public class ParcelMapDeserializer extends JsonDeserializer<Map<String, Parcel>> {
    @Override
    public Map<String, Parcel> deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        JsonNode node = p.getCodec().readTree(p);
        Map<String, Parcel> parcels = new HashMap<>();

        if (node.isArray()) {
            // Handle array of parcel IDs
            for (JsonNode idNode : node) {
                String parcelId = idNode.asText();
                // Store with null value - will be resolved later when needed
                parcels.put(parcelId, null);
            }
        } else if (node.isNull()) {
            return new HashMap<>();
        }

        return parcels;
    }
}
