package org.labpro.ctf.model.shipment;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.Date;
import java.util.Map;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.parcel.Parcel;

@JsonTypeName("INTERNATIONAL")
public class InternationalShipment extends Shipment {
    private CustomsInformation customsInformation;

    // Default constructor for deserialization
    public InternationalShipment() {
        super();
    }

    public InternationalShipment(
            String id,
            String trackingNumber,
            Address sourceAddress,
            Address destinationAddress,
            Map<String, Parcel> parcels,
            ShipmentStatus status,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber,
            CustomsInformation customsInformation)
            throws Exception {
        super(
                id,
                trackingNumber,
                sourceAddress,
                destinationAddress,
                parcels,
                status,
                createdDate,
                updatedDate,
                senderName,
                senderPhoneNumber,
                recipientName,
                recipientPhoneNumber);
        this.customsInformation = customsInformation;
    }

    public CustomsInformation getCustomsInformation() {
        return customsInformation;
    }

    public void setCustomsInformation(CustomsInformation customsInformation) {
        this.customsInformation = customsInformation;
    }

    @Override
    public String getShipmentType() {
        return "INTERNATIONAL";
    }
}
