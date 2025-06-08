package org.labpro.ctf.datastore.mixins;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.model.parcel.Parcel;

/**
 * Mixin class to handle XML serialization of Shipment objects This avoids the issues with Map
 * serialization in XML
 */
public abstract class ShipmentXmlMixin {

    // Ignore the parcels Map for XML serialization
    @JsonIgnore private Map<String, Parcel> parcels;

    // Create a list representation for XML
    @JsonProperty("parcels")
    @JacksonXmlElementWrapper(localName = "parcels")
    @JacksonXmlProperty(localName = "parcel")
    public abstract List<Parcel> getParcelsList();

    // Setter for the list representation
    public abstract void setParcelsList(List<Parcel> parcelsList);
}
